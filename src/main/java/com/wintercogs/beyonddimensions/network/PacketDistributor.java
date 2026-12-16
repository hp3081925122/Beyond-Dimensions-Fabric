package com.wintercogs.beyonddimensions.network;

import com.wintercogs.beyonddimensions.common.init.BDPackets;
import net.minecraft.server.level.ServerPlayer;

/** 统一发包门面，屏蔽底层 Fabric 1.20.1 网络 API 差异。 */
public final class PacketDistributor
{
    private PacketDistributor() {}

    public static void sendToServer(Object packet)
    {
        BDPackets.sendToServer(packet);
    }

    public static void sendToPlayer(ServerPlayer player, Object packet)
    {
        BDPackets.sendToPlayer(player, packet);
    }
}
