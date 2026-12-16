package com.wintercogs.beyonddimensions.mixin.target;

import com.wintercogs.beyonddimensions.api.menu.workbench.PlayerWorkbenches;
import com.wintercogs.beyonddimensions.fabric.PlayerWorkbenchesHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 将 PlayerWorkbenches 持久化到玩家原生 NBT，并在死亡/跨维度复制时配合 ServerPlayerEvents.COPY_FROM 保持一致。 */
@Mixin(Player.class)
public abstract class PlayerWorkbenchesMixin implements PlayerWorkbenchesHolder
{
    @Unique
    private static final String BD_WORKBENCHES_KEY = "beyonddimensions_workbenches";

    @Unique
    private PlayerWorkbenches beyonddimensions$workbenches = new PlayerWorkbenches();

    @Override
    public PlayerWorkbenches beyonddimensions$getWorkbenches()
    {
        if (this.beyonddimensions$workbenches == null)
        {
            this.beyonddimensions$workbenches = new PlayerWorkbenches();
        }
        return this.beyonddimensions$workbenches;
    }

    @Override
    public void beyonddimensions$setWorkbenches(PlayerWorkbenches workbenches)
    {
        this.beyonddimensions$workbenches = workbenches == null ? new PlayerWorkbenches() : workbenches;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void beyonddimensions$saveWorkbenches(CompoundTag compound, CallbackInfo ci)
    {
        if (this.beyonddimensions$workbenches != null)
        {
            compound.put(BD_WORKBENCHES_KEY, this.beyonddimensions$workbenches.serializeNBT());
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void beyonddimensions$loadWorkbenches(CompoundTag compound, CallbackInfo ci)
    {
        if (compound.contains(BD_WORKBENCHES_KEY, CompoundTag.TAG_COMPOUND))
        {
            PlayerWorkbenches wb = new PlayerWorkbenches();
            wb.deserializeNBT(compound.getCompound(BD_WORKBENCHES_KEY));
            this.beyonddimensions$workbenches = wb;
        }
    }
}
