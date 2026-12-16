package com.wintercogs.beyonddimensions.integration.module.rs.storage;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.api.storage.external.ExternalStorageProvider;
import com.refinedmods.refinedstorage.common.Platform;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.integration.module.rs.RSHelper;
import com.wintercogs.beyonddimensions.integration.module.rs.block.entity.RSNetPathwayBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

import org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.Iterator;

/**
 * Refined Storage 2 外部存储提供器：对接维度统一存储，并按平台桶容量自动换算流体单位（Fabric 下 1 mB = 81 Droplets）。
 */
public class BD_RSExternalStorageProvider implements ExternalStorageProvider
{
    private final ServerLevel level;
    private final BlockPos pos;

    public BD_RSExternalStorageProvider(ServerLevel level, BlockPos pos)
    {
        this.level = level;
        this.pos = pos;
    }

    public static long fluidUnitScale(ResourceKey key)
    {
        if (key instanceof FluidResource)
        {
            long bucket = Platform.INSTANCE.getBucketAmount();
            return Math.max(1L, bucket / 1000L);
        }
        return 1L;
    }

    @Override
    public @NotNull Iterator<ResourceAmount> iterator()
    {
        RSNetPathwayBlockEntity rsBe = getBe();
        if (rsBe == null)
        {
            return Collections.emptyIterator();
        }
        return rsBe.rsExternalSnapshotIterator();
    }

    @Override
    public long extract(@NotNull ResourceKey resourceKey, long amount, @NotNull Action action, @NotNull Actor actor)
    {
        RSNetPathwayBlockEntity rsBe = getBe();
        if (rsBe == null || amount <= 0) return 0L;

        UnifiedStorage us = rsBe.getUnifiedStorageForRsOrNull();
        if (us == null) return 0L;

        long scale = fluidUnitScale(resourceKey);
        long mbRequest = amount / scale;
        if (mbRequest <= 0) return 0L;

        return RSHelper.fromRSKeyToIStack(resourceKey)
                .map(s -> us.extract(s, mbRequest, action == Action.SIMULATE, false).amount() * scale)
                .orElse(0L);
    }

    @Override
    public long insert(@NotNull ResourceKey resourceKey, long amount, @NotNull Action action, @NotNull Actor actor)
    {
        RSNetPathwayBlockEntity rsBe = getBe();
        if (rsBe == null || amount <= 0) return 0L;

        UnifiedStorage us = rsBe.getUnifiedStorageForRsOrNull();
        if (us == null) return 0L;

        long scale = fluidUnitScale(resourceKey);
        long mbRequest = amount / scale;
        if (mbRequest <= 0) return 0L;

        return RSHelper.fromRSKeyToIStack(resourceKey)
                .map(s -> (mbRequest - us.insert(s, mbRequest, action == Action.SIMULATE).amount()) * scale)
                .orElse(0L);
    }

    private @Nullable RSNetPathwayBlockEntity getBe()
    {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof RSNetPathwayBlockEntity rsBe)
        {
            return rsBe;
        }
        return null;
    }
}
