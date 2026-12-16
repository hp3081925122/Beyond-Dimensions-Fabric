package com.wintercogs.beyonddimensions.api.capability.helper.ordered;

import com.wintercogs.beyonddimensions.api.storage.handler.impl.StackHandler;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EmptyStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 基于有序 StackHandler 的 Fabric Transfer API SlottedStorage<ItemVariant> 视图，支持逐槽事务回滚。
 */
public class ItemStackTypedHandler implements SlottedStorage<ItemVariant>
{
    private final StackHandler handlerStorage;
    private final boolean allowInsert;
    private final boolean allowExtract;

    public ItemStackTypedHandler(StackHandler handlerStorage)
    {
        this(handlerStorage, true, true);
    }

    public ItemStackTypedHandler(StackHandler handlerStorage, boolean allowInsert, boolean allowExtract)
    {
        this.handlerStorage = handlerStorage;
        this.allowInsert = allowInsert;
        this.allowExtract = allowExtract;
    }

    @Override
    public boolean supportsInsertion()
    {
        return allowInsert;
    }

    @Override
    public boolean supportsExtraction()
    {
        return allowExtract;
    }

    @Override
    public int getSlotCount()
    {
        return handlerStorage.getSlots();
    }

    @Override
    public SingleSlotStorage<ItemVariant> getSlot(int slot)
    {
        return new SlotView(slot);
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction)
    {
        if (resource == null || resource.isBlank() || maxAmount <= 0) return 0L;
        long totalInserted = 0L;
        // 先合并到已有同类槽位，再放入空槽
        for (int pass = 0; pass < 2 && totalInserted < maxAmount; pass++)
        {
            for (int i = 0; i < handlerStorage.getSlots() && totalInserted < maxAmount; i++)
            {
                KeyAmount ka = handlerStorage.getStackBySlot(i);
                if (pass == 0 && ka.isEmpty()) continue;
                if (pass == 1 && !ka.isEmpty()) continue;
                totalInserted += getSlot(i).insert(resource, maxAmount - totalInserted, transaction);
            }
        }
        return totalInserted;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction)
    {
        if (resource == null || resource.isBlank() || maxAmount <= 0) return 0L;
        long totalExtracted = 0L;
        for (int i = 0; i < handlerStorage.getSlots() && totalExtracted < maxAmount; i++)
        {
            totalExtracted += getSlot(i).extract(resource, maxAmount - totalExtracted, transaction);
        }
        return totalExtracted;
    }

    @Override
    public @NotNull Iterator<net.fabricmc.fabric.api.transfer.v1.storage.StorageView<ItemVariant>> iterator()
    {
        List<net.fabricmc.fabric.api.transfer.v1.storage.StorageView<ItemVariant>> list = new ArrayList<>(handlerStorage.getSlots());
        for (int i = 0; i < handlerStorage.getSlots(); i++)
        {
            list.add(getSlot(i));
        }
        return list.iterator();
    }

    private final class SlotView extends SnapshotParticipant<KeyAmount> implements SingleSlotStorage<ItemVariant>
    {
        private final int slotIndex;
        private KeyAmount staged = null;

        private SlotView(int slotIndex)
        {
            this.slotIndex = slotIndex;
        }

        private KeyAmount current()
        {
            return staged != null ? staged : handlerStorage.getStackBySlot(slotIndex);
        }

        @Override
        public boolean supportsInsertion()
        {
            return allowInsert;
        }

        @Override
        public boolean supportsExtraction()
        {
            return allowExtract;
        }

        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction)
        {
            if (!allowInsert || resource == null || resource.isBlank() || maxAmount <= 0) return 0L;
            ItemStackKey key = new ItemStackKey(resource.toStack(1));
            if (!handlerStorage.isStackValid(slotIndex, key)) return 0L;

            KeyAmount cur = current();
            if (!cur.isEmpty() && !cur.key().equals(key)) return 0L;

            long limit = Math.min(key.getVanillaMaxStackSize(), handlerStorage.getSlotCapacity(slotIndex));
            long currentAmt = cur.isEmpty() ? 0L : cur.amount();
            long canAdd = Math.min(maxAmount, Math.max(0L, limit - currentAmt));
            if (canAdd <= 0) return 0L;

            updateSnapshots(transaction);
            staged = new KeyAmount(key, currentAmt + canAdd);
            return canAdd;
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction)
        {
            if (!allowExtract || resource == null || resource.isBlank() || maxAmount <= 0) return 0L;
            KeyAmount cur = current();
            if (cur.isEmpty() || !(cur.key() instanceof ItemStackKey itemKey)) return 0L;
            ItemStack readStack = itemKey.getReadOnlyStack();
            if (readStack.isEmpty() || !resource.matches(readStack)) return 0L;

            long taken = Math.min(maxAmount, cur.amount());
            if (taken <= 0) return 0L;

            updateSnapshots(transaction);
            long remain = cur.amount() - taken;
            staged = remain <= 0 ? new KeyAmount(EmptyStackKey.INSTANCE, 0L) : new KeyAmount(itemKey, remain);
            return taken;
        }

        @Override
        public boolean isResourceBlank()
        {
            KeyAmount cur = current();
            return cur.isEmpty() || !(cur.key() instanceof ItemStackKey);
        }

        @Override
        public ItemVariant getResource()
        {
            KeyAmount cur = current();
            if (cur.isEmpty() || !(cur.key() instanceof ItemStackKey itemKey)) return ItemVariant.blank();
            ItemStack stack = itemKey.getReadOnlyStack();
            return stack.isEmpty() ? ItemVariant.blank() : ItemVariant.of(stack);
        }

        @Override
        public long getAmount()
        {
            KeyAmount cur = current();
            return (cur.isEmpty() || !(cur.key() instanceof ItemStackKey)) ? 0L : cur.amount();
        }

        @Override
        public long getCapacity()
        {
            KeyAmount cur = current();
            long byType = cur.isEmpty() ? 64L : cur.key().getVanillaMaxStackSize();
            return Math.min(byType, handlerStorage.getSlotCapacity(slotIndex));
        }

        @Override
        protected KeyAmount createSnapshot()
        {
            return current();
        }

        @Override
        protected void readSnapshot(KeyAmount snapshot)
        {
            this.staged = snapshot;
        }

        @Override
        protected void onFinalCommit()
        {
            KeyAmount toCommit = this.staged;
            this.staged = null;
            if (toCommit != null)
            {
                handlerStorage.setStackDirectly(slotIndex, toCommit.key(), toCommit.amount());
            }
        }
    }
}
