package com.wintercogs.beyonddimensions.api.event.dimensionnet;

import com.wintercogs.beyonddimensions.common.block.NetedBlock;
import com.wintercogs.beyonddimensions.common.block.entity.NetedBlockEntity;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * NetedBlock 及其子类与维度网络之间的绑定关系变更事件（Fabric Event 实现）。
 */
public abstract class NetedBlockEvent
{
    public static final Event<Consumer<Bound>> BOUND = EventFactory.createArrayBacked(
            Consumer.class, listeners -> event -> {
                for (Consumer<Bound> l : listeners) l.accept(event);
            });

    public static final Event<Consumer<Unbound>> UNBOUND = EventFactory.createArrayBacked(
            Consumer.class, listeners -> event -> {
                for (Consumer<Unbound> l : listeners) l.accept(event);
            });

    private final int netId;
    private final @NotNull ServerLevel level;
    private final @NotNull BlockPos pos;
    private final @NotNull BlockState blockState;
    private final @NotNull NetedBlock block;
    private final @NotNull NetedBlockEntity blockEntity;

    protected NetedBlockEvent(int netId, @NotNull ServerLevel level,
                              @NotNull BlockPos pos, @NotNull BlockState blockState,
                              @NotNull NetedBlock block, @NotNull NetedBlockEntity blockEntity)
    {
        this.netId = netId;
        this.level = Objects.requireNonNull(level);
        this.pos = Objects.requireNonNull(pos).immutable();
        this.blockState = Objects.requireNonNull(blockState);
        this.block = Objects.requireNonNull(block);
        this.blockEntity = Objects.requireNonNull(blockEntity);
    }

    public int getNetId() { return netId; }
    public @NotNull ServerLevel getLevel() { return level; }
    public @NotNull BlockPos getPos() { return pos; }
    public @NotNull BlockState getBlockState() { return blockState; }
    public @NotNull NetedBlock getBlock() { return block; }
    public @NotNull NetedBlockEntity getBlockEntity() { return blockEntity; }

    public static final class Bound extends NetedBlockEvent
    {
        public Bound(int netId, @NotNull ServerLevel level,
                     @NotNull BlockPos pos, @NotNull BlockState blockState,
                     @NotNull NetedBlock block, @NotNull NetedBlockEntity blockEntity)
        {
            super(netId, level, pos, blockState, block, blockEntity);
        }
    }

    public static final class Unbound extends NetedBlockEvent
    {
        public Unbound(int netId, @NotNull ServerLevel level,
                       @NotNull BlockPos pos, @NotNull BlockState blockState,
                       @NotNull NetedBlock block, @NotNull NetedBlockEntity blockEntity)
        {
            super(netId, level, pos, blockState, block, blockEntity);
        }
    }
}
