package com.wintercogs.beyonddimensions;

import com.mojang.logging.LogUtils;
import com.wintercogs.beyonddimensions.api.capability.helper.CapabilityHelper;
import com.wintercogs.beyonddimensions.api.capability.helper.ordered.EnergyStackTypedHandler;
import com.wintercogs.beyonddimensions.api.capability.helper.ordered.FluidStackTypedHandler;
import com.wintercogs.beyonddimensions.api.capability.helper.ordered.ItemStackTypedHandler;
import com.wintercogs.beyonddimensions.api.capability.helper.unordered.EnergyUnifiedStorageHandler;
import com.wintercogs.beyonddimensions.api.capability.helper.unordered.FluidUnifiedStorageHandler;
import com.wintercogs.beyonddimensions.api.capability.helper.unordered.ItemUnifiedStorageHandler;
import com.wintercogs.beyonddimensions.api.capability.helper.wrapper.EnergyHandlerWrapper;
import com.wintercogs.beyonddimensions.api.capability.helper.wrapper.FluidHandlerWrapper;
import com.wintercogs.beyonddimensions.api.capability.helper.wrapper.ItemHandlerWrapper;
import com.wintercogs.beyonddimensions.api.capability.helper.wrapper.StackHandlerWrapperHelper;
import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.registry.BDRegistries;
import com.wintercogs.beyonddimensions.api.storage.handler.impl.AbstractUnorderedStackHandler;
import com.wintercogs.beyonddimensions.api.storage.key.StackKeyRegistry;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EmptyStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EnergyStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.beyonddimensions.common.block.entity.NetedBlockEntity;
import com.wintercogs.beyonddimensions.common.command.ServerCommands;
import com.wintercogs.beyonddimensions.common.init.*;
import com.wintercogs.beyonddimensions.common.menu.NetControlMenu;
import com.wintercogs.beyonddimensions.fabric.BDServerHolder;
import com.wintercogs.beyonddimensions.integration.IntegrationManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * Beyond Dimensions Fabric 1.21.1 主入口（v0.8.12 独立前置版）。
 */
public class BeyondDimensions implements ModInitializer
{
    public static final Logger LOGGER = LogUtils.getLogger();
    // 标记当前构建采用外部 CompixelUI Fabric 独立前置
    private static final String EXTERNAL_UI_DEPENDENCY = "compixel";

    @Override
    public void onInitialize()
    {
        Config.init();

        // 1. 先注册自定义注册表与数据组件，再按依赖顺序初始化核心内容
        BDRegistries.init();
        BDDataComponents.register();
        BDBlocks.register();
        BDItems.register();
        BDFluids.register();
        BDBlockEntities.register();
        BDMenus.register();
        BDAttachments.register();
        BDMachineSettings.register();
        BDMachineTypes.register();
        BDNetDataTypes.register();
        BDNetTasks.register();
        BDStorageRules.register();
        BDWorkbenchTypes.register();
        BDCreativeModeTabs.register();
        BDPackets.registerCommon();
        // 2. 先注册堆叠类型、能力映射与包装器，再注册方块实体能力（依赖 BlockCapabilityMap / CommonHandlerMap）
        registerCoreStorageSystems();
        BDCapabilities.register();

        // 3. 启动通用可选模组联动
        IntegrationManager.bootstrapCommon();

        // 4. 注册服务端生命周期、刻循环、标签重载、命令与菜单事件
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            BDServerHolder.setServer(server);
            Config.loadServerConfig(server);
            LOGGER.info("Beyond Dimensions Fabric initialized (server, ui={})", EXTERNAL_UI_DEPENDENCY);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            DimensionsNet.forgetLoaded(server);
            BDServerHolder.clear();
        });
        ServerTickEvents.END_SERVER_TICK.register(DimensionsNet::tickLoaded);
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) ->
                AbstractUnorderedStackHandler.invalidateTagIndexes());

        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, world) -> {
            if (be instanceof NetedBlockEntity neted)
            {
                neted.onFabricLoad();
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                NetControlMenu.onPlayerLoggedIn(handler.getPlayer()));

        ServerCommands.register();
        NetControlMenu.registerEvents();
    }

    private static void registerCoreStorageSystems()
    {
        // 注册堆叠类型
        StackKeyRegistry.registerType(EmptyStackKey.INSTANCE);
        StackKeyRegistry.registerType(ItemStackKey.EMPTY);
        StackKeyRegistry.registerType(FluidStackKey.EMPTY);
        StackKeyRegistry.registerType(EnergyStackKey.INSTANCE);

        // 注册 Fabric 方块与物品存储能力适配器
        CapabilityHelper.registerDefaultFabricCapabilities();

        // 注册网络统一存储暴露包装
        CapabilityHelper.registerUSHandler(ItemStackKey.EMPTY, ItemUnifiedStorageHandler::new);
        CapabilityHelper.registerUSHandler(FluidStackKey.EMPTY, FluidUnifiedStorageHandler::new);
        CapabilityHelper.registerUSHandler(EnergyStackKey.INSTANCE, EnergyUnifiedStorageHandler::new);

        // 注册有序存储包装
        CapabilityHelper.registerStackTypedHandler(ItemStackKey.EMPTY, ItemStackTypedHandler::new);
        CapabilityHelper.registerStackTypedHandler(FluidStackKey.EMPTY, FluidStackTypedHandler::new);
        CapabilityHelper.registerStackTypedHandler(EnergyStackKey.INSTANCE, EnergyStackTypedHandler::new);

        // 注册外部模组容器读写包装
        StackHandlerWrapperHelper.stackWrappers.put(ItemStackKey.ID, ItemHandlerWrapper::new);
        StackHandlerWrapperHelper.stackWrappers.put(FluidStackKey.ID, FluidHandlerWrapper::new);
        StackHandlerWrapperHelper.stackWrappers.put(EnergyStackKey.ID, EnergyHandlerWrapper::new);
    }

    public static ResourceLocation makeId(String path)
    {
        return ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, path);
    }
}
