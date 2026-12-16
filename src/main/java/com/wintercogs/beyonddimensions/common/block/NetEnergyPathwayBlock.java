package com.wintercogs.beyonddimensions.common.block;

import com.wintercogs.beyonddimensions.common.block.entity.NetEnergyPathwayBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import com.wintercogs.beyonddimensions.fabric.BDMenuHelper;
import org.jetbrains.annotations.Nullable;

public class NetEnergyPathwayBlock extends SidedMachineBlock
{

    public NetEnergyPathwayBlock(Properties properties)
    {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        return new NetEnergyPathwayBlockEntity(blockPos, blockState);
    }

    @Override
    protected InteractionResult useWithoutWrench(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult)
    {
        super.useWithoutWrench(state, level, pos, player, hand, hitResult);
        if (!level.isClientSide() && !player.isShiftKeyDown())
        {
            BDMenuHelper.openMenu(player, (NetEnergyPathwayBlockEntity) level.getBlockEntity(pos), pos);
        }
        return InteractionResult.SUCCESS;
    }
}