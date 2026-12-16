package com.wintercogs.beyonddimensions.common.block.entity;

import com.wintercogs.beyonddimensions.api.capability.helper.CapabilityHelper;
import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.util.CapCtx;
import com.wintercogs.beyonddimensions.api.util.USHandler;
import com.wintercogs.beyonddimensions.common.init.BDBlockEntities;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

/** 维度网络通道方块实体：将绑定的维度网络统一存储暴露为 Fabric 物品/流体/能量能力。 */
public class NetPathwayBlockEntity extends NetedBlockEntity
{
    public NetPathwayBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(BDBlockEntities.NET_PATHWAY_BLOCK_ENTITY.get(), pos, blockState);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registerCapability()
    {
        for (Map.Entry<ResourceLocation, BlockApiLookup<?, Direction>> entry : CapabilityHelper.BlockCapabilityMap.entrySet())
        {
            ResourceLocation typeId = entry.getKey();
            BlockApiLookup lookup = entry.getValue();
            lookup.registerForBlockEntity((be, side) -> {
                if (!(be instanceof NetPathwayBlockEntity pathway)) return null;
                DimensionsNet net = pathway.getNet();
                if (net == null) return null;
                USHandler handler = CapabilityHelper.USHandlerMap.get(typeId);
                if (handler == null) return null;
                if (handler.isContextual())
                    return handler.apply(net.getUnifiedStorage(), new CapCtx(pathway.getLevel(), pathway.getBlockPos(), pathway));
                return handler.apply(net.getUnifiedStorage(), null);
            }, BDBlockEntities.NET_PATHWAY_BLOCK_ENTITY.get());
        }
    }
}
