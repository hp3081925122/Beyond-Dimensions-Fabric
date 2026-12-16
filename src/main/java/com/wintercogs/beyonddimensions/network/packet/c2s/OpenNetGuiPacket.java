package com.wintercogs.beyonddimensions.network.packet.c2s;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.client.gui.NetMenuType;
import com.wintercogs.beyonddimensions.common.init.BDMenus;
import com.wintercogs.beyonddimensions.common.item.NetTerminalItem;
import com.wintercogs.beyonddimensions.common.item.NetedItem;
import com.wintercogs.beyonddimensions.common.menu.DimensionsNetMenu;
import com.wintercogs.beyonddimensions.common.menu.SwitchMenuProvider;
import com.wintercogs.beyonddimensions.integration.AccessorySlotHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public record OpenNetGuiPacket(String uuid, NetMenuType target)
{
    public static void handle(OpenNetGuiPacket packet, ServerPlayer player)
    {
        if (packet == null || player == null) return;

        DimensionsNet net = DimensionsNet.getPrimaryNetFromPlayer(player);
        if (net != null)
        {
            NetMenuType targetMenu = packet.target();
            if (targetMenu == NetMenuType.NET_MENU)
            {
                DimensionsNetMenu.open(player, new SwitchMenuProvider(
                        (containerId, playerInventory, _player) -> new DimensionsNetMenu(BDMenus.Dimensions_Net_Menu.get(), containerId, playerInventory, net.getUnifiedStorage()),
                        Component.translatable("menu.title.beyonddimensions.dimensionnetmenu")
                ));
            }
            else if (targetMenu == NetMenuType.NET_TERMINAL)
            {
                ItemStack terminalStack = null;
                if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof NetTerminalItem)
                    terminalStack = player.getItemInHand(InteractionHand.MAIN_HAND);
                else if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof NetTerminalItem)
                    terminalStack = player.getItemInHand(InteractionHand.OFF_HAND);
                else
                {
                    for (ItemStack itemStack : player.getInventory().items)
                    {
                        if (itemStack.getItem() instanceof NetTerminalItem)
                        {
                            terminalStack = itemStack;
                            break;
                        }
                    }

                    if (terminalStack == null)
                    {
                        terminalStack = AccessorySlotHelper.findFirst(player,
                                itemStack -> itemStack.getItem() instanceof NetTerminalItem && NetedItem.getNetId(itemStack) >= 0);
                    }
                }

                if (terminalStack != null)
                {
                    NetTerminalItem.contextMap.put(player, new NetTerminalItem.MenuTriggerContext(InteractionHand.MAIN_HAND, terminalStack));
                    DimensionsNetMenu.open(player, (NetTerminalItem) terminalStack.getItem());
                }
            }
        }
    }

    public static void encode(OpenNetGuiPacket packet, FriendlyByteBuf buf)
    {
        buf.writeUtf(packet.uuid());
        buf.writeEnum(packet.target());
    }

    public static OpenNetGuiPacket decode(FriendlyByteBuf buf)
    {
        return new OpenNetGuiPacket(buf.readUtf(), buf.readEnum(NetMenuType.class));
    }
}
