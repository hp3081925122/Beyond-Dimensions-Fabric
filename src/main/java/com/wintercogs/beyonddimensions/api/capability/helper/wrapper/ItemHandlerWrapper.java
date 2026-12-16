package com.wintercogs.beyonddimensions.api.capability.helper.wrapper;

import com.wintercogs.beyonddimensions.api.capability.helper.CapabilityHelper;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 包装外部 Fabric Storage<ItemVariant>（含方块与物品容器），供网络接口/网络泵/终端槽位统一操作。
 */
public class ItemHandlerWrapper implements IStackHandlerWrapper<ItemStack>
{
    private final Storage<ItemVariant> storage;
    private final CapabilityHelper.MutableItemSlot containerSlot;

    @SuppressWarnings("unchecked")
    public ItemHandlerWrapper(Object itemHandler)
    {
        if (itemHandler instanceof CapabilityHelper.ItemCapResult res)
        {
            this.storage = (Storage<ItemVariant>) res.handler();
            this.containerSlot = res.slot();
        }
        else
        {
            this.storage = (Storage<ItemVariant>) itemHandler;
            this.containerSlot = null;
        }
    }

    private List<StorageView<ItemVariant>> snapshotViews()
    {
        List<StorageView<ItemVariant>> list = new ArrayList<>();
        if (storage instanceof SlottedStorage<ItemVariant> slotted)
        {
            for (int i = 0; i < slotted.getSlotCount(); i++)
            {
                list.add(slotted.getSlot(i));
            }
        }
        else
        {
            for (StorageView<ItemVariant> view : storage)
            {
                list.add(view);
            }
        }
        return list;
    }

    @Override
    public ResourceLocation getTypeId()
    {
        return ItemStackKey.ID;
    }

    @Override
    public int getSlots()
    {
        if (storage instanceof SlottedStorage<ItemVariant> slotted)
        {
            return slotted.getSlotCount();
        }
        return snapshotViews().size();
    }

    @Override
    public ItemStack getStackInSlot(int slot)
    {
        List<StorageView<ItemVariant>> views = snapshotViews();
        if (slot < 0 || slot >= views.size()) return ItemStack.EMPTY;
        StorageView<ItemVariant> view = views.get(slot);
        if (view.isResourceBlank() || view.getAmount() <= 0) return ItemStack.EMPTY;
        return view.getResource().toStack((int) Math.min(Integer.MAX_VALUE, view.getAmount()));
    }

    @Override
    public long getCapacity(int slot)
    {
        List<StorageView<ItemVariant>> views = snapshotViews();
        if (slot < 0 || slot >= views.size()) return 0L;
        return views.get(slot).getCapacity();
    }

    @Override
    public boolean isStackValid(int slot, ItemStack stack)
    {
        return stack != null && !stack.isEmpty();
    }

    @Override
    public long insert(int slot, ItemStack stack, boolean sim)
    {
        if (stack == null || stack.isEmpty()) return 0L;
        if (storage instanceof SlottedStorage<ItemVariant> slotted && slot >= 0 && slot < slotted.getSlotCount())
        {
            try (Transaction tx = Transaction.openOuter())
            {
                long inserted = slotted.getSlot(slot).insert(ItemVariant.of(stack), stack.getCount(), tx);
                if (!sim) tx.commit();
                return stack.getCount() - inserted;
            }
        }
        return insert(stack, sim);
    }

    @Override
    public long insert(ItemStack stack, boolean sim)
    {
        if (stack == null || stack.isEmpty()) return 0L;
        try (Transaction tx = Transaction.openOuter())
        {
            long inserted = storage.insert(ItemVariant.of(stack), stack.getCount(), tx);
            if (!sim) tx.commit();
            return stack.getCount() - inserted;
        }
    }

    @Override
    public long extract(int slot, long amount, boolean sim)
    {
        if (amount <= 0) return 0L;
        List<StorageView<ItemVariant>> views = snapshotViews();
        if (slot < 0 || slot >= views.size()) return 0L;
        StorageView<ItemVariant> view = views.get(slot);
        if (view.isResourceBlank() || view.getAmount() <= 0) return 0L;
        try (Transaction tx = Transaction.openOuter())
        {
            long extracted = view.extract(view.getResource(), amount, tx);
            if (!sim) tx.commit();
            return extracted;
        }
    }

    @Override
    public long extract(ItemStack stack, boolean sim)
    {
        if (stack == null || stack.isEmpty()) return 0L;
        try (Transaction tx = Transaction.openOuter())
        {
            long extracted = storage.extract(ItemVariant.of(stack), stack.getCount(), tx);
            if (!sim) tx.commit();
            return extracted;
        }
    }

    @Override
    public Optional<ItemStack> getContainer()
    {
        return containerSlot != null ? Optional.of(containerSlot.toItemStack()) : Optional.empty();
    }
}
