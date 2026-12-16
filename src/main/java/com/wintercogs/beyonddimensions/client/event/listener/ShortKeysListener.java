package com.wintercogs.beyonddimensions.client.event.listener;

import com.wintercogs.beyonddimensions.client.init.BDShortKeys;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * 客户端快捷键 Tick 监听器。
 */
public final class ShortKeysListener
{
    private ShortKeysListener()
    {
    }

    public static void register()
    {
        ClientTickEvents.END_CLIENT_TICK.register(client -> BDShortKeys.processKeyInput());
    }
}
