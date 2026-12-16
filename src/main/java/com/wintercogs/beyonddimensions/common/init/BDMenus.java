package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.common.menu.*;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import com.wintercogs.beyonddimensions.fabric.BDMenuHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class BDMenus
{
    public static final BDHolder<MenuType<DimensionsNetMenu>> Dimensions_Net_Menu = register("dimensions_net_menu", DimensionsNetMenu::new);
    public static final BDHolder<MenuType<NetControlMenu>> Net_Control_Menu = register("net_control_menu", NetControlMenu::new);
    public static final BDHolder<MenuType<NetEnergyMenu>> Net_Energy_Menu = register("net_energy_menu", NetEnergyMenu::new);
    public static final BDHolder<MenuType<NetInterfaceBaseMenu>> Net_Interface_Menu = register("net_interface_menu", NetInterfaceBaseMenu::fromNetwork);
    public static final BDHolder<MenuType<DimensionsNetTerminalMenu>> Dimensions_Net_Terminal_Menu = register("dimensions_net_terminal_menu", DimensionsNetTerminalMenu::new);
    public static final BDHolder<MenuType<NetPumpMenu>> Net_Pump_Menu = register("net_pump_menu", NetPumpMenu::new);
    public static final BDHolder<MenuType<NetHopperMenu>> Net_Hopper_Menu = register("net_hopper_menu", NetHopperMenu::new);
    public static final BDHolder<MenuType<NetFurnaceMenu>> Net_Furnace_Menu = register("net_furnace_menu", NetFurnaceMenu::new);
    public static final BDHolder<MenuType<NetMagnetMenu>> Net_Magnet_Menu = register("net_magnet_menu", NetMagnetMenu::new);
    public static final BDHolder<MenuType<NetFeederMenu>> Net_Feeder_Menu = register("net_feeder_menu", NetFeederMenu::new);
    public static final BDHolder<MenuType<NetRestockerMenu>> Net_Restocker_Menu = register("net_restocker_menu", NetRestockerMenu::new);
    public static final BDHolder<MenuType<NetStockEmitterMenu>> Net_Stock_Emitter_Menu = register("net_stock_emitter_menu", NetStockEmitterMenu::new);
    public static final BDHolder<MenuType<XpExchangeMenu>> Xp_Exchange_Menu = register("xp_exchange_menu", XpExchangeMenu::new);
    public static final BDHolder<MenuType<PrimaryNetSwitcherMenu>> Primary_Net_Switcher_Menu = register("primary_net_switcher_menu", PrimaryNetSwitcherMenu::new);

    private static <T extends AbstractContainerMenu> BDHolder<MenuType<T>> register(String name, BDMenuHelper.MenuFactory<T> factory)
    {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, name);
        MenuType<T> type = Registry.register(BuiltInRegistries.MENU, id, BDMenuHelper.create(factory));
        return new BDHolder<>(id, type);
    }

    public static void register()
    {
        // 触发静态初始化完成全部菜单类型注册
    }
}
