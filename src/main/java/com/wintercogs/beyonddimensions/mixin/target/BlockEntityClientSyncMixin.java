package com.wintercogs.beyonddimensions.mixin.target;

import com.wintercogs.beyonddimensions.common.block.entity.NetedBlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 将 NetedBlockEntity 经由区块包或 ClientboundBlockEntityDataPacket 下发的轻量同步数据
 * 精确路由到 loadClientData，避免在客户端误触服务端完整存档反序列化逻辑。
 */
@Mixin(BlockEntity.class)
public abstract class BlockEntityClientSyncMixin
{
    @Inject(method = "loadWithComponents", at = @At("HEAD"), cancellable = true)
    private void beyonddimensions$routeClientSync(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci)
    {
        if ((Object) this instanceof NetedBlockEntity neted && tag != null && tag.getBoolean(NetedBlockEntity.CLIENT_SYNC_MARKER))
        {
            neted.handleClientSync(tag, registries);
            ci.cancel();
        }
    }
}
