package com.wintercogs.beyonddimensions.api.capability.helper;

import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.api.storage.handler.impl.StackHandler;
import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.util.CapCtx;
import com.wintercogs.beyonddimensions.api.util.CommonHandler;
import com.wintercogs.beyonddimensions.api.util.USHandler;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * 记载所有可用能力的类，用于在 Fabric 平台为维度方块与物品动态注册和查询能力。
 */
public class CapabilityHelper
{
    /**
     * 存储类型 -> Fabric 方块能力查询表
     */
    public static final Map<ResourceLocation, BlockApiLookup<?, Direction>> BlockCapabilityMap = new HashMap<>();

    /**
     * 存储类型 -> Fabric 物品能力查询表
     */
    public static final Map<ResourceLocation, ItemApiLookup<?, ContainerItemContext>> ItemCapabilityMap = new HashMap<>();

    /**
     * 存储类型 -> UnifiedStorage 分化包装工厂
     */
    public static final Map<ResourceLocation, USHandler> USHandlerMap = new HashMap<>();

    /**
     * 存储类型 -> StackHandler 分化包装工厂
     */
    public static final Map<ResourceLocation, CommonHandler> CommonHandlerMap = new HashMap<>();

    /**
     * 注册默认的 Fabric 物品、流体与能量方块/物品能力查询表。
     */
    public static void registerDefaultFabricCapabilities()
    {
        BlockCapabilityMap.put(com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey.ID,
                net.fabricmc.fabric.api.transfer.v1.item.ItemStorage.SIDED);
        BlockCapabilityMap.put(com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey.ID,
                net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage.SIDED);
        BlockCapabilityMap.put(com.wintercogs.beyonddimensions.api.storage.key.impl.EnergyStackKey.ID,
                team.reborn.energy.api.EnergyStorage.SIDED);

        ItemCapabilityMap.put(com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey.ID,
                net.fabricmc.fabric.api.transfer.v1.item.ItemStorage.ITEM);
        ItemCapabilityMap.put(com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey.ID,
                net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage.ITEM);
        ItemCapabilityMap.put(com.wintercogs.beyonddimensions.api.storage.key.impl.EnergyStackKey.ID,
                team.reborn.energy.api.EnergyStorage.ITEM);
    }

    public static <T> void registerUSHandler(IStackKey<?> type, Function<UnifiedStorage, T> handler)
    {
        if (USHandlerMap.containsKey(type.getTypeId()))
            throw new RuntimeException("此类型的统一存储分化表被重复注册：" + type.getTypeId());
        USHandlerMap.put(type.getTypeId(), USHandler.contextless(handler));
    }

    public static <T> void registerUSHandler(IStackKey<?> type, BiFunction<UnifiedStorage, CapCtx, T> handler)
    {
        if (USHandlerMap.containsKey(type.getTypeId()))
            throw new RuntimeException("此类型的统一存储分化表被重复注册：" + type.getTypeId());
        USHandlerMap.put(type.getTypeId(), USHandler.contextual(handler));
    }

    public static <T> void registerStackTypedHandler(IStackKey<?> type, Function<StackHandler, T> handler)
    {
        if (CommonHandlerMap.containsKey(type.getTypeId()))
            throw new RuntimeException("此类型的通用存储分化表已被注册：" + type.getTypeId());
        CommonHandlerMap.put(type.getTypeId(), CommonHandler.contextless(handler));
    }

    public static <T> void registerStackTypedHandler(IStackKey<?> type, BiFunction<StackHandler, CapCtx, T> handler)
    {
        if (CommonHandlerMap.containsKey(type.getTypeId()))
            throw new RuntimeException("此类型的通用存储分化表已被注册：" + type.getTypeId());
        CommonHandlerMap.put(type.getTypeId(), CommonHandler.contextual(handler));
    }

    /**
     * 查询指定方块面的能力实例。
     */
    public static @Nullable Object findBlockCapability(Level level, BlockPos pos, @Nullable Direction side, BlockApiLookup<?, Direction> lookup)
    {
        if (level == null || pos == null || lookup == null) return null;
        return lookup.find(level, pos, side);
    }

    /**
     * 针对单个物品栈创建可变上下文并查询物品能力（例如桶/便携储罐/能量电池）。
     */
    public static @Nullable ItemCapResult findItemCapability(ItemStack stack, ItemApiLookup<?, ContainerItemContext> lookup)
    {
        if (stack == null || stack.isEmpty() || lookup == null) return null;
        MutableItemSlot slot = new MutableItemSlot(stack.copy());
        ContainerItemContext ctx = ContainerItemContext.ofSingleSlot(slot);
        Object handler = lookup.find(stack, ctx);
        if (handler == null) return null;
        return new ItemCapResult(handler, slot);
    }

    public record ItemCapResult(Object handler, MutableItemSlot slot)
    {
        public ItemStack getResultStack()
        {
            return slot.toItemStack();
        }
    }

    /**
     * 用于包装单个物品槽的事务安全 SingleSlotStorage，供桶装倒、电池充放电等物品能力交互后取回结果物品栈。
     */
    public static final class MutableItemSlot extends SnapshotParticipant<ItemStack> implements SingleSlotStorage<ItemVariant>
    {
        private ItemStack stack;

        public MutableItemSlot(ItemStack initial)
        {
            this.stack = initial == null ? ItemStack.EMPTY : initial;
        }

        public ItemStack toItemStack()
        {
            return stack;
        }

        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction)
        {
            if (resource.isBlank() || maxAmount <= 0) return 0;
            if (!stack.isEmpty() && !resource.matches(stack)) return 0;
            int maxStack = resource.getItem().getDefaultMaxStackSize();
            int current = stack.isEmpty() ? 0 : stack.getCount();
            int space = Math.max(0, maxStack - current);
            int toAdd = (int) Math.min(space, maxAmount);
            if (toAdd <= 0) return 0;
            updateSnapshots(transaction);
            if (stack.isEmpty())
            {
                stack = resource.toStack(toAdd);
            }
            else
            {
                stack = stack.copyWithCount(current + toAdd);
            }
            return toAdd;
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction)
        {
            if (resource.isBlank() || maxAmount <= 0 || stack.isEmpty() || !resource.matches(stack)) return 0;
            int toTake = (int) Math.min(stack.getCount(), maxAmount);
            if (toTake <= 0) return 0;
            updateSnapshots(transaction);
            int remain = stack.getCount() - toTake;
            stack = remain <= 0 ? ItemStack.EMPTY : stack.copyWithCount(remain);
            return toTake;
        }

        @Override
        public boolean isResourceBlank()
        {
            return stack.isEmpty();
        }

        @Override
        public ItemVariant getResource()
        {
            return stack.isEmpty() ? ItemVariant.blank() : ItemVariant.of(stack);
        }

        @Override
        public long getAmount()
        {
            return stack.isEmpty() ? 0 : stack.getCount();
        }

        @Override
        public long getCapacity()
        {
            return stack.isEmpty() ? 64 : stack.getMaxStackSize();
        }

        @Override
        protected ItemStack createSnapshot()
        {
            return stack.copy();
        }

        @Override
        protected void readSnapshot(ItemStack snapshot)
        {
            this.stack = snapshot;
        }
    }
}
