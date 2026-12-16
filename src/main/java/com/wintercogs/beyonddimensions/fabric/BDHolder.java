package com.wintercogs.beyonddimensions.fabric;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * 轻量注册对象句柄，兼容原版 DeferredHolder / DeferredBlock / DeferredItem 的常用读取接口。
 */
public class BDHolder<T> implements Supplier<T>
{
    private final Identifier id;
    private final T value;

    public BDHolder(Identifier id, T value)
    {
        this.id = Objects.requireNonNull(id);
        this.value = Objects.requireNonNull(value);
    }

    @Override
    public @NotNull T get()
    {
        return value;
    }

    public @NotNull T value()
    {
        return value;
    }

    public @NotNull Identifier getId()
    {
        return id;
    }

    /**
     * 方块专用注册句柄，支持作为 ItemLike 直接传入配方/创造标签等接口。
     */
    public static final class BlockHolder<B extends Block> extends BDHolder<B> implements ItemLike
    {
        public BlockHolder(Identifier id, B value)
        {
            super(id, value);
        }

        @Override
        public @NotNull Item asItem()
        {
            return get().asItem();
        }
    }

    /**
     * 物品专用注册句柄，支持作为 ItemLike 直接传入。
     */
    public static final class ItemHolder<I extends Item> extends BDHolder<I> implements ItemLike
    {
        public ItemHolder(Identifier id, I value)
        {
            super(id, value);
        }

        @Override
        public @NotNull Item asItem()
        {
            return get();
        }
    }
}
