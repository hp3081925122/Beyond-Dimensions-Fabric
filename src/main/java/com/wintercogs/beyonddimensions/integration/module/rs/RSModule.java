package com.wintercogs.beyonddimensions.integration.module.rs;

import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.refinedmods.refinedstorage.common.support.resource.ResourceTypes;
import com.wintercogs.beyonddimensions.api.storage.fluid.FluidStack;
import com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.beyonddimensions.integration.IIntegrationModule;
import com.wintercogs.beyonddimensions.integration.OtherModIds;
import com.wintercogs.beyonddimensions.integration.module.rs.block.entity.RSNetPathwayBlockEntity;
import com.wintercogs.beyonddimensions.integration.module.rs.init.RSModuleBlockEntities;
import com.wintercogs.beyonddimensions.integration.module.rs.init.RSModuleBlocks;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Refined Storage 2 联动模块：注册 RS 网络通道方块、方块实体、资源映射及外部存储工厂。
 */
public class RSModule implements IIntegrationModule
{
    @Override
    public String modId()
    {
        return OtherModIds.REFINED_STORAGE;
    }

    @Override
    public void onBootstrap()
    {
        RSModuleBlocks.register();
        RSModuleBlockEntities.register();

        // 区块卸载时清理外部存储增量订阅，防止悬挂引用
        ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((blockEntity, world) -> {
            if (blockEntity instanceof RSNetPathwayBlockEntity rsBe)
            {
                rsBe.onChunkUnloaded();
            }
        });
    }

    @Override
    public void onCommonSetup()
    {
        RSHelper.ISTACK_TO_RSKEY_MAP.put(ItemStackKey.ID, stackType -> Optional.of(ItemResource.ofItemStack((ItemStack) stackType.copyStack())));
        RSHelper.ISTACK_TO_RSKEY_MAP.put(FluidStackKey.ID, stackType -> {
            FluidStack stack = (FluidStack) stackType.copyStack();
            return Optional.of(new FluidResource(stack.getFluid(), stack.getComponentsPatch()));
        });

        RSHelper.RSKEY_TO_STACK_TYPE_MAP.put(ResourceTypes.ITEM, key -> Optional.of(new ItemStackKey(((ItemResource) key).toItemStack())));
        RSHelper.RSKEY_TO_STACK_TYPE_MAP.put(ResourceTypes.FLUID, key -> {
            FluidResource fluidKey = (FluidResource) key;
            FluidStack stack = new FluidStack(fluidKey.fluid(), 1, fluidKey.components());
            return Optional.of(new FluidStackKey(stack));
        });

        BDRSPlugin.register();
    }

    @Override
    public void onBlockCreativeTabCollect(CreativeModeTab.ItemDisplayParameters displayParameters, CreativeModeTab.Output output)
    {
        output.accept(RSModuleBlocks.RS_NET_PATHWAY);
    }
}
