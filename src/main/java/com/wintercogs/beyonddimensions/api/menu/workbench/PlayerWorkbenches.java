package com.wintercogs.beyonddimensions.api.menu.workbench;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wintercogs.beyonddimensions.common.init.BDAttachments;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 玩家留在工作台里的物品与工作台的偏好：所有存储界面共用这一份，保存在服务器的玩家数据里，死亡后保留。
 */
public final class PlayerWorkbenches
{
    public static final Codec<PlayerWorkbenches> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, ItemStack.OPTIONAL_CODEC.listOf())
                    .optionalFieldOf("workbenches", Map.of())
                    .forGetter(PlayerWorkbenches::encodeWorkbenches),
            Codec.BOOL.optionalFieldOf("keep", false).forGetter(PlayerWorkbenches::keep),
            Codec.BOOL.optionalFieldOf("return_to_storage", false).forGetter(PlayerWorkbenches::returnToStorage)
    ).apply(instance, PlayerWorkbenches::fromCodec));

    private final Map<ResourceLocation, NonNullList<ItemStack>> items = new LinkedHashMap<>();
    private boolean keep;
    private boolean returnToStorage;

    @SuppressWarnings("UnstableApiUsage")
    public static PlayerWorkbenches of(Player player)
    {
        return player.getAttachedOrCreate(BDAttachments.WORKBENCHES);
    }

    private static PlayerWorkbenches fromCodec(Map<ResourceLocation, List<ItemStack>> encoded, boolean keep, boolean returnToStorage)
    {
        PlayerWorkbenches result = new PlayerWorkbenches();
        for (var entry : encoded.entrySet())
        {
            List<ItemStack> raw = entry.getValue();
            NonNullList<ItemStack> list = NonNullList.withSize(raw.size(), ItemStack.EMPTY);
            for (int i = 0; i < raw.size(); i++)
            {
                ItemStack stack = raw.get(i);
                list.set(i, stack == null ? ItemStack.EMPTY : stack.copy());
            }
            result.items.put(entry.getKey(), list);
        }
        result.keep = keep;
        result.returnToStorage = returnToStorage;
        return result;
    }

    private Map<ResourceLocation, List<ItemStack>> encodeWorkbenches()
    {
        Map<ResourceLocation, List<ItemStack>> out = new LinkedHashMap<>();
        for (var entry : items.entrySet())
        {
            if (entry.getValue().stream().allMatch(ItemStack::isEmpty))
                continue;
            List<ItemStack> list = new ArrayList<>(entry.getValue().size());
            for (ItemStack stack : entry.getValue())
                list.add(stack == null ? ItemStack.EMPTY : stack.copy());
            out.put(entry.getKey(), list);
        }
        return out;
    }

    /**
     * 工作台 {@code workbench} 保留的物品，共 {@code size} 格；菜单打开期间可以直接当作它的容器内容
     */
    public NonNullList<ItemStack> items(ResourceLocation workbench, int size)
    {
        NonNullList<ItemStack> list = items.get(workbench);
        if (list != null && list.size() == size)
            return list;
        NonNullList<ItemStack> resized = NonNullList.withSize(size, ItemStack.EMPTY);
        if (list != null)
        {
            for (int i = 0; i < Math.min(size, list.size()); i++)
                resized.set(i, list.get(i));
        }
        items.put(workbench, resized);
        return resized;
    }

    public boolean keep()
    {
        return keep;
    }

    public boolean returnToStorage()
    {
        return returnToStorage;
    }

    public void setPreference(boolean returnToStorage, boolean keep)
    {
        this.returnToStorage = returnToStorage;
        this.keep = keep;
    }
}
