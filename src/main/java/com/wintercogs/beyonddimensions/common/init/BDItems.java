package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.ids.BDItemIds;
import com.wintercogs.beyonddimensions.common.item.*;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public class BDItems
{
    public static final BDHolder.ItemHolder<Item> NET_CREATER = register(BDItemIds.NET_CREATER,
            () -> new NetCreater(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> NET_MEMBER_INVITER = register(BDItemIds.NET_MEMBER_INVITER,
            () -> new NetMemberInviter(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> NET_MANAGER_INVITER = register(BDItemIds.NET_MANAGER_INVITER,
            () -> new NetManagerInviter(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> UNSTABLE_SPACE_TIME_FRAGMENT = register(BDItemIds.UNSTABLE_SPACE_TIME_FRAGMENT,
            () -> new UnstableSpaceTimeFragment(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> STABLE_SPACE_TIME_FRAGMENT = register(BDItemIds.STABLE_SPACE_TIME_FRAGMENT,
            () -> new Item(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> SPACE_TIME_STABLE_FRAME = register(BDItemIds.SPACE_TIME_STABLE_FRAME,
            () -> new Item(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> SHATTERED_SPACE_TIME_CRYSTALLIZATION = register(BDItemIds.SHATTERED_SPACE_TIME_CRYSTALLIZATION,
            () -> new Item(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> SPACE_TIME_BAR = register(BDItemIds.SPACE_TIME_BAR,
            () -> new Item(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> NET_TERMINAL_ITEM = register(BDItemIds.NET_TERMINAL_ITEM,
            () -> new NetTerminalItem(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> NET_GIFTER = register(BDItemIds.NET_GIFTER,
            () -> new NetGifter(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> NET_DESTROYER = register(BDItemIds.NET_DESTROYER,
            () -> new NetDestroyer(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> MATTER_COMPRESS_BALL = register(BDItemIds.MATTER_COMPRESS_BALL,
            () -> new MatterCompressionBall(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> NET_MAGNET_ITEM = register(BDItemIds.NET_MAGNET_ITEM,
            () -> new NetMagnetItem(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> NET_FEEDER_ITEM = register(BDItemIds.NET_FEEDER_ITEM,
            () -> new NetFeederItem(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> NET_RESTOCKER_ITEM = register(BDItemIds.NET_RESTOCKER_ITEM,
            () -> new NetRestockerItem(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> XP_EXCHANGE_ITEM = register(BDItemIds.XP_EXCHANGE_ITEM,
            () -> new XpExchangeItem(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> MACHINE_CONFIG_CARD = register(BDItemIds.MACHINE_CONFIG_CARD,
            () -> new MachineConfigCardItem(new Item.Properties().stacksTo(1)));

    public static final BDHolder.ItemHolder<Item> ERROR_DATA = register(BDItemIds.ERROR_DATA,
            () -> new ErrorDataItem(new Item.Properties()));

    public static final BDHolder.ItemHolder<Item> TEST_ITEM_GENERATE = register(BDItemIds.TEST_ITEM_GENERATE,
            () -> new TestItem_ItemGenerate(new Item.Properties()));

    private static <T extends Item> BDHolder.ItemHolder<T> register(String name, Supplier<T> supplier)
    {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, name);
        T item = Registry.register(BuiltInRegistries.ITEM, id, supplier.get());
        return new BDHolder.ItemHolder<>(id, item);
    }

    public static void register()
    {
        // 触发静态初始化完成全部物品注册
    }
}
