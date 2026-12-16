package com.wintercogs.beyonddimensions.integration.module.ae2;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.storage.StorageCells;
import com.wintercogs.beyonddimensions.api.storage.fluid.FluidStack;
import com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.beyonddimensions.integration.BDIntegrationModule;
import com.wintercogs.beyonddimensions.integration.IIntegrationModule;
import com.wintercogs.beyonddimensions.integration.OtherModIds;
import com.wintercogs.beyonddimensions.integration.module.ae2.init.AE2ModuleItems;
import com.wintercogs.beyonddimensions.integration.module.ae2.me.CellHandler;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/** Fabric 1.20.1 Applied Energistics 2 联动模块。 */
@BDIntegrationModule(modId = OtherModIds.AE2)
public class AE2Module implements IIntegrationModule
{
    @Override
    public String modId()
    {
        return OtherModIds.AE2;
    }

    @Override
    public void onBootstrap()
    {
        AE2ModuleItems.register();
    }

    @Override
    public void onCommonSetup()
    {
        AEHelper.ISTACK_TO_AEKEY_MAP.put(ItemStackKey.ID, stackType -> Optional.ofNullable(AEItemKey.of((ItemStack) stackType.copyStack())));
        AEHelper.ISTACK_TO_AEKEY_MAP.put(FluidStackKey.ID, stackType -> {
            FluidStack fluid = (FluidStack) stackType.copyStack();
            if (fluid.isEmpty()) return Optional.empty();
            return Optional.ofNullable(AEFluidKey.of(fluid.getFluid(), fluid.getTag()));
        });
        AEHelper.AEKEY_TO_STACK_TYPE_MAP.put(AEKeyType.items(), key -> Optional.of(new ItemStackKey(((AEItemKey) key).toStack(1))));
        AEHelper.AEKEY_TO_STACK_TYPE_MAP.put(AEKeyType.fluids(), key -> {
            AEFluidKey fluidKey = (AEFluidKey) key;
            return Optional.of(new FluidStackKey(FluidStack.fromVariantMb(fluidKey.toVariant(), 1)));
        });

        StorageCells.addCellHandler(CellHandler.INSTANCE);
    }

    @Override
    public void onItemCreativeTabCollect(CreativeModeTab.ItemDisplayParameters displayParameters, CreativeModeTab.Output output)
    {
        output.accept(AE2ModuleItems.NET_AE_STORAGE_CELL.get());
    }
}
