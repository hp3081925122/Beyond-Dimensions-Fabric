package com.wintercogs.beyonddimensions.integration;

/**
 * 可选联动客户端模块接口（仅在客户端且对应模组已加载时实例化）。
 */
public interface IIntegrationClientModule
{
    String modId();

    void onBootstrapClient();

    default void onClientSetup()
    {
    }
}
