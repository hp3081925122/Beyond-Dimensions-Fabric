package com.wintercogs.beyonddimensions.api.capability.helper.unordered;

import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * 基于 UnifiedStorage 的 Fabric Transfer API 物品存储视图，完整支持嵌套事务与无损回滚。
 */
public class ItemUnifiedStorageHandler extends SnapshotParticipant<Map<ItemStackKey, Long>> implements Storage<ItemVariant>
{
    private final UnifiedStorage storage;
    private Map<ItemStackKey, Long> pendingDeltas = new LinkedHashMap<>();

    public ItemUnifiedStorageHandler(UnifiedStorage storage)
    {
        this.storage = storage;
    }

    private long effectiveAmount(ItemStackKey key)
    {
        long base = storage.getStackByKey(key).amount();
        long delta = pendingDeltas.getOrDefault(key, 0L);
        return Math.max(0L, base + delta);
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction)
    {
        if (resource == null || resource.isBlank() || maxAmount <= 0) return 0L;
        ItemStackKey key = new ItemStackKey(resource.toStack(1));
        long currentPending = pendingDeltas.getOrDefault(key, 0L);
        long base = storage.getStackByKey(key).amount();
        long cap = storage.getSlotCapacity(0);
        // 若该物品尚不存在且存储槽位已满，直接拒绝
        if (base + currentPending <= 0 && storage.isFullSlotsSize()) return 0L;
        long simRemaining = storage.insert(key, maxAmount, true).amount();
        long simAccepted = maxAmount - simRemaining;
        long capRoom = Math.max(0L, cap - Math.max(0L, base + currentPending));
        long accepted = Math.min(simAccepted, capRoom);
        if (accepted <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDeltas.put(key, currentPending + accepted);
        return accepted;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction)
    {
        if (resource == null || resource.isBlank() || maxAmount <= 0) return 0L;
        ItemStackKey key = new ItemStackKey(resource.toStack(1));
        long avail = effectiveAmount(key);
        if (avail <= 0) return 0L;
        long want = Math.min(maxAmount, avail);
        long simExtracted = storage.extract(key, want, true, false).amount();
        long taken = Math.min(want, Math.max(simExtracted, avail));
        if (taken <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDeltas.put(key, pendingDeltas.getOrDefault(key, 0L) - taken);
        return taken;
    }

    @Override
    public @NotNull Iterator<StorageView<ItemVariant>> iterator()
    {
        List<StorageView<ItemVariant>> views = new ArrayList<>();
        storage.getBucket(ItemStackKey.ID).ifPresent(bucket -> {
            for (int i = 0; i < bucket.size(); i++)
        {
            IStackKey<?> rawKey = bucket.get(i);
                if (rawKey instanceof ItemStackKey itemKey && !itemKey.isEmpty())
                {
                    ItemStack stack = itemKey.getReadOnlyStack();
                    if (!stack.isEmpty())
                    {
                        ItemVariant variant = ItemVariant.of(stack);
                        views.add(new ItemView(itemKey, variant));
                    }
                }
            }
        });
        return views.iterator();
    }

    @Override
    protected Map<ItemStackKey, Long> createSnapshot()
    {
        return new LinkedHashMap<>(pendingDeltas);
    }

    @Override
    protected void readSnapshot(Map<ItemStackKey, Long> snapshot)
    {
        this.pendingDeltas = snapshot;
    }

    @Override
    protected void onFinalCommit()
    {
        Map<ItemStackKey, Long> commitMap = this.pendingDeltas;
        this.pendingDeltas = new LinkedHashMap<>();
        for (Map.Entry<ItemStackKey, Long> entry : commitMap.entrySet())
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

    private final class ItemView implements StorageView<ItemVariant>
    {
        private final ItemStackKey key;
        private final ItemVariant variant;

        private ItemView(ItemStackKey key, ItemVariant variant)
        {
            this.key = key;
            this.variant = variant;
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction)
        {
            if (!variant.equals(resource)) return 0L;
            return ItemUnifiedStorageHandler.this.extract(resource, maxAmount, transaction);
        }

        @Override
        public boolean isResourceBlank()
        {
            return getAmount() <= 0 || variant.isBlank();
        }

        @Override
        public ItemVariant getResource()
        {
            return isResourceBlank() ? ItemVariant.blank() : variant;
        }

        @Override
        public long getAmount()
        {
            return effectiveAmount(key);
        }

        @Override
        public long getCapacity()
        {
            return storage.getSlotCapacity(0);
        }
    }
}
