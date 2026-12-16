package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.menu.workbench.PlayerWorkbenches;
import com.wintercogs.beyonddimensions.fabric.PlayerWorkbenchesHolder;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.world.entity.player.Player;

/**
 * 挂在玩家身上的工作台数据（1.20.1 Fabric 无 Data Attachment API，
 * 通过 PlayerWorkbenchesMixin 持久化至玩家原生 NBT，并在死亡/跨维度复制时同步）。
 */
public class BDAttachments
{
    public static PlayerWorkbenches getWorkbenches(Player player)
    {
        if (player instanceof PlayerWorkbenchesHolder holder)
        {
            return holder.beyonddimensions$getWorkbenches();
        }
        return new PlayerWorkbenches();
    }

    public static void register()
    {
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            if (oldPlayer instanceof PlayerWorkbenchesHolder oldHolder && newPlayer instanceof PlayerWorkbenchesHolder newHolder)
            {
                PlayerWorkbenches copied = new PlayerWorkbenches();
                copied.deserializeNBT(oldHolder.beyonddimensions$getWorkbenches().serializeNBT());
                newHolder.beyonddimensions$setWorkbenches(copied);
            }
        });
    }
}
