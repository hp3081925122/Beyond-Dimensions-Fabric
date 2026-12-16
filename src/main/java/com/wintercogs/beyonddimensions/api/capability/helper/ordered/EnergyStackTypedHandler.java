package com.wintercogs.beyonddimensions.api.capability.helper.ordered;

import com.wintercogs.beyonddimensions.api.storage.handler.impl.StackHandler;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EmptyStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.impl.EnergyStackKey;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import team.reborn.energy.api.EnergyStorage;

/**
 * 基于有序 StackHandler 的 Team Reborn Energy API 能量存储视图，支持事务回滚。
 */
public class EnergyStackTypedHandler extends SnapshotParticipant<Long> implements EnergyStorage
{
    private final StackHandler handlerStorage;
    private long pendingDelta = 0L;

    public EnergyStackTypedHandler(StackHandler handlerStorage)
    {
        this.handlerStorage = handlerStorage;
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction)
    {
        if (maxAmount <= 0) return 0L;
        long simRem = handlerStorage.insert(EnergyStackKey.INSTANCE, maxAmount, true).amount();
        long accepted = Math.min(maxAmount - simRem, Math.max(0L, getCapacity() - getAmount()));
        if (accepted <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDelta += accepted;
        return accepted;
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction)
    {
        if (maxAmount <= 0) return 0L;
        long avail = getAmount();
        if (avail <= 0) return 0L;
        long want = Math.min(maxAmount, avail);
        long simExtracted = handlerStorage.extract(EnergyStackKey.INSTANCE, want, true, false).amount();
        long taken = Math.min(want, Math.max(simExtracted, avail));
        if (taken <= 0) return 0L;

        updateSnapshots(transaction);
        pendingDelta -= taken;
        return taken;
    }

    @Override
    public long getAmount()
    {
        long base = handlerStorage.getBucket(EnergyStackKey.ID)
                .map(bucket -> {
                    long sum = 0L;
                    for (int i = 0; i < bucket.size(); i++)
                    {
                        long amt = handlerStorage.getStackBySlot(bucket.get(i)).amount();
                        if (amt > 0)
                        {
                            if (Long.MAX_VALUE - sum <= amt) return Long.MAX_VALUE;
                            sum += amt;
                        }
                    }
                    return sum;
                })
                .orElse(0L);
        return Math.max(0L, base + pendingDelta);
    }

    @Override
    public long getCapacity()
    {
        long sumSlot = 0L;
        long cap = Math.min(EnergyStackKey.INSTANCE.getVanillaMaxStackSize(), handlerStorage.getSlotCapacity(0));
        var energyBucketOpt = handlerStorage.getBucket(EnergyStackKey.ID);
        if (energyBucketOpt.isPresent()) sumSlot += energyBucketOpt.get().size();
        var emptyBucketOpt = handlerStorage.getBucket(EmptyStackKey.INSTANCE);
        if (emptyBucketOpt.isPresent()) sumSlot += emptyBucketOpt.get().size();
        if (sumSlot <= 0 || cap <= 0) return 0L;
        if (sumSlot > Long.MAX_VALUE / cap) return Long.MAX_VALUE;
        return sumSlot * cap;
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
            handlerStorage.insert(EnergyStackKey.INSTANCE, delta, false);
        }
        else if (delta < 0)
        {
            handlerStorage.extract(EnergyStackKey.INSTANCE, -delta, false, false);
        }
    }
}
