package com.wintercogs.beyonddimensions.api.capability.helper.wrapper;

import com.wintercogs.beyonddimensions.api.capability.helper.CapabilityHelper;
import com.wintercogs.beyonddimensions.api.storage.fluid.FluidStack;
import com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 包装外部 Fabric Storage<FluidVariant>（含方块储罐与手持流体桶/便携储罐），
 * 严格按 1 mB = 81 Droplets 换算，并支持桶装倒后的容器物品回写。
 */
public class FluidHandlerWrapper implements IStackHandlerWrapper<FluidStack>
{
    private final Storage<FluidVariant> storage;
    private final CapabilityHelper.MutableItemSlot containerSlot;

    @SuppressWarnings("unchecked")
    public FluidHandlerWrapper(Object fluidHandler)
    {
        if (fluidHandler instanceof CapabilityHelper.ItemCapResult res)
        {
            this.storage = (Storage<FluidVariant>) res.handler();
            this.containerSlot = res.slot();
        }
        else
        {
            this.storage = (Storage<FluidVariant>) fluidHandler;
            this.containerSlot = null;
        }
    }

    private List<StorageView<FluidVariant>> snapshotViews()
    {
        List<StorageView<FluidVariant>> list = new ArrayList<>();
        for (StorageView<FluidVariant> view : storage)
        {
            list.add(view);
        }
        return list;
    }

    @Override
    public ResourceLocation getTypeId()
    {
        return FluidStackKey.ID;
    }

    @Override
    public int getSlots()
    {
        return snapshotViews().size();
    }

    @Override
    public FluidStack getStackInSlot(int slot)
    {
        List<StorageView<FluidVariant>> views = snapshotViews();
        if (slot < 0 || slot >= views.size()) return FluidStack.EMPTY;
        StorageView<FluidVariant> view = views.get(slot);
        if (view.isResourceBlank() || view.getAmount() <= 0) return FluidStack.EMPTY;
        return FluidStack.fromVariant(view.getResource(), view.getAmount());
    }

    @Override
    public long getCapacity(int slot)
    {
        List<StorageView<FluidVariant>> views = snapshotViews();
        if (slot < 0 || slot >= views.size()) return 0L;
        return FluidStack.dropletsToMb(views.get(slot).getCapacity());
    }

    @Override
    public boolean isStackValid(int slot, FluidStack stack)
    {
        return stack != null && !stack.isEmpty();
    }

    @Override
    public long insert(int slot, FluidStack stack, boolean sim)
    {
        return insert(stack, sim);
    }

    @Override
    public long insert(FluidStack stack, boolean sim)
    {
        if (stack == null || stack.isEmpty()) return 0L;
        long reqMb = stack.getAmount();
        long reqDroplets = FluidStack.mbToDroplets(reqMb);
        try (Transaction tx = Transaction.openOuter())
        {
            long insertedDroplets = storage.insert(stack.toFluidVariant(), reqDroplets, tx);
            long insertedMb = FluidStack.dropletsToMb(insertedDroplets);
            if (!sim && insertedDroplets > 0)
            {
                tx.commit();
            }
            return Math.max(0L, reqMb - insertedMb);
        }
    }

    @Override
    public long extract(int slot, long amount, boolean sim)
    {
        if (amount <= 0) return 0L;
        List<StorageView<FluidVariant>> views = snapshotViews();
        if (slot < 0 || slot >= views.size()) return 0L;
        StorageView<FluidVariant> view = views.get(slot);
        if (view.isResourceBlank() || view.getAmount() <= 0) return 0L;
        long reqDroplets = FluidStack.mbToDroplets(amount);
        try (Transaction tx = Transaction.openOuter())
        {
            long extractedDroplets = view.extract(view.getResource(), reqDroplets, tx);
            long extractedMb = FluidStack.dropletsToMb(extractedDroplets);
            if (!sim && extractedDroplets > 0)
            {
                tx.commit();
            }
            return extractedMb;
        }
    }

    @Override
    public long extract(FluidStack stack, boolean sim)
    {
        if (stack == null || stack.isEmpty()) return 0L;
        long reqDroplets = FluidStack.mbToDroplets(stack.getAmount());
        try (Transaction tx = Transaction.openOuter())
        {
            long extractedDroplets = storage.extract(stack.toFluidVariant(), reqDroplets, tx);
            long extractedMb = FluidStack.dropletsToMb(extractedDroplets);
            if (!sim && extractedDroplets > 0)
            {
                tx.commit();
            }
            return extractedMb;
        }
    }

    @Override
    public Optional<ItemStack> getContainer()
    {
        return containerSlot != null ? Optional.of(containerSlot.toItemStack()) : Optional.empty();
    }
}
