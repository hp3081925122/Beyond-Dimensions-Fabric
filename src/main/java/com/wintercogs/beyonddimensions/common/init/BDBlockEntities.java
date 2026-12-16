package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.common.block.entity.*;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class BDBlockEntities
{
    public static final BDHolder<BlockEntityType<NetInterfaceBlockEntity>> NET_INTERFACE_BLOCK_ENTITY = register(
            "net_interface_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetInterfaceBlockEntity::new, BDBlocks.NET_INTERFACE.get()).build());

    public static final BDHolder<BlockEntityType<NetPathwayBlockEntity>> NET_PATHWAY_BLOCK_ENTITY = register(
            "net_pathway_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetPathwayBlockEntity::new, BDBlocks.NET_PATHWAY.get()).build());

    public static final BDHolder<BlockEntityType<NetEnergyPathwayBlockEntity>> NET_ENERGY_PATHWAY_BLOCK_ENTITY = register(
            "net_energy_pathway_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetEnergyPathwayBlockEntity::new, BDBlocks.NET_ENERGY_PATHWAY.get()).build());

    public static final BDHolder<BlockEntityType<NetTerminalBlockEntity>> NET_TERMINAL_BLOCK_ENTITY = register(
            "net_terminal_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetTerminalBlockEntity::new, BDBlocks.NET_TERMINAL_BLOCK.get()).build());

    public static final BDHolder<BlockEntityType<NetPumpBlockEntity>> NET_PUMP_BLOCK_ENTITY = register(
            "net_pump_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetPumpBlockEntity::new, BDBlocks.NET_PUMP_BLOCK.get()).build());

    public static final BDHolder<BlockEntityType<NetHopperBlockEntity>> NET_HOPPER_BLOCK_ENTITY = register(
            "net_hopper_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetHopperBlockEntity::new, BDBlocks.NET_HOPPER_BLOCK.get()).build());

    public static final BDHolder<BlockEntityType<NetFurnaceBlockEntity>> NET_FURNACE_BLOCK_ENTITY = register(
            "net_furnace_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetFurnaceBlockEntity::new, BDBlocks.NET_FURNACE_BLOCK.get()).build());

    public static final BDHolder<BlockEntityType<NetBlastFurnaceBlockEntity>> NET_BLAST_FURNACE_BLOCK_ENTITY = register(
            "net_blast_furnace_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetBlastFurnaceBlockEntity::new, BDBlocks.NET_BLAST_FURNACE_BLOCK.get()).build());

    public static final BDHolder<BlockEntityType<NetSmokerBlockEntity>> NET_SMOKER_BLOCK_ENTITY = register(
            "net_smoker_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetSmokerBlockEntity::new, BDBlocks.NET_SMOKER_BLOCK.get()).build());

    public static final BDHolder<BlockEntityType<NetStockEmitterBlockEntity>> NET_STOCK_EMITTER_BLOCK_ENTITY = register(
            "net_stock_emitter_block_entity",
            () -> FabricBlockEntityTypeBuilder.create(NetStockEmitterBlockEntity::new, BDBlocks.NET_STOCK_EMITTER.get()).build());

    private static <T extends BlockEntity> BDHolder<BlockEntityType<T>> register(String name, Supplier<BlockEntityType<T>> supplier)
    {
        Identifier id = Identifier.fromNamespaceAndPath(BDConstants.MODID, name);
        BlockEntityType<T> type = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, supplier.get());
        return new BDHolder<>(id, type);
    }

    public static void register()
    {
        // 触发静态初始化完成全部方块实体注册
    }
}
