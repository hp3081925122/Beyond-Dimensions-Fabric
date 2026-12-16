package com.wintercogs.beyonddimensions.network.packet.c2s;

import com.wintercogs.beyonddimensions.common.menu.PrimaryNetSwitcherMenu;
import com.wintercogs.beyonddimensions.common.menu.SwitchMenuProvider;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public record OpenPrimaryNetSwitcherPacket()
{
    public static void handle(OpenPrimaryNetSwitcherPacket packet, ServerPlayer player)
    {
        if (packet == null || player == null) return;
        new SwitchMenuProvider(
                (containerId, playerInventory, ignoredPlayer) -> new PrimaryNetSwitcherMenu(containerId, playerInventory),
                Component.translatable("menu.title.beyonddimensions.primary_net_switcher")
        ).open(player);
    }

    public static void encode(OpenPrimaryNetSwitcherPacket packet, FriendlyByteBuf buf) {}

    public static OpenPrimaryNetSwitcherPacket decode(FriendlyByteBuf buf)
    {
        return new OpenPrimaryNetSwitcherPacket();
    }
}
