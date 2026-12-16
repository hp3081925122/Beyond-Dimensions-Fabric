package com.wintercogs.beyonddimensions.integration.module.rs.init;

import com.wintercogs.beyonddimensions.api.ids.BDBlockIds;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import com.wintercogs.beyonddimensions.integration.module.rs.block.RSNetPathwayBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/**
 * Refined Storage 2 联动方块注册表（仅在 refinedstorage 加载时触发）。
 */
public final class RSModuleBlocks
{
    public static final BDHolder.BlockHolder<Block> RS_NET_PATHWAY = registerBlock(
            BDBlockIds.RS_NET_PATHWAY,
            RSNetPathwayBlock::new,
            BlockBehaviour.Properties.of().strength(2f)
    );

    private RSModuleBlocks()
    {
    }

    private static <T extends Block> BDHolder.BlockHolder<T> registerBlock(
            String name, Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties props)
    {
        Identifier id = Identifier.fromNamespaceAndPath(BDConstants.MODID, name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        T registered = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(props.setId(blockKey)));
        Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(registered, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));
        return new BDHolder.BlockHolder<>(id, registered);
    }

    public static void register()
    {
        // 触发静态注册
    }
}
