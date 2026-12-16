package com.wintercogs.beyonddimensions.integration;

import net.fabricmc.loader.api.FabricLoader;

/**
 * 运行时可选模组存在性检测工具（基于 FabricLoader）。
 */
public final class ModPresence
{
    private ModPresence()
    {
    }

    public static boolean isLoaded(String modId)
    {
        return modId != null && !modId.isEmpty() && FabricLoader.getInstance().isModLoaded(modId);
    }
}
