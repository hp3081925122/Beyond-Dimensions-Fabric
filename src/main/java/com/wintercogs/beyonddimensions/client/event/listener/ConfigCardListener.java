package com.wintercogs.beyonddimensions.client.event.listener;

import com.wintercogs.beyonddimensions.api.machine.Machine;
import com.wintercogs.beyonddimensions.api.machine.MachineItem;
import com.wintercogs.beyonddimensions.common.item.MachineConfigCardItem;
import com.wintercogs.beyonddimensions.network.PacketDistributor;
import com.wintercogs.beyonddimensions.network.packet.c2s.ConfigCardPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 配置卡的客户端右键拦截与世界线框高亮：按住 Ctrl 指向方块机器时通过 26.1.2 Gizmos 框出相连同类机器。
 */
public class ConfigCardListener
{
    private static @Nullable BlockPos outlinedFrom;
    private static long outlinedTick;
    private static List<BlockPos> outlined = List.of();

    public static void register()
    {
        // 世界线框高亮由 LevelRendererGizmoMixin 在每帧 Gizmos 收集阶段直接触发 onCollectGizmos()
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
            ConfigCardPacket.Operation operation = minecraft.hasControlDown() ? ConfigCardPacket.Operation.PASTE_CONNECTED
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

    /**
     * 在原版 Gizmos 每帧收集作用域内绘制相连同类机器的 3D 线框高亮。
     */
    public static void onCollectGizmos()
    {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.screen != null || !minecraft.hasControlDown())
            return;
        ItemStack card = player.getMainHandItem();
        if (!(card.getItem() instanceof MachineConfigCardItem))
            return;
        BlockPos target = targetMachine(minecraft);
        if (target == null || !(player.level().getBlockEntity(target) instanceof Machine machine))
            return;

        List<BlockPos> machines = connected(player.level(), target);
        boolean fits = MachineConfigCardItem.fits(card, machine.machineType());
        int argb = fits ? 0xFF59FF59 : 0xFFFF5959;
        GizmoStyle style = GizmoStyle.stroke(argb);
        for (BlockPos pos : machines)
        {
            Gizmos.cuboid(new AABB(pos).inflate(0.004), style);
        }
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
