package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDBlockIds;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.common.block.*;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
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

public class BDBlocks
{
    public static final BDHolder.BlockHolder<Block> NET_CONTROL = registerBlock(BDBlockIds.NET_CONTROL,
            NetControlBlock::new, BlockBehaviour.Properties.of().strength(4f));

    public static final BDHolder.BlockHolder<Block> NET_INTERFACE = registerBlock(BDBlockIds.NET_INTERFACE,
            NetInterfaceBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> NET_PATHWAY = registerBlock(BDBlockIds.NET_PATHWAY,
            NetPathwayBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> NET_ENERGY_PATHWAY = registerBlock(BDBlockIds.NET_ENERGY_PATHWAY,
            NetEnergyPathwayBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> NET_TERMINAL_BLOCK = registerBlock(BDBlockIds.NET_TERMINAL_BLOCK,
            NetTerminalBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> NET_PUMP_BLOCK = registerBlock(BDBlockIds.NET_PUMP_BLOCK,
            NetPumpBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> NET_HOPPER_BLOCK = registerBlock(BDBlockIds.NET_HOPPER_BLOCK,
            NetHopperBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> NET_FURNACE_BLOCK = registerBlock(BDBlockIds.NET_FURNACE_BLOCK,
            NetFurnaceBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> NET_BLAST_FURNACE_BLOCK = registerBlock(BDBlockIds.NET_BLAST_FURNACE_BLOCK,
            NetBlastFurnaceBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> NET_SMOKER_BLOCK = registerBlock(BDBlockIds.NET_SMOKER_BLOCK,
            NetSmokerBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> NET_STOCK_EMITTER = registerBlock(BDBlockIds.NET_STOCK_EMITTER,
            NetStockEmitterBlock::new, BlockBehaviour.Properties.of().strength(2f));

    public static final BDHolder.BlockHolder<Block> DIMENSIONAL_CONNECT_BLOCK = registerBlock(BDBlockIds.DIMENSIONAL_CONNECT_BLOCK,
            Block::new, BlockBehaviour.Properties.of().strength(2f));

    private static <T extends Block> BDHolder.BlockHolder<T> registerBlock(
            String name, Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties props)
    {
        Identifier id = Identifier.fromNamespaceAndPath(BDConstants.MODID, name);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        T block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(props.setId(blockKey)));
        Registry.register(BuiltInRegistries.ITEM, itemKey,
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));
        return new BDHolder.BlockHolder<>(id, block);
    }

    public static void register()
    {
        // 触发静态初始化完成全部方块与方块物品注册
    }
}
