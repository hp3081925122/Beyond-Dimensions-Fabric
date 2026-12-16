package com.wintercogs.beyonddimensions.client.init;

import com.mojang.blaze3d.platform.InputConstants;
import com.wintercogs.beyonddimensions.api.dimensionnet.PrimaryNetSwitchAction;
import com.wintercogs.beyonddimensions.client.gui.MagnetToggleType;
import com.wintercogs.beyonddimensions.client.gui.NetMenuType;
import com.wintercogs.beyonddimensions.config.ClientConfigRuntime;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.network.PacketDistributor;
import com.wintercogs.beyonddimensions.network.packet.c2s.*;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户端快捷键注册与轮询分发（Fabric KeyBindingHelper，v0.8.11）。
 */
public class BDShortKeys
{
    private static final List<Pair<KeyMapping, Runnable>> KEY_MAPPINGS_WITH_CALLBACK = new ArrayList<>();
    private static final List<KeyMapping> KEY_MAPPINGS = new ArrayList<>();

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(BDConstants.MODID, "main")
    );

    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping(
            "key.beyonddimensions.open_gui",
            GLFW.GLFW_KEY_O,
            CATEGORY
    );

    public static final KeyMapping OPEN_TERMINAL_QUICK_KEY = new KeyMapping(
            "key.beyonddimensions.open_terminal_quick_key",
            GLFW.GLFW_KEY_P,
            CATEGORY
    );

    public static final KeyMapping MAIN_HAND_ITEM_TRANSFER_KEY = new KeyMapping(
            "key.beyonddimensions.main_hand_item_transfer_key",
            InputConstants.Type.MOUSE,
            GLFW.GLFW_MOUSE_BUTTON_MIDDLE,
            CATEGORY
    );

    public static final KeyMapping TOGGLE_MAGNET_KEY = new KeyMapping(
            "key.beyonddimensions.toggle_magnet_key",
            GLFW.GLFW_KEY_LEFT_BRACKET,
            CATEGORY
    );

    public static final KeyMapping TOGGLE_MAGNET_ITEM_KEY = new KeyMapping(
            "key.beyonddimensions.toggle_magnet_item_key",
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );

    public static final KeyMapping TOGGLE_MAGNET_FLUID_KEY = new KeyMapping(
            "key.beyonddimensions.toggle_magnet_fluid_key",
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );

    public static final KeyMapping OPEN_MAGNET_GUI_KEY = new KeyMapping(
            "key.beyonddimensions.open_magnet_gui_key",
            InputConstants.UNKNOWN.getValue(),
            CATEGORY
    );

    public static final KeyMapping OPEN_PRIMARY_NET_SWITCHER_KEY = new KeyMapping(
            "key.beyonddimensions.open_primary_net_switcher_key",
            GLFW.GLFW_KEY_U,
            CATEGORY
    );

    public static final KeyMapping CYCLE_PRIMARY_NET_KEY = new KeyMapping(
            "key.beyonddimensions.cycle_primary_net_key",
            GLFW.GLFW_KEY_RIGHT_BRACKET,
            CATEGORY
    );

    public static void processKeyInput()
    {
        for (Pair<KeyMapping, Runnable> pair : KEY_MAPPINGS_WITH_CALLBACK)
        {
            KeyMapping keyMapping = pair.getA();
            Runnable runnable = pair.getB();
            while (keyMapping.consumeClick())
            {
                runnable.run();
            }
        }
    }

    public static void registerKey(KeyMapping keyMapping)
    {
        KEY_MAPPINGS.add(keyMapping);
    }

    public static void registerKey(KeyMapping keyMapping, Runnable runnable)
    {
        KEY_MAPPINGS.add(keyMapping);
        KEY_MAPPINGS_WITH_CALLBACK.add(new Pair<>(keyMapping, runnable));
    }

    public static void registerKeys()
    {
        registerKey(OPEN_GUI_KEY, () -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            PacketDistributor.sendToServer(new OpenNetGuiPacket(player.getStringUUID(), NetMenuType.NET_MENU));
        });
        registerKey(OPEN_TERMINAL_QUICK_KEY, () -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            PacketDistributor.sendToServer(new OpenNetGuiPacket(player.getStringUUID(), NetMenuType.NET_TERMINAL));
        });
        registerKey(MAIN_HAND_ITEM_TRANSFER_KEY, () -> {
            Player player = Minecraft.getInstance().player;
            if (player == null || player.isCreative()) return;
            if (!player.getMainHandItem().isEmpty())
            {
                if (player.isShiftKeyDown())
                {
                    PacketDistributor.sendToServer(new PutHandItemToNetPacket(InteractionHand.MAIN_HAND));
                }
            }
            else
            {
                HitResult hit = Minecraft.getInstance().hitResult;
                if (hit == null || hit.getType() != HitResult.Type.BLOCK) return;
                Block targetBlock = player.level().getBlockState(((BlockHitResult) hit).getBlockPos()).getBlock();
                Item targetBlockItem = targetBlock.asItem();
                ItemStack targetStack = new ItemStack(targetBlockItem);
                PacketDistributor.sendToServer(new PickBlockFromNetPacket(targetStack));
            }
        });
        registerKey(TOGGLE_MAGNET_KEY, () -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            PacketDistributor.sendToServer(new ToggleMagnetPacket(MagnetToggleType.ALL));
        });
        registerKey(TOGGLE_MAGNET_ITEM_KEY, () -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            PacketDistributor.sendToServer(new ToggleMagnetPacket(MagnetToggleType.ITEM));
        });
        registerKey(TOGGLE_MAGNET_FLUID_KEY, () -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            PacketDistributor.sendToServer(new ToggleMagnetPacket(MagnetToggleType.FLUID));
        });
        registerKey(OPEN_MAGNET_GUI_KEY, () -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            PacketDistributor.sendToServer(new OpenMagnetGuiPacket());
        });
        registerKey(OPEN_PRIMARY_NET_SWITCHER_KEY, () -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            if (preventMultiNetworkSwitching(player)) return;
            PacketDistributor.sendToServer(new OpenPrimaryNetSwitcherPacket());
        });
        registerKey(CYCLE_PRIMARY_NET_KEY, () -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) return;
            if (preventMultiNetworkSwitching(player)) return;
            PacketDistributor.sendToServer(new PrimaryNetSwitchActionPacket(PrimaryNetSwitchAction.CYCLE_NEXT, -1));
        });

        for (KeyMapping keyMapping : KEY_MAPPINGS)
        {
            KeyMappingHelper.registerKeyMapping(keyMapping);
        }
    }

    private static boolean preventMultiNetworkSwitching(LocalPlayer player)
    {
        if (!ClientConfigRuntime.disableMultiNetworkSwitching)
        {
            return false;
        }
        player.sendSystemMessage(
                Component.translatable("msg.beyonddimensions.primary_net.switch.disabled_by_client_config")
        );
        return true;
    }
}
