package com.wintercogs.beyonddimensions;

import com.wintercogs.beyonddimensions.client.command.ClientCommands;
import com.wintercogs.beyonddimensions.client.event.listener.ConfigCardListener;
import com.wintercogs.beyonddimensions.client.event.listener.ShortKeysListener;
import com.wintercogs.beyonddimensions.client.init.*;
import com.wintercogs.beyonddimensions.common.init.BDFluids;
import com.wintercogs.beyonddimensions.integration.IntegrationManager;
import com.wintercogs.beyonddimensions.util.TooltipHelper;
import net.fabricmc.api.ClientModInitializer;

/**
 * Beyond Dimensions Fabric 1.21.1 客户端入口（v0.8.11 CompixelUI 全量对等实现）。
 */
public class BeyondDimensionsClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        // 注册 14 组 CompixelUI Compose 界面、快捷键、世界渲染与客户端命令
        BDScreens.registerScreens();
        BDShortKeys.registerKeys();
        BDBlockRenders.registerRenderers();
        BDFluids.registerClient();
        ShortKeysListener.register();
        ConfigCardListener.register();
        ClientCommands.register();
        TooltipHelper.registerClientReloadListener();

        // 注册存储界面的内置工作台与侧边面板
        BDWorkbenches.register();
        BDSidePanels.register();

        // 启动客户端可选模组联动
        IntegrationManager.bootstrapClient();

        BeyondDimensions.LOGGER.info("Beyond Dimensions initialized (client)");
    }
}
