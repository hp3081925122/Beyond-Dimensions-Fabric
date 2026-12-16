package com.wintercogs.beyonddimensions.integration.module.rs.init;

import com.wintercogs.beyonddimensions.api.ids.BDBlockIds;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import com.wintercogs.beyonddimensions.integration.module.rs.block.RSNetPathwayBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Refined Storage 2 联动方块注册表（仅在 refinedstorage 加载时触发）。
 */
public final class RSModuleBlocks
{
    public static final BDHolder.BlockHolder<Block> RS_NET_PATHWAY = registerBlock(
            BDBlockIds.RS_NET_PATHWAY,
            new RSNetPathwayBlock(BlockBehaviour.Properties.of().strength(2f))
    );

    private RSModuleBlocks()
    {
    }

    private static <T extends Block> BDHolder.BlockHolder<T> registerBlock(String name, T block)
    {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, name);
        T registered = Registry.register(BuiltInRegistries.BLOCK, id, block);
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(registered, new Item.Properties()));
        return new BDHolder.BlockHolder<>(id, registered);
    }

    public static void register()
    {
        // 触发静态注册
    }
}
