package com.wintercogs.beyonddimensions.api.capability.helper.ordered;

import com.wintercogs.beyonddimensions.api.storage.fluid.FluidStack;
import com.wintercogs.beyonddimensions.api.storage.handler.impl.StackHandler;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EmptyStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * 基于有序 StackHandler 的 Fabric Transfer API 流体存储视图（1 mB = 81 Droplets，事务安全）。
 */
public class FluidStackTypedHandler extends SnapshotParticipant<Map<FluidStackKey, Long>> implements Storage<FluidVariant>
{
    private final StackHandler handlerStorage;
    private Map<FluidStackKey, Long> pendingDeltasMb = new LinkedHashMap<>();

    public FluidStackTypedHandler(StackHandler handlerStorage)
    {
        this.handlerStorage = handlerStorage;
    }

    @Override
    public long insert(FluidVariant resource, long maxAmountDroplets, TransactionContext transaction)
    {
        if (resource == null || resource.isBlank()) return 0L;
        long maxMb = FluidStack.dropletsToMb(maxAmountDroplets);
        if (maxMb <= 0) return 0L;

        FluidStackKey key = new FluidStackKey(FluidStack.fromVariantMb(resource, 1));
        long simRemaining = handlerStorage.insert(key, maxMb, true).amount();
        long acceptedMb = maxMb - simRemaining;
        if (acceptedMb <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDeltasMb.put(key, pendingDeltasMb.getOrDefault(key, 0L) + acceptedMb);
        return FluidStack.mbToDroplets(acceptedMb);
    }

    @Override
    public long extract(FluidVariant resource, long maxAmountDroplets, TransactionContext transaction)
    {
        if (resource == null || resource.isBlank()) return 0L;
        long maxMb = FluidStack.dropletsToMb(maxAmountDroplets);
        if (maxMb <= 0) return 0L;

        FluidStackKey key = new FluidStackKey(FluidStack.fromVariantMb(resource, 1));
        long baseMb = handlerStorage.extract(key, maxMb, true, false).amount();
        long pending = pendingDeltasMb.getOrDefault(key, 0L);
        long availMb = Math.max(0L, baseMb + Math.min(0L, pending));
        long takenMb = Math.min(maxMb, availMb);
        if (takenMb <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDeltasMb.put(key, pending - takenMb);
        return FluidStack.mbToDroplets(takenMb);
    }

    @Override
    public @NotNull Iterator<StorageView<FluidVariant>> iterator()
    {
        List<StorageView<FluidVariant>> views = new ArrayList<>();
        handlerStorage.getBucket(FluidStackKey.ID).ifPresent(bucket -> {
            for (int i = 0; i < bucket.size(); i++)
            {
                int slot = bucket.get(i);
                KeyAmount ka = handlerStorage.getStackBySlot(slot);
                if (!ka.isEmpty() && ka.key() instanceof FluidStackKey fluidKey)
                {
                    FluidVariant variant = fluidKey.getReadOnlyStack().toFluidVariant();
                    if (!variant.isBlank())
                    {
                        views.add(new FluidView(fluidKey, variant, ka.amount()));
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
                handlerStorage.insert(entry.getKey(), delta, false);
            }
            else if (delta < 0)
            {
                handlerStorage.extract(entry.getKey(), -delta, false, false);
            }
        }
    }

    private final class FluidView implements StorageView<FluidVariant>
    {
        private final FluidStackKey key;
        private final FluidVariant variant;
        private final long baseMb;

        private FluidView(FluidStackKey key, FluidVariant variant, long baseMb)
        {
            this.key = key;
            this.variant = variant;
            this.baseMb = baseMb;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction)
        {
            if (!variant.equals(resource)) return 0L;
            return FluidStackTypedHandler.this.extract(resource, maxAmount, transaction);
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
            long eff = Math.max(0L, baseMb + pendingDeltasMb.getOrDefault(key, 0L));
            return FluidStack.mbToDroplets(eff);
        }

        @Override
        public long getCapacity()
        {
            return FluidStack.mbToDroplets(64000L);
        }
    }
}
