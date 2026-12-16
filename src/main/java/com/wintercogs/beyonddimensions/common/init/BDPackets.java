package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.network.packet.c2s.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** Fabric 1.20.1 C2S 网络包注册与分发（共 9 个 C2S 通道）。 */
public class BDPackets
{
    private record C2SEntry<T>(ResourceLocation id, BiConsumer<T, FriendlyByteBuf> encoder) {}

    private static final Map<Class<?>, C2SEntry<?>> C2S_BY_CLASS = new HashMap<>();

    private static <MSG> void registerC2S(
            String path,
            Class<MSG> type,
            BiConsumer<MSG, FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf, MSG> decoder,
            BiConsumer<MSG, ServerPlayer> handler)
    {
        ResourceLocation id = new ResourceLocation(BDConstants.MODID, path);
        C2S_BY_CLASS.put(type, new C2SEntry<>(id, encoder));
        ServerPlayNetworking.registerGlobalReceiver(id, (server, player, netHandler, buf, sender) -> {
            MSG msg = decoder.apply(buf);
            server.execute(() -> handler.accept(msg, player));
        });
    }

    public static void register()
    {
        registerC2S("open_net_gui", OpenNetGuiPacket.class, OpenNetGuiPacket::encode, OpenNetGuiPacket::decode, OpenNetGuiPacket::handle);
        registerC2S("pick_block_from_net", PickBlockFromNetPacket.class, PickBlockFromNetPacket::encode, PickBlockFromNetPacket::decode, PickBlockFromNetPacket::handle);
        registerC2S("put_hand_item_to_net", PutHandItemToNetPacket.class, PutHandItemToNetPacket::encode, PutHandItemToNetPacket::decode, PutHandItemToNetPacket::handle);
        registerC2S("toggle_magnet", ToggleMagnetPacket.class, ToggleMagnetPacket::encode, ToggleMagnetPacket::decode, ToggleMagnetPacket::handle);
        registerC2S("open_magnet_gui", OpenMagnetGuiPacket.class, OpenMagnetGuiPacket::encode, OpenMagnetGuiPacket::decode, OpenMagnetGuiPacket::handle);
        registerC2S("open_primary_net_switcher", OpenPrimaryNetSwitcherPacket.class, OpenPrimaryNetSwitcherPacket::encode, OpenPrimaryNetSwitcherPacket::decode, OpenPrimaryNetSwitcherPacket::handle);
        registerC2S("primary_net_switch_action", PrimaryNetSwitchActionPacket.class, PrimaryNetSwitchActionPacket::encode, PrimaryNetSwitchActionPacket::decode, PrimaryNetSwitchActionPacket::handle);
        registerC2S("rename_net", RenameNetPacket.class, RenameNetPacket::encode, RenameNetPacket::decode, RenameNetPacket::handle);
        registerC2S("config_card", ConfigCardPacket.class, ConfigCardPacket::encode, ConfigCardPacket::decode, ConfigCardPacket::handle);
    }

    @SuppressWarnings("unchecked")
    public static <MSG> void sendToServer(MSG packet)
    {
        C2SEntry<MSG> entry = (C2SEntry<MSG>) C2S_BY_CLASS.get(packet.getClass());
        if (entry == null)
        {
            throw new IllegalArgumentException("Unregistered C2S packet: " + packet.getClass().getName());
        }
        FriendlyByteBuf buf = PacketByteBufs.create();
        entry.encoder().accept(packet, buf);
        ClientPlayNetworking.send(entry.id(), buf);
    }

    public static void sendToPlayer(ServerPlayer player, Object packet)
    {
        throw new UnsupportedOperationException("No S2C custom packets registered in BeyondDimensions 0.8.11 (all UI sync goes via CompixelUI MenuSync)");
    }

    /** 兼容上游调用：保留 sendToServer 静态入口。 */
    public static final InstanceCompat INSTANCE = new InstanceCompat();

    public static final class InstanceCompat
    {
        public void sendToServer(Object packet)
        {
            BDPackets.sendToServer(packet);
        }
    }
}
