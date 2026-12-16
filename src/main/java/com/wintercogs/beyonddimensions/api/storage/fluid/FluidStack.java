package com.wintercogs.beyonddimensions.api.storage.fluid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Fabric 平台的轻量流体堆叠对象（内部单位统一为 mB，1 桶 = 1000 mB；
 * 与 Fabric Transfer API 的 Droplets 换算比例为 1 mB = 81 Droplets）。
 */
public final class FluidStack
{
    public static final int BUCKET_VOLUME = 1000;
    public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / BUCKET_VOLUME; // 81L

    public static final FluidStack EMPTY = new FluidStack(Fluids.EMPTY, 0, DataComponentPatch.EMPTY);

    public static final Codec<FluidStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("id").forGetter(s -> BuiltInRegistries.FLUID.wrapAsHolder(s.getFluid())),
            Codec.INT.optionalFieldOf("amount", 0).forGetter(FluidStack::getAmount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
    ).apply(instance, (holder, amt, patch) -> new FluidStack(holder.value(), amt, patch)));

    public static final Codec<FluidStack> OPTIONAL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.holderByNameCodec().optionalFieldOf("id", BuiltInRegistries.FLUID.wrapAsHolder(Fluids.EMPTY))
                    .forGetter(s -> BuiltInRegistries.FLUID.wrapAsHolder(s.getFluid())),
            Codec.INT.optionalFieldOf("amount", 0).forGetter(FluidStack::getAmount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch)
    ).apply(instance, (holder, amt, patch) -> {
        if (holder.value() == Fluids.EMPTY || amt <= 0)
        {
            return EMPTY;
        }
        return new FluidStack(holder.value(), amt, patch);
    }));

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = new StreamCodec<>()
    {
        @Override
        public @NotNull FluidStack decode(@NotNull RegistryFriendlyByteBuf buf)
        {
            int amt = buf.readVarInt();
            if (amt <= 0)
            {
                return EMPTY;
            }
            FluidVariant variant = FluidVariant.PACKET_CODEC.decode(buf);
            if (variant.isBlank())
            {
                return EMPTY;
            }
            return new FluidStack(variant.getFluid(), amt, variant.getComponentsPatch());
        }

        @Override
        public void encode(@NotNull RegistryFriendlyByteBuf buf, @NotNull FluidStack stack)
        {
            if (stack.isEmpty())
            {
                buf.writeVarInt(0);
                return;
            }
            buf.writeVarInt(stack.amount);
            FluidVariant.PACKET_CODEC.encode(buf, stack.toFluidVariant());
        }
    };

    private final Fluid fluid;
    private final DataComponentPatch patch;
    private int amount;

    public FluidStack(Fluid fluid, int amount)
    {
        this(fluid, amount, DataComponentPatch.EMPTY);
    }

    public FluidStack(Supplier<? extends Fluid> fluidSupplier, int amount)
    {
        this(fluidSupplier == null ? Fluids.EMPTY : fluidSupplier.get(), amount, DataComponentPatch.EMPTY);
    }

    public FluidStack(Holder<Fluid> fluidHolder, int amount)
    {
        this(fluidHolder.value(), amount, DataComponentPatch.EMPTY);
    }

    public FluidStack(Holder<Fluid> fluidHolder, int amount, DataComponentPatch patch)
    {
        this(fluidHolder.value(), amount, patch);
    }

    public FluidStack(Fluid fluid, int amount, DataComponentPatch patch)
    {
        this.fluid = fluid == null ? Fluids.EMPTY : fluid;
        this.patch = patch == null ? DataComponentPatch.EMPTY : patch;
        this.amount = this.fluid == Fluids.EMPTY ? 0 : Math.max(0, amount);
    }

    public static FluidStack fromVariant(FluidVariant variant, long droplets)
    {
        if (variant == null || variant.isBlank() || droplets < DROPLETS_PER_MB)
        {
            return EMPTY;
        }
        long mb = droplets / DROPLETS_PER_MB;
        int clamped = (int) Math.min(Integer.MAX_VALUE, mb);
        return new FluidStack(variant.getFluid(), clamped, variant.getComponentsPatch());
    }

    public static FluidStack fromVariantMb(FluidVariant variant, int mb)
    {
        if (variant == null || variant.isBlank() || mb <= 0)
        {
            return EMPTY;
        }
        return new FluidStack(variant.getFluid(), mb, variant.getComponentsPatch());
    }

    public static FluidStack fromFluidVariant(FluidVariant variant, int mb)
    {
        return fromVariantMb(variant, mb);
    }

    public static long mbToDroplets(long mb)
    {
        if (mb <= 0) return 0L;
        if (mb > Long.MAX_VALUE / DROPLETS_PER_MB) return Long.MAX_VALUE;
        return mb * DROPLETS_PER_MB;
    }

    public static long dropletsToMb(long droplets)
    {
        return droplets <= 0 ? 0L : droplets / DROPLETS_PER_MB;
    }

    public Fluid getFluid()
    {
        return isEmpty() ? Fluids.EMPTY : fluid;
    }

    public Holder<Fluid> getFluidHolder()
    {
        return BuiltInRegistries.FLUID.wrapAsHolder(getFluid());
    }

    public DataComponentPatch getComponentsPatch()
    {
        return isEmpty() ? DataComponentPatch.EMPTY : patch;
    }

    public int getAmount()
    {
        return isEmpty() ? 0 : amount;
    }

    public void setAmount(int amount)
    {
        if (this == EMPTY || this.fluid == Fluids.EMPTY)
        {
            return;
        }
        this.amount = Math.max(0, amount);
    }

    public void grow(int amount)
    {
        setAmount(this.amount + amount);
    }

    public void shrink(int amount)
    {
        setAmount(this.amount - amount);
    }

    public boolean isEmpty()
    {
        return this == EMPTY || this.fluid == Fluids.EMPTY || this.amount <= 0;
    }

    public FluidStack copy()
    {
        return isEmpty() ? EMPTY : new FluidStack(this.fluid, this.amount, this.patch);
    }

    public FluidStack copyWithAmount(int amount)
    {
        if (this.fluid == Fluids.EMPTY || amount <= 0)
        {
            return EMPTY;
        }
        return new FluidStack(this.fluid, amount, this.patch);
    }

    public FluidVariant toFluidVariant()
    {
        if (this.fluid == Fluids.EMPTY)
        {
            return FluidVariant.blank();
        }
        return FluidVariant.of(this.fluid, this.patch);
    }

    public Component getHoverName()
    {
        if (this.fluid == Fluids.EMPTY)
        {
            return Component.empty();
        }
        return FluidVariantAttributes.getName(toFluidVariant());
    }

    public static boolean isSameFluidSameComponents(FluidStack a, FluidStack b)
    {
        if (a == b) return true;
        if (a == null || b == null) return false;
        if (a.isEmpty() && b.isEmpty()) return true;
        if (a.isEmpty() || b.isEmpty()) return false;
        return a.fluid == b.fluid && Objects.equals(a.patch, b.patch);
    }

    @Override
    public boolean equals(Object obj)
    {
        if (this == obj) return true;
        if (!(obj instanceof FluidStack other)) return false;
        if (this.isEmpty() && other.isEmpty()) return true;
        return this.amount == other.amount && this.fluid == other.fluid && Objects.equals(this.patch, other.patch);
    }

    @Override
    public int hashCode()
    {
        return isEmpty() ? 0 : Objects.hash(fluid, amount, patch);
    }
}
