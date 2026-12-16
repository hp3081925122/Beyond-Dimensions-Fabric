package com.wintercogs.beyonddimensions.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;

public class PlayerNameHelper
{
    public static final String UNKNOWN_PLAYER = "Unknown";

    /**
     * 根据 UUID 查询玩家名称：优先查询在线玩家，其次查询服务端档案解析器。
     */
    public static String getPlayerNameByUUID(UUID uuid, MinecraftServer infoProvider)
    {
        ServerPlayer onlinePlayer = infoProvider.getPlayerList().getPlayer(uuid);
        if (onlinePlayer != null)
        {
            return onlinePlayer.getGameProfile().name();
        }

        var services = infoProvider.services();
        Optional<GameProfile> profileInfo = services.profileResolver().fetchById(uuid);
        if (profileInfo.isPresent())
        {
            return profileInfo.get().name();
        }

        return UNKNOWN_PLAYER;
    }
}
