package com.wintercogs.beyonddimensions.integration;

import com.wintercogs.beyonddimensions.BeyondDimensions;
import net.minecraft.world.item.CreativeModeTab;

import java.util.ArrayList;
import java.util.List;

/**
 * 可选模组集成生命周期管理器（Fabric 版）。
 */
public final class IntegrationManager
{
    private static final List<IIntegrationModule> ACTIVE_COMMON = new ArrayList<>();
    private static final List<IIntegrationClientModule> ACTIVE_CLIENT = new ArrayList<>();

    private IntegrationManager()
    {
    }

    public static void bootstrapCommon()
    {
        ACTIVE_COMMON.clear();
        for (ModuleRegistry.ModuleEntry entry : ModuleRegistry.COMMON_MODULES)
        {
            if (!ModPresence.isLoaded(entry.modId()))
            {
                continue;
            }
            try
            {
                Class<?> clazz = Class.forName(entry.className());
                if (IIntegrationModule.class.isAssignableFrom(clazz))
                {
                    IIntegrationModule module = (IIntegrationModule) clazz.getDeclaredConstructor().newInstance();
                    module.onBootstrap();
                    module.onCommonSetup();
                    ACTIVE_COMMON.add(module);
                    BeyondDimensions.LOGGER.info("Loaded Beyond Dimensions integration module: {}", entry.modId());
                }
            }
            catch (Throwable t)
            {
                BeyondDimensions.LOGGER.error("Failed to load integration module {} ({})", entry.modId(), entry.className(), t);
            }
        }
    }

    public static void bootstrapClient()
    {
        ACTIVE_CLIENT.clear();
        for (ModuleRegistry.ModuleEntry entry : ModuleRegistry.CLIENT_MODULES)
        {
            if (!ModPresence.isLoaded(entry.modId()))
            {
                continue;
            }
            try
            {
                Class<?> clazz = Class.forName(entry.className());
                if (IIntegrationClientModule.class.isAssignableFrom(clazz))
                {
                    IIntegrationClientModule module = (IIntegrationClientModule) clazz.getDeclaredConstructor().newInstance();
                    module.onBootstrapClient();
                    module.onClientSetup();
                    ACTIVE_CLIENT.add(module);
                    BeyondDimensions.LOGGER.info("Loaded Beyond Dimensions client integration module: {}", entry.modId());
                }
            }
            catch (Throwable t)
            {
                BeyondDimensions.LOGGER.error("Failed to load client integration module {} ({})", entry.modId(), entry.className(), t);
            }
        }
    }

    public static void onBlockCreativeTabCollect(CreativeModeTab.ItemDisplayParameters displayParameters, CreativeModeTab.Output output)
    {
        for (IIntegrationModule module : ACTIVE_COMMON)
        {
            module.onBlockCreativeTabCollect(displayParameters, output);
        }
    }

    public static void onItemCreativeTabCollect(CreativeModeTab.ItemDisplayParameters displayParameters, CreativeModeTab.Output output)
    {
        for (IIntegrationModule module : ACTIVE_COMMON)
        {
            module.onItemCreativeTabCollect(displayParameters, output);
        }
    }
}
