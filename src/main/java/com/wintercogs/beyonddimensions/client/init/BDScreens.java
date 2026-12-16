package com.wintercogs.beyonddimensions.client.init;

import com.wintercogs.beyonddimensions.client.ui.machine.*;
import com.wintercogs.beyonddimensions.client.ui.network.NetControlScreen;
import com.wintercogs.beyonddimensions.client.ui.network.PrimaryNetScreen;
import com.wintercogs.beyonddimensions.client.ui.storage.InterfaceScreen;
import com.wintercogs.beyonddimensions.client.ui.storage.StorageScreen;
import com.wintercogs.beyonddimensions.common.init.BDMenus;
import net.minecraft.client.gui.screens.MenuScreens;

/**
 * 注册全部 14 组 CompixelUI Compose/Skia 菜单界面。
 */
public class BDScreens
{
    public static void registerScreens()
    {
        MenuScreens.register(BDMenus.Dimensions_Net_Menu.get(), StorageScreen::new);
        MenuScreens.register(BDMenus.Dimensions_Net_Terminal_Menu.get(), StorageScreen::new);
        MenuScreens.register(BDMenus.Net_Interface_Menu.get(), InterfaceScreen::new);
        MenuScreens.register(BDMenus.Net_Energy_Menu.get(), EnergyScreen::new);
        MenuScreens.register(BDMenus.Net_Pump_Menu.get(), PumpScreen::new);
        MenuScreens.register(BDMenus.Net_Hopper_Menu.get(), HopperScreen::new);
        MenuScreens.register(BDMenus.Net_Furnace_Menu.get(), FurnaceScreen::new);
        MenuScreens.register(BDMenus.Net_Magnet_Menu.get(), MagnetScreen::new);
        MenuScreens.register(BDMenus.Net_Feeder_Menu.get(), FeederScreen::new);
        MenuScreens.register(BDMenus.Net_Restocker_Menu.get(), RestockerScreen::new);
        MenuScreens.register(BDMenus.Net_Stock_Emitter_Menu.get(), StockEmitterScreen::new);
        MenuScreens.register(BDMenus.Xp_Exchange_Menu.get(), XpExchangeScreen::new);
        MenuScreens.register(BDMenus.Net_Control_Menu.get(), NetControlScreen::new);
        MenuScreens.register(BDMenus.Primary_Net_Switcher_Menu.get(), PrimaryNetScreen::new);
    }
}
