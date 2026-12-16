package com.wintercogs.beyonddimensions.network.packet.c2s;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.beyonddimensions.util.BDMath;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

public record PutHandItemToNetPacket(InteractionHand hand)
{
    public static void handle(PutHandItemToNetPacket packet, ServerPlayer player)
    {
        if (packet == null || player == null) return;
        if (player.getMainHandItem().isEmpty()) return;
        DimensionsNet net = DimensionsNet.getPrimaryNetFromPlayer(player);
        if (net == null) return;
        UnifiedStorage storage = net.getUnifiedStorage();
        KeyAmount remaining = storage.insert(new ItemStackKey(player.getMainHandItem()), player.getMainHandItem().getCount(), false);
        player.getMainHandItem().setCount(BDMath.clampLongToInt(remaining.amount()));
    }

    public static void encode(PutHandItemToNetPacket packet, FriendlyByteBuf buf)
    {
        buf.writeEnum(packet.hand);
    }

    public static PutHandItemToNetPacket decode(FriendlyByteBuf buf)
    {
        return new PutHandItemToNetPacket(buf.readEnum(InteractionHand.class));
    }
}
