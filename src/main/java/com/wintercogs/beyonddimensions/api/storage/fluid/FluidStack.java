package com.wintercogs.beyonddimensions.api.storage.fluid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Fabric 1.20.1 轻量流体堆叠对象（内部单位统一为 mB，1 桶 = 1000 mB；
 * 与 Fabric Transfer API 的 Droplets 换算比例为 1 mB = 81 Droplets）。
 */
public final class FluidStack
{
    public static final int BUCKET_VOLUME = 1000;
    public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / BUCKET_VOLUME; // 81L

    public static final FluidStack EMPTY = new FluidStack(Fluids.EMPTY, 0, null);

    public static final Codec<FluidStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("FluidName").forGetter(FluidStack::getFluid),
            Codec.INT.optionalFieldOf("Amount", 0).forGetter(FluidStack::getAmount),
            CompoundTag.CODEC.optionalFieldOf("Tag").forGetter(s -> Optional.ofNullable(s.tag))
    ).apply(instance, (fluid, amount, tag) -> new FluidStack(fluid, amount, tag.orElse(null))));

    private final Fluid fluid;
    private int amount;
    private @Nullable CompoundTag tag;

    public FluidStack(Fluid fluid, int amount)
    {
        this(fluid, amount, null);
    }

    public FluidStack(Supplier<? extends Fluid> fluidSupplier, int amount)
    {
        this(fluidSupplier == null ? Fluids.EMPTY : fluidSupplier.get(), amount, null);
    }

    public FluidStack(Fluid fluid, int amount, @Nullable CompoundTag nbt)
    {
        this.fluid = fluid == null ? Fluids.EMPTY : fluid;
        this.amount = this.fluid == Fluids.EMPTY ? 0 : Math.max(0, amount);
        this.tag = (nbt == null || nbt.isEmpty()) ? null : nbt.copy();
    }

    public FluidStack(FluidStack stack, int amount)
    {
        this(stack == null ? Fluids.EMPTY : stack.getFluid(), amount, stack == null ? null : stack.tag);
    }

    public static FluidStack fromVariant(FluidVariant variant, long droplets)
    {
        if (variant == null || variant.isBlank() || droplets < DROPLETS_PER_MB)
        {
            return EMPTY;
        }
        long mb = droplets / DROPLETS_PER_MB;
        int clamped = (int) Math.min(Integer.MAX_VALUE, mb);
        return new FluidStack(variant.getFluid(), clamped, variant.getNbt());
    }

    public static FluidStack fromVariantMb(FluidVariant variant, int mb)
    {
        if (variant == null || variant.isBlank() || mb <= 0)
        {
            return EMPTY;
        }
        return new FluidStack(variant.getFluid(), mb, variant.getNbt());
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

    public Fluid getRawFluid()
    {
        return fluid;
    }

    public int getAmount()
    {
        return isEmpty() ? 0 : amount;
    }

    public void setAmount(int amount)
    {
        if (this == EMPTY || this.fluid == Fluids.EMPTY) return;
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

    public boolean hasTag()
    {
        return tag != null && !tag.isEmpty();
    }

    public @Nullable CompoundTag getTag()
    {
        return tag;
    }

    public CompoundTag getOrCreateTag()
    {
        if (tag == null)
        {
            tag = new CompoundTag();
        }
        return tag;
    }

    public void setTag(@Nullable CompoundTag tag)
    {
        this.tag = (tag == null || tag.isEmpty()) ? null : tag;
    }

    public FluidStack copy()
    {
        return isEmpty() ? EMPTY : new FluidStack(this.fluid, this.amount, this.tag);
    }

    public FluidStack copyWithAmount(int amount)
    {
        if (this.fluid == Fluids.EMPTY || amount <= 0) return EMPTY;
        return new FluidStack(this.fluid, amount, this.tag);
    }

    public FluidVariant toFluidVariant()
    {
        if (this.fluid == Fluids.EMPTY) return FluidVariant.blank();
        return FluidVariant.of(this.fluid, this.tag);
    }

    public Component getDisplayName()
    {
        if (this.fluid == Fluids.EMPTY) return Component.empty();
        return FluidVariantAttributes.getName(toFluidVariant());
    }

    public Component getHoverName()
    {
        return getDisplayName();
    }

    public CompoundTag writeToNBT(CompoundTag nbt)
    {
        ResourceLocation key = BuiltInRegistries.FLUID.getKey(getFluid());
        nbt.putString("FluidName", key.toString());
        nbt.putInt("Amount", getAmount());
        if (hasTag())
        {
            nbt.put("Tag", tag.copy());
        }
        return nbt;
    }

    public static FluidStack loadFluidStackFromNBT(@Nullable CompoundTag nbt)
    {
        if (nbt == null) return EMPTY;
        if (!nbt.contains("FluidName", CompoundTag.TAG_STRING)) return EMPTY;
        ResourceLocation fluidName = ResourceLocation.tryParse(nbt.getString("FluidName"));
        if (fluidName == null) return EMPTY;
        Fluid fluid = BuiltInRegistries.FLUID.get(fluidName);
        if (fluid == Fluids.EMPTY) return EMPTY;
        int amt = nbt.getInt("Amount");
        CompoundTag tag = nbt.contains("Tag", CompoundTag.TAG_COMPOUND) ? nbt.getCompound("Tag") : null;
        return new FluidStack(fluid, amt, tag);
    }

    public void writeToPacket(FriendlyByteBuf buf)
    {
        if (isEmpty())
        {
            buf.writeBoolean(false);
            return;
        }
        buf.writeBoolean(true);
        buf.writeVarInt(BuiltInRegistries.FLUID.getId(this.fluid));
        buf.writeVarInt(this.amount);
        buf.writeNbt(this.tag);
    }

    public static FluidStack readFromPacket(FriendlyByteBuf buf)
    {
        if (!buf.readBoolean()) return EMPTY;
        Fluid fluid = BuiltInRegistries.FLUID.byId(buf.readVarInt());
        int amt = buf.readVarInt();
        CompoundTag tag = buf.readNbt();
        if (fluid == Fluids.EMPTY || amt <= 0) return EMPTY;
        return new FluidStack(fluid, amt, tag);
    }

    public boolean isFluidEqual(FluidStack other)
    {
        if (other == null) return false;
        return getFluid() == other.getFluid() && isFluidStackTagEqual(other);
    }

    public boolean isFluidStackIdentical(FluidStack other)
    {
        return isFluidEqual(other) && getAmount() == other.getAmount();
    }

    public boolean isFluidStackTagEqual(FluidStack other)
    {
        return Objects.equals(this.tag, other.tag);
    }

    @Override
    public boolean equals(Object obj)
    {
        if (this == obj) return true;
        if (!(obj instanceof FluidStack other)) return false;
        return isFluidStackIdentical(other);
    }

    @Override
    public int hashCode()
    {
        return isEmpty() ? 0 : Objects.hash(fluid, amount, tag);
    }
}
