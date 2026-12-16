package com.wintercogs.beyonddimensions.common.init;

import com.mojang.serialization.Codec;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.machine.MachineSettings;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.common.component.ItemStackContents;
import com.wintercogs.beyonddimensions.common.component.MachineConfigCardContents;
import com.wintercogs.beyonddimensions.common.machine.setting.*;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * 模组数据组件注册（Fabric 1.21.1）
 */
public class BDDataComponents
{
    // 存储维度 id
    public static final DataComponentType<Integer> NET_ID_DATA = register(
            "net_id", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT)
    );

    // 存储不稳定时空碎片的倒计时
    public static final DataComponentType<Long> LONG_DATA = register(
            "long_data", builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG)
    );

    public static final DataComponentType<Long> TIME_LINE = register(
            "time_line", builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG)
    );

    // 物品机器的设置，见 MachineItem；旧版本每项设置是下方的一个独立组件，读档时迁移
    public static final DataComponentType<MachineSettings> MACHINE_SETTINGS = register(
            "machine_settings", builder -> builder.persistent(MachineSettings.CODEC).networkSynchronized(ByteBufCodecs.fromCodec(MachineSettings.CODEC))
    );

    // 机器配置卡记下的机器类型与配置
    public static final DataComponentType<MachineConfigCardContents> MACHINE_CONFIG_CARD = register(
            "machine_config_card", builder -> builder.persistent(MachineConfigCardContents.CODEC).networkSynchronized(MachineConfigCardContents.STREAM_CODEC)
    );

    // 错误数据封装的原始存档内容：{raw: 原样的 NBT}
    public static final DataComponentType<CompoundTag> ERROR_DATA = register(
            "error_data", builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
    );

    public static final DataComponentType<ItemStackContents> CRAFT_SLOTS = register(
            "craft_slots", builder -> builder.persistent(ItemStackContents.CODEC).networkSynchronized(ItemStackContents.STREAM_CODEC)
    );

    public static final DataComponentType<List<KeyAmount>> ISTACK_SLOTS = register(
            "istack_slots", builder -> builder.persistent(KeyAmount.CODEC.listOf()).networkSynchronized(
                    ByteBufCodecs.collection(ArrayList::new, KeyAmount.STREAM_CODEC)
            )
    );

    public static final DataComponentType<RedStoneControlMode> CONTROL_MODE = registerEnum("control_mode", RedStoneControlMode.class);
    public static final DataComponentType<FilterMode> FILTER_MODE = registerEnum("filter_mode", FilterMode.class);
    public static final DataComponentType<FuzzyMode> FUZZY_MODE = registerEnum("fuzzy_mode", FuzzyMode.class);
    public static final DataComponentType<ReceiveMode> RECEIVE_MODE = registerEnum("receive_mode", ReceiveMode.class);
    public static final DataComponentType<HopperNBTMode> HOPPER_NBT_MODE = registerEnum("hopper_nbt_mode", HopperNBTMode.class);
    public static final DataComponentType<HopperFluidMode> HOPPER_FLUID_MODE = registerEnum("hopper_fluid_mode", HopperFluidMode.class);
    public static final DataComponentType<HopperRangeMode> HOPPER_RANGE_MODE = registerEnum("hopper_range_mode", HopperRangeMode.class);
    public static final DataComponentType<FeederMode> FEEDER_MODE = registerEnum("feeder_mode", FeederMode.class);
    public static final DataComponentType<HopperItemMode> HOPPER_ITEM_MODE = registerEnum("hopper_item_mode", HopperItemMode.class);
    public static final DataComponentType<HopperXpMode> HOPPER_XP_MODE = registerEnum("hopper_xp_mode", HopperXpMode.class);
    public static final DataComponentType<XpTransferSpeedMode> XP_TRANSFER_SPEED_MODE = registerEnum("xp_transfer_speed_mode", XpTransferSpeedMode.class);

    public static final DataComponentType<Integer> XP_TARGET_LEVEL = register(
            "xp_target_level", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
    );

    public static final DataComponentType<Boolean> XP_NET_KEEP_MODE = register(
            "xp_net_keep_mode", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
    );

    private static <E extends Enum<E>> DataComponentType<E> registerEnum(String name, Class<E> enumClass)
    {
        return register(name, builder -> builder
                .persistent(Codec.STRING.xmap(s -> Enum.valueOf(enumClass, s), Enum::name))
                .networkSynchronized(ByteBufCodecs.STRING_UTF8.map(s -> Enum.valueOf(enumClass, s), Enum::name)));
    }

    private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> builder)
    {
        return Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, name),
                builder.apply(DataComponentType.builder()).build()
        );
    }

    public static void register()
    {
        // 触发静态初始化完成全部组件注册
    }
}
