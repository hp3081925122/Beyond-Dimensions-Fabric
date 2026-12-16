package com.wintercogs.beyonddimensions.client.event.listener;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wintercogs.beyonddimensions.api.machine.Machine;
import com.wintercogs.beyonddimensions.api.machine.MachineItem;
import com.wintercogs.beyonddimensions.common.item.MachineConfigCardItem;
import com.wintercogs.beyonddimensions.network.PacketDistributor;
import com.wintercogs.beyonddimensions.network.packet.c2s.ConfigCardPacket;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 配置卡的客户端右键拦截与世界线框高亮：按住 Ctrl 指向方块机器时框出相连同类机器。
 */
public class ConfigCardListener
{
    private static @Nullable BlockPos outlinedFrom;
    private static long outlinedTick;
    private static List<BlockPos> outlined = List.of();

    public static void register()
    {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ConfigCardListener::onRenderLevel);
    }

    /**
     * 由客户端 MinecraftUseItemMixin 在主手右键开始时调用；返回 true 表示已拦截并挥手，不再执行原版方块/物品交互。
     */
    public static boolean onUseMainHand(Minecraft minecraft)
    {
        LocalPlayer player = minecraft.player;
        if (player == null || player.isSpectator())
            return false;
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof MachineConfigCardItem)
        {
            BlockPos pos = targetMachine(minecraft);
            if (pos == null)
                return false;
            ConfigCardPacket.Operation operation = Screen.hasControlDown() ? ConfigCardPacket.Operation.PASTE_CONNECTED
                    : player.isShiftKeyDown() ? ConfigCardPacket.Operation.PASTE
                    : ConfigCardPacket.Operation.COPY;
            PacketDistributor.sendToServer(ConfigCardPacket.block(operation, pos));
        }
        else if (main.getItem() instanceof MachineItem && player.getOffhandItem().getItem() instanceof MachineConfigCardItem)
        {
            PacketDistributor.sendToServer(ConfigCardPacket.item(player.isShiftKeyDown()));
        }
        else
        {
            return false;
        }
        player.swing(InteractionHand.MAIN_HAND);
        return true;
    }

    private static void onRenderLevel(WorldRenderContext context)
    {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null || !Screen.hasControlDown())
            return;
        ItemStack card = player.getMainHandItem();
        if (!(card.getItem() instanceof MachineConfigCardItem))
            return;
        BlockPos target = targetMachine(minecraft);
        if (target == null || !(player.level().getBlockEntity(target) instanceof Machine machine))
            return;

        List<BlockPos> machines = connected(player.level(), target);
        boolean fits = MachineConfigCardItem.fits(card, machine.machineType());
        float red = fits ? 0.35F : 1.0F;
        float green = fits ? 1.0F : 0.35F;

        PoseStack pose = context.matrixStack();
        if (pose == null)
            return;
        Vec3 camera = context.camera().getPosition();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        for (BlockPos pos : machines)
            LevelRenderer.renderLineBox(pose, lines, new AABB(pos).inflate(0.004), red, green, 0.35F, 1.0F);
        pose.popPose();
        buffers.endBatch(RenderType.lines());
    }

    private static @Nullable BlockPos targetMachine(Minecraft minecraft)
    {
        if (minecraft.level == null || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
            return null;
        return minecraft.level.getBlockEntity(hit.getBlockPos()) instanceof Machine ? hit.getBlockPos() : null;
    }

    private static List<BlockPos> connected(Level level, BlockPos from)
    {
        long tick = level.getGameTime();
        if (!from.equals(outlinedFrom) || tick != outlinedTick)
        {
            outlined = MachineConfigCardItem.connected(level, from);
            outlinedFrom = from;
            outlinedTick = tick;
        }
        return outlined;
    }
}
