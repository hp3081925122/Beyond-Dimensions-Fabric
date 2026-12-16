package com.wintercogs.beyonddimensions.api.capability.helper.unordered;

import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EnergyStackKey;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import team.reborn.energy.api.EnergyStorage;

/**
 * 基于 UnifiedStorage 的 Team Reborn Energy API 能量存储视图，完整支持 Fabric 事务回滚。
 */
public class EnergyUnifiedStorageHandler extends SnapshotParticipant<Long> implements EnergyStorage
{
    private final UnifiedStorage storage;
    private final boolean allowInsert;
    private final boolean allowExtract;
    private long pendingDelta = 0L;

    public EnergyUnifiedStorageHandler(UnifiedStorage storage)
    {
        this(storage, true, true);
    }

    public EnergyUnifiedStorageHandler(UnifiedStorage storage, boolean allowInsert, boolean allowExtract)
    {
        this.storage = storage;
        this.allowInsert = allowInsert;
        this.allowExtract = allowExtract;
    }

    @Override
    public boolean supportsInsertion()
    {
        return allowInsert;
    }

    @Override
    public boolean supportsExtraction()
    {
        return allowExtract;
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction)
    {
        if (!allowInsert || maxAmount <= 0) return 0L;
        long base = storage.getStackByKey(EnergyStackKey.INSTANCE).amount();
        long current = Math.max(0L, base + pendingDelta);
        if (current <= 0 && storage.isFullSlotsSize()) return 0L;
        long simRem = storage.insert(EnergyStackKey.INSTANCE, maxAmount, true).amount();
        long simAccepted = maxAmount - simRem;
        long room = Math.max(0L, storage.getSlotCapacity(0) - current);
        long accepted = Math.min(simAccepted, room);
        if (accepted <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDelta += accepted;
        return accepted;
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction)
    {
        if (!allowExtract || maxAmount <= 0) return 0L;
        long avail = getAmount();
        if (avail <= 0) return 0L;
        long want = Math.min(maxAmount, avail);
        long simExtracted = storage.extract(EnergyStackKey.INSTANCE, want, true, false).amount();
        long taken = Math.min(want, Math.max(simExtracted, avail));
        if (taken <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDelta -= taken;
        return taken;
    }

    @Override
    public long getAmount()
    {
        return Math.max(0L, storage.getStackByKey(EnergyStackKey.INSTANCE).amount() + pendingDelta);
    }

    @Override
    public long getCapacity()
    {
        return storage.getSlotCapacity(0);
    }

    @Override
    protected Long createSnapshot()
    {
        return pendingDelta;
    }

    @Override
    protected void readSnapshot(Long snapshot)
    {
        this.pendingDelta = snapshot;
    }

    @Override
    protected void onFinalCommit()
    {
        long delta = this.pendingDelta;
        this.pendingDelta = 0L;
        if (delta > 0)
        {
            storage.insert(EnergyStackKey.INSTANCE, delta, false);
        }
        else if (delta < 0)
        {
            storage.extract(EnergyStackKey.INSTANCE, -delta, false, false);
        }
    }
}
