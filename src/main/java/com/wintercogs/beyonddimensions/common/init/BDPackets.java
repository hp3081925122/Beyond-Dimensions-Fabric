package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.network.PacketDistributor;
import com.wintercogs.beyonddimensions.network.packet.c2s.*;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.function.BiConsumer;

/**
 * 模组自定义数据包注册（Fabric Networking API，v0.8.11 仅保留 9 个 C2S 载荷，菜单同步全部由 CompixelUI MenuSync 接管）。
 */
public final class BDPackets
{
    private BDPackets()
    {
    }

    public static void registerCommon()
    {
        registerC2S(OpenNetGuiPacket.TYPE, OpenNetGuiPacket.STREAM_CODEC, OpenNetGuiPacket::handle);
        registerC2S(PickBlockFromNetPacket.TYPE, PickBlockFromNetPacket.STREAM_CODEC, PickBlockFromNetPacket::handle);
        registerC2S(PutHandItemToNetPacket.TYPE, PutHandItemToNetPacket.STREAM_CODEC, PutHandItemToNetPacket::handle);
        registerC2S(ToggleMagnetPacket.TYPE, ToggleMagnetPacket.STREAM_CODEC, ToggleMagnetPacket::handle);
        registerC2S(OpenMagnetGuiPacket.TYPE, OpenMagnetGuiPacket.STREAM_CODEC, OpenMagnetGuiPacket::handle);
        registerC2S(OpenPrimaryNetSwitcherPacket.TYPE, OpenPrimaryNetSwitcherPacket.STREAM_CODEC, OpenPrimaryNetSwitcherPacket::handle);
        registerC2S(PrimaryNetSwitchActionPacket.TYPE, PrimaryNetSwitchActionPacket.STREAM_CODEC, PrimaryNetSwitchActionPacket::handle);
        registerC2S(RenameNetPacket.TYPE, RenameNetPacket.STREAM_CODEC, RenameNetPacket::handle);
        registerC2S(ConfigCardPacket.TYPE, ConfigCardPacket.STREAM_CODEC, ConfigCardPacket::handle);
    }

    private static <T extends CustomPacketPayload> void registerC2S(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, PacketDistributor.IPayloadContext> handler)
    {
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                handler.accept(payload, PacketDistributor.IPayloadContext.ofServer(context)));
    }
}
