package com.wintercogs.beyonddimensions.api.event.dimensionnet;

import com.wintercogs.beyonddimensions.common.item.NetedItem;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * NetedItem 及其子类与维度网络之间的主动绑定/解绑事件（Fabric Event 实现）。
 */
public abstract class NetedItemEvent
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
    private final @NotNull ServerPlayer player;
    private final @NotNull ItemStack stack;
    private final @NotNull NetedItem item;

    protected NetedItemEvent(int netId, @NotNull ServerPlayer player,
                             @NotNull ItemStack stack, @NotNull NetedItem item)
    {
        this.netId = netId;
        this.player = Objects.requireNonNull(player);
        this.stack = Objects.requireNonNull(stack);
        this.item = Objects.requireNonNull(item);
    }

    public int getNetId() { return netId; }
    public @NotNull ServerPlayer getPlayer() { return player; }
    public @NotNull ItemStack getStack() { return stack; }
    public @NotNull NetedItem getItem() { return item; }

    public static final class Bound extends NetedItemEvent
    {
        public Bound(int netId, @NotNull ServerPlayer player,
                     @NotNull ItemStack stack, @NotNull NetedItem item)
        {
            super(netId, player, stack, item);
        }
    }

    public static final class Unbound extends NetedItemEvent
    {
        public Unbound(int netId, @NotNull ServerPlayer player,
                       @NotNull ItemStack stack, @NotNull NetedItem item)
        {
            super(netId, player, stack, item);
        }
    }
}
