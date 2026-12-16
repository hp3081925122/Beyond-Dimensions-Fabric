package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.machine.MachineSetting;
import com.wintercogs.beyonddimensions.api.machine.SettingEditor;
import com.wintercogs.beyonddimensions.api.registry.BDRegistries;
import com.wintercogs.beyonddimensions.common.machine.MachineSides;
import com.wintercogs.beyonddimensions.common.machine.RelativeSide;
import com.wintercogs.beyonddimensions.common.machine.setting.*;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.wintercogs.beyonddimensions.api.machine.MachineSetting.lowercase;

/** BD 机器的全部配置项注册（Fabric 1.20.1，保留全部旧版 NBT 键兼容）。 */
public final class BDMachineSettings
{
    private static final String MACHINE = "ui.beyonddimensions.machine.";
    private static final String SIDE = "ui.beyonddimensions.side.";
    private static final List<String> RANGE_NAMES = List.of("lowest", "low", "mid", "high", "highest", "chunk");

    private static <V> BDHolder<MachineSetting<V>> register(String name, MachineSetting<V> setting)
    {
        ResourceLocation id = new ResourceLocation(BDConstants.MODID, name);
        Registry.register(BDRegistries.MACHINE_SETTING_REGISTRY, id, setting);
        return new BDHolder<>(id, setting);
    }

    public static final BDHolder<MachineSetting<RedStoneControlMode>> REDSTONE = register("redstone",
            MachineSetting.enumeration(RedStoneControlMode.class, RedStoneControlMode.IGNORE)
                    .label(MACHINE + "redstone")
                    .editor(SettingEditor.buttons(List.of(RedStoneControlMode.values()), mode -> MACHINE + "redstone." + lowercase(mode)))
                    .legacyKey("control_mode")
                    .build());

    public static final BDHolder<MachineSetting<RedStoneControlMode>> WORKING = register("working",
            MachineSetting.enumeration(RedStoneControlMode.class, RedStoneControlMode.IGNORE)
                    .label(MACHINE + "working")
                    .editor(SettingEditor.toggle(RedStoneControlMode.IGNORE, RedStoneControlMode.NOT_WORKING))
                    .legacyItemKey("control_mode")
                    .build());

    public static final BDHolder<MachineSetting<PopMode>> POP = register("pop",
            MachineSetting.enumeration(PopMode.class, PopMode.STOP)
                    .label(MACHINE + "pop")
                    .editor(SettingEditor.toggle(PopMode.OPEN, PopMode.STOP))
                    .legacyKey("pop_mode")
                    .legacyKey("popMode")
                    .legacy(tag -> tag.contains("popMode", Tag.TAG_BYTE)
                            ? Optional.of(tag.getBoolean("popMode") ? PopMode.OPEN : PopMode.STOP)
                            : Optional.empty())
                    .build());

    public static final BDHolder<MachineSetting<FuzzyMode>> FUZZY = register("fuzzy",
            MachineSetting.enumeration(FuzzyMode.class, FuzzyMode.DISABLE)
                    .label(MACHINE + "fuzzy")
                    .hint(MACHINE + "fuzzy.hint")
                    .editor(SettingEditor.toggle(FuzzyMode.ENABLE, FuzzyMode.DISABLE))
                    .legacyKey("fuzzy_mode")
                    .legacyItemKey("fuzzy_mode")
                    .build());

    public static final BDHolder<MachineSetting<FuzzyMode>> FILTER_FUZZY = register("filter_fuzzy",
            MachineSetting.enumeration(FuzzyMode.class, FuzzyMode.ENABLE)
                    .label(MACHINE + "fuzzy")
                    .hint(MACHINE + "fuzzy.hint")
                    .editor(SettingEditor.toggle(FuzzyMode.ENABLE, FuzzyMode.DISABLE))
                    .build());

    public static final BDHolder<MachineSetting<FilterMode>> FILTER = register("filter",
            MachineSetting.enumeration(FilterMode.class, FilterMode.BLACK)
                    .label(MACHINE + "filter")
                    .editor(SettingEditor.buttons(List.of(FilterMode.values()), mode -> MACHINE + "filter." + lowercase(mode)))
                    .legacyKey("filter_type")
                    .legacyItemKey("filter_mode")
                    .build());

    public static final BDHolder<MachineSetting<ReceiveMode>> RECEIVE = register("receive",
            MachineSetting.enumeration(ReceiveMode.class, ReceiveMode.STOP)
                    .label("ui.beyonddimensions.furnace.receive")
                    .hint("ui.beyonddimensions.furnace.receive.hint")
                    .editor(SettingEditor.toggle(ReceiveMode.OPEN, ReceiveMode.STOP))
                    .legacyKey("receive_mode")
                    .legacyItemKey("receive_mode")
                    .build());

    public static final BDHolder<MachineSetting<AutoSortMode>> SORT = register("sort",
            MachineSetting.enumeration(AutoSortMode.class, AutoSortMode.STOP)
                    .label("ui.beyonddimensions.furnace.sorting")
                    .hint("ui.beyonddimensions.furnace.sorting.hint")
                    .editor(SettingEditor.toggle(AutoSortMode.OPEN, AutoSortMode.STOP))
                    .legacyKey("sort_mode")
                    .build());

    public static final BDHolder<MachineSetting<HopperItemMode>> COLLECT_ITEMS = register("collect_items",
            MachineSetting.enumeration(HopperItemMode.class, HopperItemMode.ALLOW)
                    .label(MACHINE + "collect.items")
                    .editor(SettingEditor.chip(HopperItemMode.ALLOW, HopperItemMode.DENY, MACHINE + "collect.items.short"))
                    .legacyKey("hopper_item_model")
                    .legacyItemKey("hopper_item_mode")
                    .build());

    public static final BDHolder<MachineSetting<HopperXpMode>> COLLECT_EXPERIENCE = register("collect_experience",
            MachineSetting.enumeration(HopperXpMode.class, HopperXpMode.DENY)
                    .label(MACHINE + "collect.experience")
                    .editor(SettingEditor.chip(HopperXpMode.ALLOW, HopperXpMode.DENY, MACHINE + "collect.experience.short"))
                    .legacyKey("hopper_xp_mode")
                    .legacyItemKey("hopper_xp_mode")
                    .build());

    public static final BDHolder<MachineSetting<HopperFluidMode>> COLLECT_FLUIDS = register("collect_fluids",
            MachineSetting.enumeration(HopperFluidMode.class, HopperFluidMode.DENY)
                    .label(MACHINE + "collect.fluids")
                    .editor(SettingEditor.chip(HopperFluidMode.ALLOW, HopperFluidMode.DENY, MACHINE + "collect.fluids.short"))
                    .legacyKey("hopper_fluid_mode")
                    .legacyItemKey("hopper_fluid_mode")
                    .build());

    public static final BDHolder<MachineSetting<HopperNBTMode>> COLLECT_COMPONENTS = register("collect_components",
            MachineSetting.enumeration(HopperNBTMode.class, HopperNBTMode.DENY)
                    .label(MACHINE + "collect.components")
                    .hint(MACHINE + "collect.components.hint")
                    .editor(SettingEditor.toggle(HopperNBTMode.ALLOW, HopperNBTMode.DENY))
                    .legacyKey("hopper_nbt_mode")
                    .legacyItemKey("hopper_nbt_mode")
                    .build());

    public static final BDHolder<MachineSetting<HopperRangeMode>> RANGE = register("range",
            MachineSetting.enumeration(HopperRangeMode.class, HopperRangeMode.RADIUS_MID)
                    .label(MACHINE + "range")
                    .editor(SettingEditor.cycle(List.of(HopperRangeMode.values()), mode -> MACHINE + "range." + rangeName(mode)))
                    .legacyKey("hopper_range_mode")
                    .legacyItemKey("hopper_range_mode")
                    .build());

    public static final BDHolder<MachineSetting<FeederMode>> FEEDING = register("feeding",
            MachineSetting.enumeration(FeederMode.class, FeederMode.NORMAL)
                    .label("ui.beyonddimensions.feeder.mode")
                    .editor(SettingEditor.cycle(List.of(FeederMode.values()), mode -> "ui.beyonddimensions.feeder.mode." + lowercase(mode))
                            .withHints(mode -> "ui.beyonddimensions.feeder.mode." + lowercase(mode) + ".hint"))
                    .legacyItemKey("feeder_mode")
                    .build());

    public static final BDHolder<MachineSetting<PickupTarget>> PICKUP_TARGET = register("pickup_target",
            MachineSetting.enumeration(PickupTarget.class, PickupTarget.NETWORK_ONLY)
                    .label(MACHINE + "pickup_target")
                    .editor(SettingEditor.cycle(List.of(PickupTarget.values()), target -> MACHINE + "pickup_target." + lowercase(target))
                            .withHints(target -> MACHINE + "pickup_target." + lowercase(target) + ".hint"))
                    .build());

    public static final BDHolder<MachineSetting<EmitMode>> EMIT = register("emit",
            MachineSetting.enumeration(EmitMode.class, EmitMode.AT_LEAST)
                    .label("ui.beyonddimensions.emitter.mode")
                    .editor(SettingEditor.buttons(List.of(EmitMode.values()), mode -> "ui.beyonddimensions.emitter.mode." + lowercase(mode)))
                    .build());

    private static final Map<RelativeSide, BDHolder<MachineSetting<SideMode>>> SIDES = new EnumMap<>(RelativeSide.class);

    static
    {
        for (RelativeSide side : RelativeSide.values())
            SIDES.put(side, register("side_" + lowercase(side), sideSetting(side)));
    }

    private BDMachineSettings() {}

    public static BDHolder<MachineSetting<SideMode>> side(RelativeSide side)
    {
        return SIDES.get(side);
    }

    private static MachineSetting<SideMode> sideSetting(RelativeSide side)
    {
        return MachineSetting.enumeration(SideMode.class, SideMode.BOTH)
                .label(SIDE + lowercase(side))
                .editor(SettingEditor.cycle(List.of(SideMode.values()), mode -> SIDE + "mode." + lowercase(mode)))
                .build();
    }

    public static String rangeName(HopperRangeMode mode)
    {
        return RANGE_NAMES.get(mode.ordinal());
    }

    public static void register()
    {
        // 触发静态初始化完成注册
    }
}
