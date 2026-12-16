package com.wintercogs.beyonddimensions.common.fluid;

import com.wintercogs.beyonddimensions.common.init.BDFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.NotNull;

/**
 * 经验流体（原版 FlowingFluid 实现，完整保留原版坡度、流速、不可无限繁殖与桶/方块联动）。
 */
public abstract class XpFluid extends FlowingFluid
{
    // 在 BDFluids 静态初始化完成前缓存源/流动实例，避免 LiquidBlock 构造触发循环初始化 NPE
    private static volatile FlowingFluid sourceInstance;
    private static volatile FlowingFluid flowingInstance;

    @Override
    public @NotNull Fluid getFlowing()
    {
        return BDFluids.XP_FLUID != null ? BDFluids.XP_FLUID.flowing().get() : flowingInstance;
    }

    @Override
    public @NotNull Fluid getSource()
    {
        return BDFluids.XP_FLUID != null ? BDFluids.XP_FLUID.source().get() : sourceInstance;
    }

    @Override
    public @NotNull Item getBucket()
    {
        return BDFluids.XP_FLUID.bucket().get();
    }

    @Override
    protected boolean canConvertToSource(@NotNull ServerLevel level)
    {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(@NotNull LevelAccessor level, @NotNull BlockPos pos, @NotNull BlockState state)
    {
        BlockEntity be = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, be);
    }

    @Override
    protected int getSlopeFindDistance(@NotNull LevelReader level)
    {
        return 4;
    }

    @Override
    protected int getDropOff(@NotNull LevelReader level)
    {
        return 2;
    }

    @Override
    protected boolean canBeReplacedWith(@NotNull FluidState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull Fluid fluid, @NotNull Direction direction)
    {
        return false;
    }

    @Override
    public int getTickDelay(@NotNull LevelReader level)
    {
        return 15;
    }

    @Override
    protected float getExplosionResistance()
    {
        return 100.0F;
    }

    @Override
    protected @NotNull BlockState createLegacyBlock(@NotNull FluidState state)
    {
        return BDFluids.XP_FLUID.block().get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }

    @Override
    public boolean isSame(@NotNull Fluid fluid)
    {
        return fluid == getSource() || fluid == getFlowing();
    }

    public static class Source extends XpFluid
    {
        public Source()
        {
            sourceInstance = this;
        }

        @Override
        public int getAmount(@NotNull FluidState state)
        {
            return 8;
        }

        @Override
        public boolean isSource(@NotNull FluidState state)
        {
            return true;
        }
    }

    public static class Flowing extends XpFluid
    {
        public Flowing()
        {
            flowingInstance = this;
        }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder)
        {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(@NotNull FluidState state)
        {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(@NotNull FluidState state)
        {
            return false;
        }
    }
}
