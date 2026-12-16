package com.wintercogs.beyonddimensions.integration;

import net.minecraft.world.item.CreativeModeTab;

/**
 * 可选联动公共模块接口（在对应模组已加载时实例化并执行）。
 */
public interface IIntegrationModule
{
    String modId();

    void onBootstrap();

    default void onCommonSetup()
    {
    }

    default void onBlockCreativeTabCollect(CreativeModeTab.ItemDisplayParameters displayParameters, CreativeModeTab.Output output)
    {
    }

    default void onItemCreativeTabCollect(CreativeModeTab.ItemDisplayParameters displayParameters, CreativeModeTab.Output output)
    {
    }
}
