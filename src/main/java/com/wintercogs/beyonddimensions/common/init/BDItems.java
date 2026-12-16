package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.ids.BDItemIds;
import com.wintercogs.beyonddimensions.common.item.*;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class BDItems
{
    public static final BDHolder.ItemHolder<Item> NET_CREATER = register(BDItemIds.NET_CREATER, NetCreater::new);

    public static final BDHolder.ItemHolder<Item> NET_MEMBER_INVITER = register(BDItemIds.NET_MEMBER_INVITER, NetMemberInviter::new);

    public static final BDHolder.ItemHolder<Item> NET_MANAGER_INVITER = register(BDItemIds.NET_MANAGER_INVITER, NetManagerInviter::new);

    public static final BDHolder.ItemHolder<Item> UNSTABLE_SPACE_TIME_FRAGMENT = register(BDItemIds.UNSTABLE_SPACE_TIME_FRAGMENT, UnstableSpaceTimeFragment::new);

    public static final BDHolder.ItemHolder<Item> STABLE_SPACE_TIME_FRAGMENT = register(BDItemIds.STABLE_SPACE_TIME_FRAGMENT, Item::new);

    public static final BDHolder.ItemHolder<Item> SPACE_TIME_STABLE_FRAME = register(BDItemIds.SPACE_TIME_STABLE_FRAME, Item::new);

    public static final BDHolder.ItemHolder<Item> SHATTERED_SPACE_TIME_CRYSTALLIZATION = register(BDItemIds.SHATTERED_SPACE_TIME_CRYSTALLIZATION, Item::new);

    public static final BDHolder.ItemHolder<Item> SPACE_TIME_BAR = register(BDItemIds.SPACE_TIME_BAR, Item::new);

    public static final BDHolder.ItemHolder<Item> NET_TERMINAL_ITEM = register(BDItemIds.NET_TERMINAL_ITEM, NetTerminalItem::new);

    public static final BDHolder.ItemHolder<Item> NET_GIFTER = register(BDItemIds.NET_GIFTER, NetGifter::new);

    public static final BDHolder.ItemHolder<Item> NET_DESTROYER = register(BDItemIds.NET_DESTROYER, NetDestroyer::new);

    public static final BDHolder.ItemHolder<Item> MATTER_COMPRESS_BALL = register(BDItemIds.MATTER_COMPRESS_BALL, MatterCompressionBall::new);

    public static final BDHolder.ItemHolder<Item> NET_MAGNET_ITEM = register(BDItemIds.NET_MAGNET_ITEM, NetMagnetItem::new);

    public static final BDHolder.ItemHolder<Item> NET_FEEDER_ITEM = register(BDItemIds.NET_FEEDER_ITEM, NetFeederItem::new);

    public static final BDHolder.ItemHolder<Item> NET_RESTOCKER_ITEM = register(BDItemIds.NET_RESTOCKER_ITEM, NetRestockerItem::new);

    public static final BDHolder.ItemHolder<Item> XP_EXCHANGE_ITEM = register(BDItemIds.XP_EXCHANGE_ITEM, XpExchangeItem::new);

    public static final BDHolder.ItemHolder<Item> MACHINE_CONFIG_CARD = register(BDItemIds.MACHINE_CONFIG_CARD,
            props -> new MachineConfigCardItem(props.stacksTo(1)));

    public static final BDHolder.ItemHolder<Item> ERROR_DATA = register(BDItemIds.ERROR_DATA, ErrorDataItem::new);

    public static final BDHolder.ItemHolder<Item> TEST_ITEM_GENERATE = register(BDItemIds.TEST_ITEM_GENERATE, TestItem_ItemGenerate::new);

    private static <T extends Item> BDHolder.ItemHolder<T> register(String name, Function<Item.Properties, T> factory)
    {
        Identifier id = Identifier.fromNamespaceAndPath(BDConstants.MODID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        T item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
        return new BDHolder.ItemHolder<>(id, item);
    }

    public static void register()
    {
        // 触发静态初始化完成全部物品注册
    }
}
