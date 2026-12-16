package com.wintercogs.beyonddimensions.integration.module.jade;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.dimensionnet.NetPermissionlevel;
import com.wintercogs.beyonddimensions.common.block.entity.NetedBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * 网络方块绑定的维度网络信息提示（客户端组件提供器，与服务端数据提供器分离以满足 Jade 1.21.6+ 要求）
 */
public enum NetedBlockNetworkComponent implements IBlockComponentProvider
{
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config)
    {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(NetedBlockNetworkProvider.BOUND))
        {
            if (accessor.getBlockEntity() instanceof NetedBlockEntity blockEntity && blockEntity.getNetId() < 0)
                tooltip.add(Component.translatable("tooltip.jade.beyonddimensions.net.unbound"));
            return;
        }

        if (!data.getBooleanOr(NetedBlockNetworkProvider.BOUND, false))
        {
            tooltip.add(Component.translatable("tooltip.jade.beyonddimensions.net.unbound"));
            return;
        }

        int netId = data.getIntOr(NetedBlockNetworkProvider.NET_ID, 0);
        Component networkName = DimensionsNet.getNetworkName(netId, data.getStringOr(NetedBlockNetworkProvider.CUSTOM_NAME, ""));
        tooltip.add(Component.translatable(
                "tooltip.jade.beyonddimensions.net.bound",
                networkName,
                netId,
                buildPermissionLabel(data.getStringOr(NetedBlockNetworkProvider.PERMISSION, ""))
        ));
    }

    @Override
    public Identifier getUid()
    {
        return NetedBlockNetworkProvider.UID;
    }

    private static Component buildPermissionLabel(String permission)
    {
        if (NetedBlockNetworkProvider.PERMISSION_NONE.equals(permission))
            return Component.translatable("tooltip.jade.beyonddimensions.net.permission.none");

        try
        {
            return switch (NetPermissionlevel.valueOf(permission))
            {
                case Owner ->
                        Component.translatable("menu.text.beyonddimensions.primary_net_switcher.permission.owner");
                case Manager ->
                        Component.translatable("menu.text.beyonddimensions.primary_net_switcher.permission.manager");
                case Member ->
                        Component.translatable("menu.text.beyonddimensions.primary_net_switcher.permission.member");
            };
        }
        catch (IllegalArgumentException ignored)
        {
            return Component.translatable("tooltip.jade.beyonddimensions.net.permission.none");
        }
    }
}
