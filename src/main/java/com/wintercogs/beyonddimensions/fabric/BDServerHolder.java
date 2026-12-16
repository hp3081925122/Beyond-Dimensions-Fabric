package com.wintercogs.beyonddimensions.fabric;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/**
 * 维护当前活跃的服务端实例，替代 NeoForge 的 ServerLifecycleHooks。
 */
public final class BDServerHolder
{
    private static volatile @Nullable MinecraftServer currentServer;

    private BDServerHolder()
    {
    }

    public static void register()
    {
        ServerLifecycleEvents.SERVER_STARTING.register(BDServerHolder::setServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (currentServer == server)
            {
                currentServer = null;
            }
        });
    }

    public static void setServer(@Nullable MinecraftServer server)
    {
        currentServer = server;
    }

    public static void clear()
    {
        currentServer = null;
    }

    public static @Nullable MinecraftServer getCurrentServer()
    {
        return currentServer;
    }

    public static @Nullable MinecraftServer getServer()
    {
        return currentServer;
    }
}
