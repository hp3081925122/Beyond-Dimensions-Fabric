package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import com.wintercogs.beyonddimensions.integration.IntegrationManager;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class BDCreativeModeTabs
{
    public static final BDHolder<CreativeModeTab> BEYOND_DIMENSIONS_ITEMS_TAB = register(
            "beyond_dimensions_items_tab",
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(BDItems.NET_CREATER.get()))
                    .title(Component.translatable("creativetab.beyonddimensions.items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(BDItems.NET_CREATER);
                        output.accept(BDItems.NET_MEMBER_INVITER);
                        output.accept(BDItems.NET_MANAGER_INVITER);
                        output.accept(BDItems.UNSTABLE_SPACE_TIME_FRAGMENT);
                        output.accept(BDItems.STABLE_SPACE_TIME_FRAGMENT);
                        output.accept(BDItems.SPACE_TIME_STABLE_FRAME);
                        output.accept(BDItems.SHATTERED_SPACE_TIME_CRYSTALLIZATION);
                        output.accept(BDItems.SPACE_TIME_BAR);
                        output.accept(BDItems.TEST_ITEM_GENERATE);
                        output.accept(BDItems.NET_TERMINAL_ITEM);
                        output.accept(BDItems.NET_GIFTER);
                        output.accept(BDItems.NET_DESTROYER);
                        output.accept(BDItems.MATTER_COMPRESS_BALL);
                        output.accept(BDItems.NET_MAGNET_ITEM);
                        output.accept(BDItems.NET_FEEDER_ITEM);
                        output.accept(BDItems.NET_RESTOCKER_ITEM);
                        output.accept(BDItems.XP_EXCHANGE_ITEM);
                        output.accept(BDItems.MACHINE_CONFIG_CARD);

                        for (BDFluids.FluidEntry e : BDFluids.ALL)
                        {
                            output.accept(e.bucket().get());
                        }

                        IntegrationManager.onItemCreativeTabCollect(itemDisplayParameters, output);
                    })
                    .build());

    public static final BDHolder<CreativeModeTab> BEYOND_DIMENSIONS_BLOCKS_TAB = register(
            "beyond_dimensions_blocks_tab",
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(BDBlocks.NET_CONTROL))
                    .title(Component.translatable("creativetab.beyonddimensions.blocks"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(BDBlocks.NET_CONTROL);
                        output.accept(BDBlocks.NET_INTERFACE);
                        output.accept(BDBlocks.NET_PATHWAY);
                        output.accept(BDBlocks.NET_ENERGY_PATHWAY);
                        output.accept(BDBlocks.NET_TERMINAL_BLOCK);
                        output.accept(BDBlocks.NET_PUMP_BLOCK);
                        output.accept(BDBlocks.NET_HOPPER_BLOCK);
                        output.accept(BDBlocks.NET_FURNACE_BLOCK);
                        output.accept(BDBlocks.NET_BLAST_FURNACE_BLOCK);
                        output.accept(BDBlocks.NET_SMOKER_BLOCK);
                        output.accept(BDBlocks.NET_STOCK_EMITTER);
                        output.accept(BDBlocks.DIMENSIONAL_CONNECT_BLOCK);

                        IntegrationManager.onBlockCreativeTabCollect(itemDisplayParameters, output);
                    })
                    .build());

    private static BDHolder<CreativeModeTab> register(String name, CreativeModeTab tab)
    {
        Identifier id = Identifier.fromNamespaceAndPath(BDConstants.MODID, name);
        CreativeModeTab registered = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab);
        return new BDHolder<>(id, registered);
    }

    public static void register()
    {
        // 触发静态初始化完成全部创造模式物品栏注册
    }
}
