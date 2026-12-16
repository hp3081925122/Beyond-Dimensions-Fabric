package com.wintercogs.beyonddimensions.integration.module.jade;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.dimensionnet.NetPermissionlevel;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.common.block.entity.NetedBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

/**
 * 网络方块绑定网络信息的服务端数据提供器
 */
public enum NetedBlockNetworkProvider implements IServerDataProvider<BlockAccessor>
{
    INSTANCE;

    static final Identifier UID = Identifier.fromNamespaceAndPath(BDConstants.MODID, "net_info");
    static final String BOUND = "bound";
    static final String NET_ID = "net_id";
    static final String CUSTOM_NAME = "custom_name";
    static final String PERMISSION = "permission";
    static final String PERMISSION_NONE = "none";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor)
    {
        data.putBoolean(BOUND, false);

        BlockEntity blockEntity = accessor.getBlockEntity();
        if (!(blockEntity instanceof NetedBlockEntity netedBlockEntity))
            return;

        int netId = netedBlockEntity.getNetId();
        if (netId < 0)
            return;

        DimensionsNet net = DimensionsNet.getNetFromId(netId);
        if (net == null)
            return;

        data.putBoolean(BOUND, true);
        data.putInt(NET_ID, netId);
        data.putString(CUSTOM_NAME, net.getCustomName());
        data.putString(PERMISSION, resolvePermission(net, accessor.getPlayer()));
    }

    @Override
    public boolean shouldRequestData(BlockAccessor accessor)
    {
        return accessor.getBlockEntity() instanceof NetedBlockEntity;
    }

    @Override
    public Identifier getUid()
    {
        return UID;
    }

    private static String resolvePermission(DimensionsNet net, Player player)
    {
        if (net.isOwner(player.getUUID()))
            return NetPermissionlevel.Owner.name();
        if (net.isManager(player.getUUID()))
            return NetPermissionlevel.Manager.name();
        if (net.getPlayers().contains(player.getUUID()))
            return NetPermissionlevel.Member.name();
        return PERMISSION_NONE;
    }
}
