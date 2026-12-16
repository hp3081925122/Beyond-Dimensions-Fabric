package com.wintercogs.beyonddimensions.integration.module.ae2.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.ids.BDItemIds;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import com.wintercogs.beyonddimensions.integration.module.ae2.item.NetAEStorageCell;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/** Fabric 1.20.1 AE2 联动存储元件注册。 */
public class AE2ModuleItems
{
    public static final BDHolder.ItemHolder<Item> NET_AE_STORAGE_CELL = register(
            BDItemIds.NET_AE_STORAGE_CELL,
            new NetAEStorageCell(new Item.Properties())
    );

    private static <T extends Item> BDHolder.ItemHolder<T> register(String name, T item)
    {
        ResourceLocation id = new ResourceLocation(BDConstants.MODID, name);
        Registry.register(BuiltInRegistries.ITEM, id, item);
        return new BDHolder.ItemHolder<>(id, item);
    }

    public static void register()
    {
        // 触发静态初始化完成物品注册
    }
}
