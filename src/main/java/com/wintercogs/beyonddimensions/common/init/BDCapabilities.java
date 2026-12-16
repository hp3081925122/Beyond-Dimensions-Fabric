package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.common.block.entity.BaseNetFurnaceBlockEntity;
import com.wintercogs.beyonddimensions.common.block.entity.NetEnergyPathwayBlockEntity;
import com.wintercogs.beyonddimensions.common.block.entity.NetInterfaceBlockEntity;
import com.wintercogs.beyonddimensions.common.block.entity.NetPathwayBlockEntity;

/**
 * 统一注册所有维度方块实体的 Fabric Transfer API 与 Team Reborn Energy API 能力。
 */
public class BDCapabilities
{
    public static void register()
    {
        BaseNetFurnaceBlockEntity.registerItemHandlerCapability(BDBlockEntities.NET_FURNACE_BLOCK_ENTITY);
        BaseNetFurnaceBlockEntity.registerItemHandlerCapability(BDBlockEntities.NET_BLAST_FURNACE_BLOCK_ENTITY);
        BaseNetFurnaceBlockEntity.registerItemHandlerCapability(BDBlockEntities.NET_SMOKER_BLOCK_ENTITY);
        NetInterfaceBlockEntity.registerCapability();
        NetPathwayBlockEntity.registerCapability();
        NetEnergyPathwayBlockEntity.registerCapability();
    }
}
