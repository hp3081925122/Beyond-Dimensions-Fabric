package com.wintercogs.beyonddimensions.network.packet.c2s;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.common.init.BDItems;
import com.wintercogs.beyonddimensions.common.menu.NetMagnetMenu;
import com.wintercogs.beyonddimensions.fabric.BDMenuHelper;
import com.wintercogs.beyonddimensions.util.InventoryHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;

public record OpenMagnetGuiPacket()
{
    public static void handle(OpenMagnetGuiPacket packet, ServerPlayer player)
    {
        if (packet == null || player == null) return;
        DimensionsNet net = DimensionsNet.getPrimaryNetFromPlayer(player);
        if (net == null) return;

        ItemStack itemStack = InventoryHelper.findItemInPlayerInventory(player, BDItems.NET_MAGNET_ITEM.get());
        if (itemStack == null || itemStack.isEmpty()) return;

        BDMenuHelper.openMenu(player, new SimpleMenuProvider((containerId, inv, serverPlayer) ->
                new NetMagnetMenu(containerId, inv, itemStack),
                Component.translatable("menu.title.beyonddimensions.magnet_menu")));
    }

    public static void encode(OpenMagnetGuiPacket packet, FriendlyByteBuf buf) {}

    public static OpenMagnetGuiPacket decode(FriendlyByteBuf buf)
    {
        return new OpenMagnetGuiPacket();
    }
}
