package com.wintercogs.beyonddimensions.common.block.entity;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.event.dimensionnet.NetedBlockEvent;
import com.wintercogs.beyonddimensions.common.block.NetedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class NetedBlockEntity extends BlockEntity
{
    private static final String NET_ID = "netId";

    // 存储接口所对应的维度网络id，用于和维度网络交互
    private int netId = -1;// 初始化为-1，任何小于0（不包括0）的id表示未绑定网络
    private DimensionsNet net = null; //缓存net
    private List<Runnable> onNetChangeRunnables = new ArrayList<>();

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

        // 标识符变化时更新缓存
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
        if (netId >= 0) // netId作为方块网络的第一标识符高于缓存
        {
            if (net == null || net.deleted)
            {
                // 当缓存无效时尝试更正
                refreshNetCache();
            }
            return net; // 返回最终缓存
        }
        else
        {
            return null;
        }
    }

    // 更新网络缓存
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
    protected final void loadAdditional(@NotNull ValueInput input)
    {
        super.loadAdditional(input);
        if (input instanceof TagValueInput tagInput)
        {
            loadAdditional(tagInput.input, tagInput.lookup());
        }
        else
        {
            input.getInt(NET_ID).ifPresent(id -> this.netId = id);
        }
    }

    @Override
    protected final void saveAdditional(@NotNull ValueOutput output)
    {
        super.saveAdditional(output);
        if (output instanceof TagValueOutput tagOutput)
        {
            HolderLookup.Provider registries = this.level != null
                    ? this.level.registryAccess()
                    : (com.wintercogs.beyonddimensions.fabric.BDServerHolder.getServer() != null
                        ? com.wintercogs.beyonddimensions.fabric.BDServerHolder.getServer().registryAccess()
                        : RegistryAccess.EMPTY);
            saveAdditional(tagOutput.output, registries);
        }
        else
        {
            output.putInt(NET_ID, this.netId);
        }
    }

    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        if (tag.contains(NET_ID))
            this.netId = tag.getIntOr(NET_ID, -1);
    }

    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        tag.putInt(NET_ID, this.netId);
    }

    @Override
    public void preRemoveSideEffects(@NotNull BlockPos pos, @NotNull BlockState state)
    {
        super.preRemoveSideEffects(pos, state);
        if (level != null && !level.isClientSide())
        {
            clearNetId();
        }
    }

    /**
     * Fabric 方块实体加载回调（由 ServerBlockEntityEvents.BLOCK_ENTITY_LOAD 触发）。
     */
    public void onFabricLoad()
    {
        refreshNetCache();
    }

    /** 客户端增量同步包标记，用于区分仅含客户端视图字段的更新包与服务端完整磁盘存档。 */
    public static final String CLIENT_SYNC_MARKER = "_bd_client_sync";

    /**
     * 区块包与方块更新包带给客户端的数据，只含 {@link #saveClientData} 写出的字段。
     */
    @Override
    public final @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries)
    {
        CompoundTag tag = new CompoundTag();
        saveClientData(tag, registries);
        tag.putBoolean(CLIENT_SYNC_MARKER, true);
        return tag;
    }

    /**
     * 在客户端读入 {@link #saveClientData} 写出的字段（由 BlockEntityClientSyncMixin 路由调用）。
     */
    public final void handleClientSync(CompoundTag tag, HolderLookup.Provider registries)
    {
        loadClientData(tag, registries);
    }

    @Override
    public final @Nullable Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /**
     * 在服务端写出客户端需要读取的字段，区块包与方块更新包共用；子类追加时先调用 super
     */
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries)
    {
        tag.putInt(NET_ID, netId);
    }

    /**
     * 在客户端读入 {@link #saveClientData} 写出的字段。收到的不是完整存档，字段可能缺失；子类追加时先调用 super
     */
    protected void loadClientData(CompoundTag tag, HolderLookup.Provider registries)
    {
        if (tag.contains(NET_ID))
            this.netId = tag.getIntOr(NET_ID, -1);
    }

    /**
     * 在服务端调用：{@link #saveClientData} 写出的数据改变后，把它发给附近的玩家
     */
    protected final void syncToClient()
    {
        if (level != null && !level.isClientSide())
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
}
