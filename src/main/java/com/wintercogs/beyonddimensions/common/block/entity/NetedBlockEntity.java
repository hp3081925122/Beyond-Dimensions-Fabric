package com.wintercogs.beyonddimensions.common.block.entity;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.event.dimensionnet.NetedBlockEvent;
import com.wintercogs.beyonddimensions.common.block.NetedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class NetedBlockEntity extends BlockEntity
{
    private static final String NET_ID = "netId";
    public static final String CLIENT_SYNC_MARKER = "__bd_client_sync";

    private int netId = -1;
    private DimensionsNet net = null;
    private final List<Runnable> onNetChangeRunnables = new ArrayList<>();

    public NetedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState)
    {
        super(type, pos, blockState);
    }

    public int getNetId()
    {
        return netId;
    }

    public void setNetId(int id)
    {
        if (this.netId == id)
            return;

        int previousNetId = this.netId;
        this.netId = id;

        if (level != null)
        {
            refreshNetCache();
            setChanged();
            syncToClient();

            if (level instanceof ServerLevel serverLevel && getBlockState().getBlock() instanceof NetedBlock block)
            {
                if (previousNetId >= 0)
                {
                    NetedBlockEvent.UNBOUND.invoker().accept(new NetedBlockEvent.Unbound(
                            previousNetId, serverLevel, worldPosition, getBlockState(), block, this
                    ));
                }
                if (id >= 0)
                {
                    NetedBlockEvent.BOUND.invoker().accept(new NetedBlockEvent.Bound(
                            id, serverLevel, worldPosition, getBlockState(), block, this
                    ));
                }
            }
        }
    }

    public void clearNetId()
    {
        setNetId(-1);
    }

    public void setNetIdFromPlayer(ServerPlayer player)
    {
        DimensionsNet net = DimensionsNet.getPrimaryNetFromPlayer(player);
        if (net != null)
        {
            setNetId(net.getId());
        }
    }

    public void setNetIdFromPlayerOrClean(ServerPlayer player)
    {
        DimensionsNet net = DimensionsNet.getPrimaryNetFromPlayer(player);
        if (net != null)
        {
            setNetId(net.getId());
        }
        else
        {
            clearNetId();
        }
    }

    public DimensionsNet getNet()
    {
        if (netId >= 0)
        {
            if (net == null || net.deleted)
            {
                refreshNetCache();
            }
            return net;
        }
        return null;
    }

    protected void refreshNetCache()
    {
        if (getLevel() instanceof ServerLevel)
        {
            DimensionsNet netCache = DimensionsNet.getNetFromId(netId);
            if (netCache != null && !netCache.deleted)
            {
                net = netCache;
            }
            else
            {
                net = null;
            }
        }
    }

    public void addNetChangeTask(Runnable runnable)
    {
        onNetChangeRunnables.add(runnable);
    }

    public void onNetChange()
    {
        for (Runnable runnable : onNetChangeRunnables)
            runnable.run();
    }

    @Override
    public void setChanged()
    {
        super.setChanged();
        onNetChange();
    }

    @Override
    public final void load(CompoundTag tag)
    {
        // 1.20.1 原版客户端方块实体同步包直接调用 BlockEntity.load；此处作为模板入口先拦截轻量同步包，避免子类完整反序列化覆盖客户端字段
        if (tag != null && tag.getBoolean(CLIENT_SYNC_MARKER))
        {
            handleClientSync(tag);
            return;
        }
        super.load(tag);
        loadAdditional(tag);
    }

    /** 服务端存档完整反序列化入口（子类重写此方法而非 load，避免被客户端轻量同步包误触发）。 */
    protected void loadAdditional(CompoundTag tag)
    {
        this.netId = tag.getInt(NET_ID);
    }

    @Override
    protected void saveAdditional(CompoundTag tag)
    {
        super.saveAdditional(tag);
        tag.putInt(NET_ID, this.netId);
    }

    /** Fabric 方块实体加载回调，替代 Forge 的 onLoad()。 */
    public void onFabricLoad()
    {
        refreshNetCache();
    }

    @Override
    public final @NotNull CompoundTag getUpdateTag()
    {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(CLIENT_SYNC_MARKER, true);
        saveClientData(tag);
        return tag;
    }

    @Override
    public final @Nullable Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** 由 BlockEntityClientSyncMixin 在客户端拦截区块/数据同步包时路由调用。 */
    public final void handleClientSync(CompoundTag tag)
    {
        loadClientData(tag);
    }

    protected void saveClientData(CompoundTag tag)
    {
        tag.putInt(NET_ID, netId);
    }

    protected void loadClientData(CompoundTag tag)
    {
        if (tag.contains(NET_ID, Tag.TAG_INT))
            this.netId = tag.getInt(NET_ID);
    }

    protected final void syncToClient()
    {
        if (level != null && !level.isClientSide())
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
}
