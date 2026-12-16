package com.wintercogs.beyonddimensions.integration;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

/**
 * 统一饰品槽位查询门面（同时兼容 Trinkets 与 Accessories，不硬依赖任一饰品模组）。
 */
public final class AccessorySlotHelper
{
    public interface Provider
    {
        /**
         * 查找玩家饰品栏中第一个满足条件的物品堆。
         */
        @Nullable ItemStack findFirst(Player player, Predicate<ItemStack> predicate);

        /**
         * 收集玩家饰品栏中所有满足条件的物品堆。
         */
        void collectAll(Player player, Predicate<ItemStack> predicate, List<ItemStack> out);
    }

    private static final List<Provider> PROVIDERS = new CopyOnWriteArrayList<>();

    private AccessorySlotHelper()
    {
    }

    public static void registerProvider(Provider provider)
    {
        if (provider != null && !PROVIDERS.contains(provider))
        {
            PROVIDERS.add(provider);
        }
    }

    @Nullable
    public static ItemStack findFirst(Player player, Predicate<ItemStack> predicate)
    {
        if (player == null || predicate == null)
        {
            return null;
        }
        for (Provider provider : PROVIDERS)
        {
            ItemStack found = provider.findFirst(player, predicate);
            if (found != null && !found.isEmpty())
            {
                return found;
            }
        }
        return null;
    }

    public static List<ItemStack> collectAll(Player player, Predicate<ItemStack> predicate)
    {
        List<ItemStack> result = new ArrayList<>();
        if (player == null || predicate == null)
        {
            return result;
        }
        for (Provider provider : PROVIDERS)
        {
            provider.collectAll(player, predicate, result);
        }
        return result;
    }
}
