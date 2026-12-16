package com.wintercogs.beyonddimensions.common.block.entity;

import com.wintercogs.beyonddimensions.api.capability.helper.CapabilityHelper;
import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.util.CapCtx;
import com.wintercogs.beyonddimensions.api.util.USHandler;
import com.wintercogs.beyonddimensions.common.init.BDBlockEntities;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 维度网络通道方块实体：将已注册的全部统一存储能力暴露给相邻方块。
 */
public class NetPathwayBlockEntity extends NetedBlockEntity
{
    public NetPathwayBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(BDBlockEntities.NET_PATHWAY_BLOCK_ENTITY.get(), pos, blockState);
    }

    @SuppressWarnings("unchecked")
    public static void registerCapability()
    {
        CapabilityHelper.BlockCapabilityMap.forEach(
                (resourceLocation, rawLookup) -> {
                    USHandler handler = CapabilityHelper.USHandlerMap.get(resourceLocation);
                    if (handler == null || rawLookup == null)
                    {
                        return;
                    }
                    BlockApiLookup<Object, Direction> lookup = (BlockApiLookup<Object, Direction>) rawLookup;
                    lookup.registerForBlockEntity(
                            (be, side) -> {
                                DimensionsNet net = be.getNet();
                                if (net != null)
                                {
                                    if (handler.isContextual())
                                        return handler.apply(net.getUnifiedStorage(), new CapCtx(be.level, be.getBlockPos(), be));
                                    else
                                        return handler.apply(net.getUnifiedStorage(), null);
                                }
                                return null;
                            },
                            BDBlockEntities.NET_PATHWAY_BLOCK_ENTITY.get()
                    );
                }
        );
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
}
