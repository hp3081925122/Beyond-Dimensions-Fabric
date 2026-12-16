package com.wintercogs.beyonddimensions.api.capability.helper.unordered;

import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.api.storage.fluid.FluidStack;
import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * 基于 UnifiedStorage 的 Fabric Transfer API 流体存储视图。
 * 边界严格按 1 mB = 81 Droplets 整除换算，确保不吞零头且完整支持事务回滚。
 */
public class FluidUnifiedStorageHandler extends SnapshotParticipant<Map<FluidStackKey, Long>> implements Storage<FluidVariant>
{
    private final UnifiedStorage storage;
    private Map<FluidStackKey, Long> pendingDeltasMb = new LinkedHashMap<>();

    public FluidUnifiedStorageHandler(UnifiedStorage storage)
    {
        this.storage = storage;
    }

    private long effectiveMb(FluidStackKey key)
    {
        long base = storage.getStackByKey(key).amount();
        long delta = pendingDeltasMb.getOrDefault(key, 0L);
        return Math.max(0L, base + delta);
    }

    @Override
    public long insert(FluidVariant resource, long maxAmountDroplets, TransactionContext transaction)
    {
        if (resource == null || resource.isBlank()) return 0L;
        long maxMb = FluidStack.dropletsToMb(maxAmountDroplets);
        if (maxMb <= 0) return 0L;

        FluidStackKey key = new FluidStackKey(FluidStack.fromVariantMb(resource, 1));
        long currentPending = pendingDeltasMb.getOrDefault(key, 0L);
        long base = storage.getStackByKey(key).amount();
        if (base + currentPending <= 0 && storage.isFullSlotsSize()) return 0L;

        long simRemaining = storage.insert(key, maxMb, true).amount();
        long simAccepted = maxMb - simRemaining;
        long capRoom = Math.max(0L, storage.getSlotCapacity(0) - Math.max(0L, base + currentPending));
        long acceptedMb = Math.min(simAccepted, capRoom);
        if (acceptedMb <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDeltasMb.put(key, currentPending + acceptedMb);
        return FluidStack.mbToDroplets(acceptedMb);
    }

    @Override
    public long extract(FluidVariant resource, long maxAmountDroplets, TransactionContext transaction)
    {
        if (resource == null || resource.isBlank()) return 0L;
        long maxMb = FluidStack.dropletsToMb(maxAmountDroplets);
        if (maxMb <= 0) return 0L;

        FluidStackKey key = new FluidStackKey(FluidStack.fromVariantMb(resource, 1));
        long availMb = effectiveMb(key);
        if (availMb <= 0) return 0L;
        long wantMb = Math.min(maxMb, availMb);
        long simExtracted = storage.extract(key, wantMb, true, false).amount();
        long takenMb = Math.min(wantMb, Math.max(simExtracted, availMb));
        if (takenMb <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDeltasMb.put(key, pendingDeltasMb.getOrDefault(key, 0L) - takenMb);
        return FluidStack.mbToDroplets(takenMb);
    }

    @Override
    public @NotNull Iterator<StorageView<FluidVariant>> iterator()
    {
        List<StorageView<FluidVariant>> views = new ArrayList<>();
        storage.getBucket(FluidStackKey.ID).ifPresent(bucket -> {
            for (int i = 0; i < bucket.size(); i++)
        {
            IStackKey<?> rawKey = bucket.get(i);
                if (rawKey instanceof FluidStackKey fluidKey && !fluidKey.isEmpty())
                {
                    FluidVariant variant = fluidKey.getReadOnlyStack().toFluidVariant();
                    if (!variant.isBlank())
                    {
                        views.add(new FluidView(fluidKey, variant));
                    }
                }
            }
        });
        return views.iterator();
    }

    @Override
    protected Map<FluidStackKey, Long> createSnapshot()
    {
        return new LinkedHashMap<>(pendingDeltasMb);
    }

    @Override
    protected void readSnapshot(Map<FluidStackKey, Long> snapshot)
    {
        this.pendingDeltasMb = snapshot;
    }

    @Override
    protected void onFinalCommit()
    {
        Map<FluidStackKey, Long> commitMap = this.pendingDeltasMb;
        this.pendingDeltasMb = new LinkedHashMap<>();
        for (Map.Entry<FluidStackKey, Long> entry : commitMap.entrySet())
        {
            long delta = entry.getValue();
            if (delta > 0)
            {
                storage.insert(entry.getKey(), delta, false);
            }
            else if (delta < 0)
            {
                storage.extract(entry.getKey(), -delta, false, false);
            }
        }
    }

    private final class FluidView implements StorageView<FluidVariant>
    {
        private final FluidStackKey key;
        private final FluidVariant variant;

        private FluidView(FluidStackKey key, FluidVariant variant)
        {
            this.key = key;
            this.variant = variant;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction)
        {
            if (!variant.equals(resource)) return 0L;
            return FluidUnifiedStorageHandler.this.extract(resource, maxAmount, transaction);
        }

        @Override
        public boolean isResourceBlank()
        {
            return getAmount() <= 0 || variant.isBlank();
        }

        @Override
        public FluidVariant getResource()
        {
            return isResourceBlank() ? FluidVariant.blank() : variant;
        }

        @Override
        public long getAmount()
        {
            return FluidStack.mbToDroplets(effectiveMb(key));
        }

        @Override
        public long getCapacity()
        {
            return FluidStack.mbToDroplets(storage.getSlotCapacity(0));
        }
    }
}
