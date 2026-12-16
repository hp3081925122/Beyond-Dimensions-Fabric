package com.wintercogs.beyonddimensions.api.capability.helper.wrapper;

import com.wintercogs.beyonddimensions.api.capability.helper.CapabilityHelper;
import com.wintercogs.beyonddimensions.api.longtype.EnergyType;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EnergyStackKey;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import team.reborn.energy.api.EnergyStorage;

import java.util.Optional;

/**
 * 包装外部 Team Reborn EnergyStorage（含方块与便携电池），供维度网络统一充放电交互。
 */
public class EnergyHandlerWrapper implements IStackHandlerWrapper<EnergyType>
{
    private final EnergyStorage energyStorage;
    private final CapabilityHelper.MutableItemSlot containerSlot;

    public EnergyHandlerWrapper(Object energyStorage)
    {
        if (energyStorage instanceof CapabilityHelper.ItemCapResult res)
        {
            this.energyStorage = (EnergyStorage) res.handler();
            this.containerSlot = res.slot();
        }
        else
        {
            this.energyStorage = (EnergyStorage) energyStorage;
            this.containerSlot = null;
        }
    }

    @Override
    public ResourceLocation getTypeId()
    {
        return EnergyStackKey.ID;
    }

    @Override
    public int getSlots()
    {
        return 1;
    }

    @Override
    public EnergyType getStackInSlot(int slot)
    {
        return new EnergyType(energyStorage.getAmount());
    }

    @Override
    public long getCapacity(int slot)
    {
        return energyStorage.getCapacity();
    }

    @Override
    public boolean isStackValid(int slot, EnergyType stack)
    {
        return true;
    }

    @Override
    public long insert(int slot, EnergyType stack, boolean sim)
    {
        return insert(stack, sim);
    }

    @Override
    public long insert(EnergyType stack, boolean sim)
    {
        if (stack == null || stack.getStackCount() <= 0) return 0L;
        long amount = stack.getStackCount();
        try (Transaction tx = Transaction.openOuter())
        {
            long accepted = energyStorage.insert(amount, tx);
            if (!sim && accepted > 0) tx.commit();
            return amount - accepted;
        }
    }

    @Override
    public long extract(int slot, long amount, boolean sim)
    {
        if (amount <= 0) return 0L;
        try (Transaction tx = Transaction.openOuter())
        {
            long extracted = energyStorage.extract(amount, tx);
            if (!sim && extracted > 0) tx.commit();
            return extracted;
        }
    }

    @Override
    public long extract(EnergyType stack, boolean sim)
    {
        if (stack == null || stack.getStackCount() <= 0) return 0L;
        return extract(0, stack.getStackCount(), sim);
    }

    @Override
    public Optional<ItemStack> getContainer()
    {
        return containerSlot != null ? Optional.of(containerSlot.toItemStack()) : Optional.empty();
    }
}
