package com.wintercogs.beyonddimensions.util;

import com.wintercogs.beyonddimensions.fabric.BDServerHolder;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.NotNull;

/**
 * 安全获取当前上下文最合适的注册表访问器（兼容专用服务端与客户端）。
 */
public final class RegistryAccessResolver
{
    private static final HolderLookup.Provider BUILTIN =
            RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

    public static @NotNull HolderLookup.Provider resolve()
    {
        var srv = BDServerHolder.getCurrentServer();
        if (srv != null && srv.isSameThread()) return srv.registryAccess();

        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
        {
            HolderLookup.Provider clientProv = ClientResolver.resolve();
            if (clientProv != null) return clientProv;
        }

        return BUILTIN;
    }

    private static final class ClientResolver
    {
        private static HolderLookup.Provider resolve()
        {
            var mc = Minecraft.getInstance();
            var conn = mc.getConnection();
            if (conn != null) return conn.registryAccess();
            if (mc.level != null) return mc.level.registryAccess();
            return null;
        }
    }
}
