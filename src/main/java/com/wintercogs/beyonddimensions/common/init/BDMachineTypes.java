package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.machine.MachineType;
import com.wintercogs.beyonddimensions.api.machine.SettingEditor;
import com.wintercogs.beyonddimensions.api.registry.BDRegistries;
import com.wintercogs.beyonddimensions.common.machine.RelativeSide;
import com.wintercogs.beyonddimensions.common.machine.setting.HopperRangeMode;
import com.wintercogs.beyonddimensions.common.machine.setting.SideMode;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * BD 的机器类型；设置页按这里列出的顺序生成
 */
public final class BDMachineTypes
{
    public static final BDHolder<MachineType> NET_INTERFACE = register("net_interface",
            () -> withSides(MachineType.builder(BDBlocks.NET_INTERFACE), "ui.beyonddimensions.interface.pop.hint")
                    .setting(BDMachineSettings.REDSTONE)
                    .setting(BDMachineSettings.FUZZY)
                    .build());

    public static final BDHolder<MachineType> NET_HOPPER = register("net_hopper",
            () -> MachineType.builder(BDBlocks.NET_HOPPER_BLOCK)
                    .section("ui.beyonddimensions.machine.section.collect")
                    .setting(BDMachineSettings.REDSTONE)
                    .setting(BDMachineSettings.COLLECT_ITEMS)
                    .setting(BDMachineSettings.COLLECT_EXPERIENCE)
                    .setting(BDMachineSettings.COLLECT_FLUIDS)
                    .setting(BDMachineSettings.RANGE, entry -> entry.editor(rangeHints("hopper")))
                    .section("ui.beyonddimensions.machine.section.filter")
                    .setting(BDMachineSettings.FILTER)
                    .setting(BDMachineSettings.FILTER_FUZZY)
                    .setting(BDMachineSettings.COLLECT_COMPONENTS, entry -> entry.label("ui.beyonddimensions.machine.collect.components.short"))
                    .build());

    public static final BDHolder<MachineType> NET_PUMP = register("net_pump",
            () -> withFaces(MachineType.builder(BDBlocks.NET_PUMP_BLOCK), BDMachineTypes::pumpFace)
                    .setting(BDMachineSettings.FILTER)
                    .setting(BDMachineSettings.FILTER_FUZZY)
                    .setting(BDMachineSettings.REDSTONE)
                    .build());

    public static final BDHolder<MachineType> NET_ENERGY_PATHWAY = register("net_energy_pathway",
            () -> withSides(MachineType.builder(BDBlocks.NET_ENERGY_PATHWAY), "ui.beyonddimensions.energy.pop.hint")
                    .setting(BDMachineSettings.REDSTONE)
                    .build());

    public static final BDHolder<MachineType> NET_FURNACE = register("net_furnace",
            () -> furnace(BDBlocks.NET_FURNACE_BLOCK));

    public static final BDHolder<MachineType> NET_BLAST_FURNACE = register("net_blast_furnace",
            () -> furnace(BDBlocks.NET_BLAST_FURNACE_BLOCK));

    public static final BDHolder<MachineType> NET_SMOKER = register("net_smoker",
            () -> furnace(BDBlocks.NET_SMOKER_BLOCK));

    public static final BDHolder<MachineType> NET_STOCK_EMITTER = register("net_stock_emitter",
            () -> MachineType.builder(BDBlocks.NET_STOCK_EMITTER)
                    .setting(BDMachineSettings.EMIT)
                    .setting(BDMachineSettings.FUZZY)
                    .build());

    public static final BDHolder<MachineType> NET_MAGNET = register("net_magnet",
            () -> MachineType.builder(BDItems.NET_MAGNET_ITEM)
                    .section("ui.beyonddimensions.machine.section.collect")
                    .setting(BDMachineSettings.WORKING)
                    .setting(BDMachineSettings.COLLECT_ITEMS)
                    .setting(BDMachineSettings.COLLECT_EXPERIENCE)
                    .setting(BDMachineSettings.COLLECT_FLUIDS)
                    .setting(BDMachineSettings.RANGE, entry -> entry.editor(rangeHints("magnet")))
                    .section("ui.beyonddimensions.machine.section.filter")
                    .setting(BDMachineSettings.FILTER)
                    .setting(BDMachineSettings.FILTER_FUZZY)
                    .setting(BDMachineSettings.COLLECT_COMPONENTS, entry -> entry.label("ui.beyonddimensions.machine.collect.components.short"))
                    .section("ui.beyonddimensions.machine.section.destination")
                    .setting(BDMachineSettings.PICKUP_TARGET)
                    .build());

    public static final BDHolder<MachineType> NET_FEEDER = register("net_feeder",
            () -> MachineType.builder(BDItems.NET_FEEDER_ITEM)
                    .setting(BDMachineSettings.WORKING)
                    .setting(BDMachineSettings.FEEDING)
                    .build());

    public static final BDHolder<MachineType> NET_RESTOCKER = register("net_restocker",
            () -> MachineType.builder(BDItems.NET_RESTOCKER_ITEM)
                    .setting(BDMachineSettings.WORKING)
                    .setting(BDMachineSettings.FUZZY)
                    .setting(BDMachineSettings.RECEIVE, entry -> entry.label("ui.beyonddimensions.restocker.recycle")
                            .hint("ui.beyonddimensions.restocker.recycle.hint"))
                    .build());

    private BDMachineTypes()
    {
    }

    private static BDHolder<MachineType> register(String name, Supplier<MachineType> supplier)
    {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, name);
        MachineType value = supplier.get();
        Registry.register(BDRegistries.MACHINE_TYPES, id, value);
        return new BDHolder<>(id, value);
    }

    private static MachineType furnace(Supplier<? extends ItemLike> block)
    {
        return withSides(MachineType.builder(block), "ui.beyonddimensions.furnace.pop.hint")
                .setting(BDMachineSettings.RECEIVE)
                .setting(BDMachineSettings.SORT)
                .setting(BDMachineSettings.REDSTONE)
                .build();
    }

    private static MachineType.Builder withFaces(MachineType.Builder builder, UnaryOperator<MachineType.EntryBuilder<SideMode>> face)
    {
        for (RelativeSide side : RelativeSide.values())
            builder.setting(BDMachineSettings.side(side), face);
        return builder;
    }

    private static MachineType.Builder withSides(MachineType.Builder builder, String popHint)
    {
        return withFaces(builder, UnaryOperator.identity()).setting(BDMachineSettings.POP, entry -> entry.hint(popHint));
    }

    private static MachineType.EntryBuilder<SideMode> pumpFace(MachineType.EntryBuilder<SideMode> entry)
    {
        return entry.defaultValue(SideMode.INPUT).editor(base -> ((SettingEditor.Choice<SideMode>) base).withOptions(List.of(SideMode.INPUT, SideMode.NONE)));
    }

    private static UnaryOperator<SettingEditor<HopperRangeMode>> rangeHints(String machine)
    {
        return base -> ((SettingEditor.Choice<HopperRangeMode>) base)
                .withHints(mode -> "ui.beyonddimensions.machine.range." + machine + "." + BDMachineSettings.rangeName(mode));
    }

    public static void register()
    {
        // 触发静态初始化
    }
}
