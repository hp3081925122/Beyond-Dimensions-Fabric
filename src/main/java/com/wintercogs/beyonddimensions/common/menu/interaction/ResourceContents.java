package com.wintercogs.beyonddimensions.common.menu.interaction;

import com.wintercogs.beyonddimensions.api.capability.helper.CapabilityHelper;
import com.wintercogs.beyonddimensions.api.capability.helper.wrapper.IStackHandlerWrapper;
import com.wintercogs.beyonddimensions.api.capability.helper.wrapper.StackHandlerWrapperHelper;
import com.wintercogs.beyonddimensions.api.storage.fluid.FluidStack;
import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.StackKeyRegistry;
import com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey;
import com.wintercogs.beyonddimensions.common.init.BDFluids;
import com.wintercogs.beyonddimensions.common.item.XpExchangeItem;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Function;

/**
 * 物品携带的资源：经验棒代表经验流体，带存储能力的容器代表它的第一份内容物（Fabric ItemApiLookup 实现）。
 */
public final class ResourceContents
{
    private ResourceContents()
    {
    }

    public static @Nullable IStackKey<?> of(ItemStack stack)
    {
        if (stack.getItem() instanceof XpExchangeItem)
            return new FluidStackKey(new FluidStack(BDFluids.XP_FLUID.source(), 1));
        ItemStack single = stack.copyWithCount(1);
        for (var entry : CapabilityHelper.ItemCapabilityMap.entrySet())
        {
            IStackHandlerWrapper<Object> handler = wrapper(single, entry.getKey(), entry.getValue());
            if (handler == null || handler.getSlots() <= 0)
                continue;
            KeyAmount contents = StackKeyRegistry.getType(entry.getKey()).fromStackObject(handler.getStackInSlot(0));
            if (contents != null && !contents.key().isEmpty())
                return contents.key();
        }
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static @Nullable IStackHandlerWrapper<Object> wrapper(ItemStack stack, ResourceLocation typeId, @Nullable ItemApiLookup<?, ContainerItemContext> capability)
    {
        if (capability == null)
            return null;
        CapabilityHelper.ItemCapResult result = CapabilityHelper.findItemCapability(stack, capability);
        if (result == null)
            return null;
        Function getter = StackHandlerWrapperHelper.stackWrappers.get(typeId);
        if (getter == null)
            return null;
        IStackHandlerWrapper<Object> delegate = (IStackHandlerWrapper<Object>) getter.apply(result.handler());
        if (delegate == null)
            return null;
        return new ContextualItemWrapper(delegate, result);
    }

    /** 保留容器事务后变更结果（如空桶变水桶、水桶变空桶、电池电量变化）的包装器。 */
    private static final class ContextualItemWrapper implements IStackHandlerWrapper<Object>
    {
        private final IStackHandlerWrapper<Object> delegate;
        private final CapabilityHelper.ItemCapResult capResult;

        private ContextualItemWrapper(IStackHandlerWrapper<Object> delegate, CapabilityHelper.ItemCapResult capResult)
        {
            this.delegate = delegate;
            this.capResult = capResult;
        }

        @Override
        public ResourceLocation getTypeId() { return delegate.getTypeId(); }

        @Override
        public int getSlots() { return delegate.getSlots(); }

        @Override
        public Object getStackInSlot(int slot) { return delegate.getStackInSlot(slot); }

        @Override
        public long getCapacity(int slot) { return delegate.getCapacity(slot); }

        @Override
        public boolean isStackValid(int slot, Object stack) { return delegate.isStackValid(slot, stack); }

        @Override
        public long insert(int slot, Object stack, boolean sim) { return delegate.insert(slot, stack, sim); }

        @Override
        public long insert(Object stack, boolean sim) { return delegate.insert(stack, sim); }

        @Override
        public long extract(int slot, long amount, boolean sim) { return delegate.extract(slot, amount, sim); }

        @Override
        public long extract(Object stack, boolean sim) { return delegate.extract(stack, sim); }

        @Override
        public Optional<ItemStack> getContainer()
        {
            return Optional.of(capResult.getResultStack());
        }
    }
}
