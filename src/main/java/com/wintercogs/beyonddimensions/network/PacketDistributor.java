package com.wintercogs.beyonddimensions.network;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * 统一的网络发包与上下文适配工具，封装 Fabric Networking API。
 */
public final class PacketDistributor
{
    private PacketDistributor()
    {
    }

    public static void sendToServer(CustomPacketPayload payload)
    {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
        {
            ClientSender.send(payload);
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload)
    {
        if (player != null)
        {
            ServerPlayNetworking.send(player, payload);
        }
    }

    private static final class ClientSender
    {
        private static void send(CustomPacketPayload payload)
        {
            if (net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.canSend(payload.type()))
            {
                net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(payload);
            }
        }
    }

    /**
     * 与原版 IPayloadContext 接口等价的轻量上下文抽象，避免 18 个数据包处理逻辑被重写失真。
     */
    public interface IPayloadContext
    {
        Player player();

        PacketFlow flow();

        void enqueueWork(Runnable task);

        static IPayloadContext ofServer(ServerPlayNetworking.Context ctx)
        {
            return new IPayloadContext()
            {
                @Override
                public Player player()
                {
                    return ctx.player();
                }

                @Override
                public PacketFlow flow()
                {
                    return PacketFlow.SERVERBOUND;
                }

                @Override
                public void enqueueWork(Runnable task)
                {
                    ctx.server().execute(task);
                }
            };
        }
    }
}
