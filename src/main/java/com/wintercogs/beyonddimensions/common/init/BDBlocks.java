package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDBlockIds;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.common.block.*;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Supplier;

public class BDBlocks
{
    public static final BDHolder.BlockHolder<Block> NET_CONTROL = registerBlock(BDBlockIds.NET_CONTROL,
            () -> new NetControlBlock(BlockBehaviour.Properties.of().strength(4f)));

    public static final BDHolder.BlockHolder<Block> NET_INTERFACE = registerBlock(BDBlockIds.NET_INTERFACE,
            () -> new NetInterfaceBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> NET_PATHWAY = registerBlock(BDBlockIds.NET_PATHWAY,
            () -> new NetPathwayBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> NET_ENERGY_PATHWAY = registerBlock(BDBlockIds.NET_ENERGY_PATHWAY,
            () -> new NetEnergyPathwayBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> NET_TERMINAL_BLOCK = registerBlock(BDBlockIds.NET_TERMINAL_BLOCK,
            () -> new NetTerminalBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> NET_PUMP_BLOCK = registerBlock(BDBlockIds.NET_PUMP_BLOCK,
            () -> new NetPumpBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> NET_HOPPER_BLOCK = registerBlock(BDBlockIds.NET_HOPPER_BLOCK,
            () -> new NetHopperBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> NET_FURNACE_BLOCK = registerBlock(BDBlockIds.NET_FURNACE_BLOCK,
            () -> new NetFurnaceBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> NET_BLAST_FURNACE_BLOCK = registerBlock(BDBlockIds.NET_BLAST_FURNACE_BLOCK,
            () -> new NetBlastFurnaceBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> NET_SMOKER_BLOCK = registerBlock(BDBlockIds.NET_SMOKER_BLOCK,
            () -> new NetSmokerBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> NET_STOCK_EMITTER = registerBlock(BDBlockIds.NET_STOCK_EMITTER,
            () -> new NetStockEmitterBlock(BlockBehaviour.Properties.of().strength(2f)));

    public static final BDHolder.BlockHolder<Block> DIMENSIONAL_CONNECT_BLOCK = registerBlock(BDBlockIds.DIMENSIONAL_CONNECT_BLOCK,
            () -> new Block(BlockBehaviour.Properties.of().strength(2f)));

    private static <T extends Block> BDHolder.BlockHolder<T> registerBlock(String name, Supplier<T> supplier)
    {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, name);
        T block = Registry.register(BuiltInRegistries.BLOCK, id, supplier.get());
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()));
        return new BDHolder.BlockHolder<>(id, block);
    }

    public static void register()
    {
        // 触发静态初始化完成全部方块与方块物品注册
    }
}
