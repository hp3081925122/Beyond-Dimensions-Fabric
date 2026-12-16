package com.wintercogs.beyonddimensions.client.command;

import com.mojang.brigadier.Command;
import com.wintercogs.beyonddimensions.util.TooltipHelper;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

/**
 * 客户端指令：/bdtools searchCache clear（清空 Tooltip 搜索缓存）。
 */
public final class ClientCommands
{
    private ClientCommands()
    {
    }

    public static void register()
    {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("bdtools")
                        .then(ClientCommandManager.literal("searchCache")
                                .then(ClientCommandManager.literal("clear").executes(context -> {
                                    TooltipHelper.clearCache();
                                    context.getSource().sendFeedback(Component.literal("Tooltip cache cleared."));
                                    return Command.SINGLE_SUCCESS;
                                })))
        ));
    }
}
