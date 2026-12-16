package com.wintercogs.beyonddimensions.network.packet.c2s;

import com.wintercogs.beyonddimensions.api.machine.Machine;
import com.wintercogs.beyonddimensions.api.machine.MachineSetting;
import com.wintercogs.beyonddimensions.client.gui.MagnetToggleType;
import com.wintercogs.beyonddimensions.common.init.BDMachineSettings;
import com.wintercogs.beyonddimensions.common.item.NetMagnetItem;
import com.wintercogs.beyonddimensions.common.machine.setting.HopperFluidMode;
import com.wintercogs.beyonddimensions.common.machine.setting.HopperItemMode;
import com.wintercogs.beyonddimensions.common.machine.setting.RedStoneControlMode;
import com.wintercogs.beyonddimensions.integration.AccessorySlotHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record ToggleMagnetPacket(MagnetToggleType toggleType)
{
    private void toggleMagnet(Player player, List<ItemStack> itemStackList)
    {
        for (ItemStack stack : itemStackList)
        {
            if (stack.getItem() instanceof NetMagnetItem magnet)
            {
                Machine machine = magnet.machine(stack);
                switch (toggleType)
                {
                    case ALL ->
                            toggle(player, machine, BDMachineSettings.WORKING.get(), RedStoneControlMode.IGNORE, RedStoneControlMode.NOT_WORKING,
                                    "msg.beyonddimensions.magnet.open", "msg.beyonddimensions.magnet.close");
                    case ITEM ->
                            toggle(player, machine, BDMachineSettings.COLLECT_ITEMS.get(), HopperItemMode.ALLOW, HopperItemMode.DENY,
                                    "msg.beyonddimensions.magnet.itemopen", "msg.beyonddimensions.magnet.itemclose");
                    case FLUID ->
                            toggle(player, machine, BDMachineSettings.COLLECT_FLUIDS.get(), HopperFluidMode.ALLOW, HopperFluidMode.DENY,
                                    "msg.beyonddimensions.magnet.fluidopen", "msg.beyonddimensions.magnet.fluidclose");
                }
            }
        }
    }

    private static <T> void toggle(Player player, Machine machine, MachineSetting<T> setting, T on, T off, String openedKey, String closedKey)
    {
        boolean opening = !on.equals(machine.setting(setting));
        machine.setSetting(setting, opening ? on : off);
        player.sendSystemMessage(Component.translatable(opening ? openedKey : closedKey));
    }

    public static void handle(ToggleMagnetPacket packet, ServerPlayer player)
    {
        if (packet == null || player == null) return;
        packet.toggleMagnet(player, player.getInventory().items);
        List<ItemStack> accessories = AccessorySlotHelper.collectAll(player, stack -> !stack.isEmpty());
        if (!accessories.isEmpty())
        {
            packet.toggleMagnet(player, accessories);
        }
    }

    public static void encode(ToggleMagnetPacket packet, FriendlyByteBuf buf)
    {
        buf.writeEnum(packet.toggleType());
    }

    public static ToggleMagnetPacket decode(FriendlyByteBuf buf)
    {
        return new ToggleMagnetPacket(buf.readEnum(MagnetToggleType.class));
    }
}
