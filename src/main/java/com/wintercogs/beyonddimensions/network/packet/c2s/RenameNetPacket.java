package com.wintercogs.beyonddimensions.network.packet.c2s;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public record RenameNetPacket(int netId, String customName)
{
    public static void handle(RenameNetPacket packet, ServerPlayer player)
    {
        if (packet == null || player == null) return;
        DimensionsNet net = DimensionsNet.getNetFromId(packet.netId);
        if (net == null || !net.isManager(player)) return;
        net.setCustomName(packet.customName);
    }

    public static void encode(RenameNetPacket packet, FriendlyByteBuf buf)
    {
        buf.writeVarInt(packet.netId());
        buf.writeUtf(packet.customName());
    }

    public static RenameNetPacket decode(FriendlyByteBuf buf)
    {
        return new RenameNetPacket(buf.readVarInt(), buf.readUtf());
    }
}
