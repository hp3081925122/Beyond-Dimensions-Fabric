package com.wintercogs.beyonddimensions.mixin.target;

import com.wintercogs.beyonddimensions.common.block.entity.NetedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 将 NetedBlockEntity 经由区块包或 ClientboundBlockEntityDataPacket 下发的轻量同步数据
 * 精确路由到 handleClientSync，避免在客户端误触服务端完整存档反序列化逻辑。
 */
@Mixin(BlockEntity.class)
public abstract class BlockEntityClientSyncMixin
{
    @Inject(method = "loadWithComponents", at = @At("HEAD"), cancellable = true)
    private void beyonddimensions$routeClientSync(ValueInput input, CallbackInfo ci)
    {
        if ((Object) this instanceof NetedBlockEntity neted
                && input != null
                && input.getBooleanOr(NetedBlockEntity.CLIENT_SYNC_MARKER, false)
                && input instanceof TagValueInput tagInput)
        {
            neted.handleClientSync(tagInput.input, tagInput.lookup());
            ci.cancel();
        }
    }
}
