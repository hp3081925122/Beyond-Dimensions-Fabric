package com.wintercogs.beyonddimensions.common.block.entity;

import com.wintercogs.beyonddimensions.api.capability.helper.unordered.EnergyUnifiedStorageHandler;
import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.machine.MachineType;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EnergyStackKey;
import com.wintercogs.beyonddimensions.common.init.BDBlockEntities;
import com.wintercogs.beyonddimensions.common.init.BDMachineSettings;
import com.wintercogs.beyonddimensions.common.init.BDMachineTypes;
import com.wintercogs.beyonddimensions.common.machine.MachineSides;
import com.wintercogs.beyonddimensions.common.machine.setting.PopMode;
import com.wintercogs.beyonddimensions.common.machine.setting.SideMode;
import com.wintercogs.beyonddimensions.common.menu.NetEnergyMenu;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public class NetEnergyPathwayBlockEntity extends BaseMachineBlockEntity implements MenuProvider
{
    private final Direction[] directions = Direction.values();

    public NetEnergyPathwayBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(BDBlockEntities.NET_ENERGY_PATHWAY_BLOCK_ENTITY.get(), pos, blockState);
    }

    public static void registerCapability()
    {
        EnergyStorage.SIDED.registerForBlockEntity(
                (be, side) -> be.energyFor(side),
                BDBlockEntities.NET_ENERGY_PATHWAY_BLOCK_ENTITY.get()
        );
    }

    private @Nullable EnergyStorage energyFor(@Nullable Direction side)
    {
        SideMode mode = MachineSides.mode(this, side);
        if (mode == SideMode.NONE)
            return null;
        DimensionsNet net = getNetId() < 0 ? null : getNet();
        if (net == null)
            return EnergyStorage.EMPTY;
        boolean receives = mode.allowsInput() && !(mode.allowsOutput() && getPopMode() == PopMode.OPEN);
        return new EnergyUnifiedStorageHandler(net.getUnifiedStorage(), receives, mode.allowsOutput());
    }

    @Override
    public MachineType machineType()
    {
        return BDMachineTypes.NET_ENERGY_PATHWAY.get();
    }

    public PopMode getPopMode()
    {
        return setting(BDMachineSettings.POP.get());
    }

    public void setPopMode(PopMode newMode)
    {
        setSetting(BDMachineSettings.POP.get(), newMode);
    }

    @Override
    protected void onSettingsChanged()
    {
        super.onSettingsChanged();
    }

    @Override
    public boolean shouldWork()
    {
        return super.shouldWork() && getNet() != null;
    }

    @Override
    public int getTicksPerWork()
    {
        return 1;
    }

    @Override
    public void workContent()
    {
        super.workContent();
        if (getPopMode() == PopMode.OPEN)
        {
            popEnergy();
        }
    }

    private void popEnergy()
    {
        DimensionsNet net = getNet();
        if (net == null || level == null)
        {
            return;
        }

        for (Direction dir : directions)
        {
            if (!MachineSides.mode(this, dir).allowsOutput())
                continue;
            BlockPos targetPos = this.getBlockPos().relative(dir);
            BlockEntity neighbor = level.getBlockEntity(targetPos);
            if (neighbor != null && !(neighbor instanceof NetedBlockEntity))
            {
                EnergyStorage otherStorage = EnergyStorage.SIDED.find(level, targetPos, dir.getOpposite());
                if (otherStorage != null && otherStorage.supportsInsertion())
                {
                    net.getUnifiedStorage().extractInto(EnergyStackKey.INSTANCE, Integer.MAX_VALUE, false,
                            offer -> {
                                try (Transaction sim = Transaction.openOuter())
                                {
                                    return otherStorage.insert(offer.amount(), sim);
                                }
                            },
                            taken -> {
                                try (Transaction tx = Transaction.openOuter())
                                {
                                    long inserted = otherStorage.insert(taken.amount(), tx);
                                    tx.commit();
                                    return taken.amount() - inserted;
                                }
                            });
                }
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);
    }

    @Override
    public @NotNull Component getDisplayName()
    {
        return Component.translatable("menu.title.beyonddimensions.net_energy_menu");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory, Player player)
    {
        return new NetEnergyMenu(containerId, player.getInventory(), this);
    }
}
