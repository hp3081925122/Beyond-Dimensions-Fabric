package com.wintercogs.beyonddimensions.mixin.target;

import com.wintercogs.beyonddimensions.common.block.entity.NetedBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.20.1 客户端同步基类兜底分流：
 * NetedBlockEntity.load 已设为 final 模板入口并优先拦截 CLIENT_SYNC_MARKER 路由至 handleClientSync，
 * 此处保留基类 BlockEntity.load 头部检查作为兜底保护，防止直接调用超类 load 时误触服务端逻辑。
 */
@Mixin(BlockEntity.class)
public abstract class BlockEntityClientSyncMixin
{
    @Inject(method = "load", at = @At("HEAD"), cancellable = true)
    private void beyonddimensions$routeClientSync(CompoundTag tag, CallbackInfo ci)
    {
        if ((Object) this instanceof NetedBlockEntity neted && tag != null && tag.getBoolean(NetedBlockEntity.CLIENT_SYNC_MARKER))
        {
            neted.handleClientSync(tag);
            ci.cancel();
        }
    }
}
