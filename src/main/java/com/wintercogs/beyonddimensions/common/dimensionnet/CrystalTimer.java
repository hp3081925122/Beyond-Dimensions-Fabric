package com.wintercogs.beyonddimensions.common.dimensionnet;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.beyonddimensions.common.init.BDItems;
import com.wintercogs.beyonddimensions.config.ServerConfigRuntime;
import com.wintercogs.beyonddimensions.fabric.BDServerHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

/** 网络生成破碎时空结晶的计时：主世界游戏时间每到配置间隔的整数倍时生成一个。 */
public final class CrystalTimer
{
    private CrystalTimer() {}

    public static void generateCrystal(DimensionsNet net)
    {
        int interval = ServerConfigRuntime.crystalGenerateTime;
        MinecraftServer server = BDServerHolder.getServer();
        if (interval <= 0 || server == null)
            return;
        if (server.overworld().getGameTime() % (interval * 20L) != 0)
            return;
        ItemStack stack = new ItemStack(BDItems.SHATTERED_SPACE_TIME_CRYSTALLIZATION.get(), 1);
        net.getUnifiedStorage().insert(new ItemStackKey(stack), stack.getCount(), false);
    }
}
