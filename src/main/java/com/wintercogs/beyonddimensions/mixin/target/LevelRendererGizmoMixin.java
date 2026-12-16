package com.wintercogs.beyonddimensions.mixin.target;

import com.wintercogs.beyonddimensions.client.event.listener.ConfigCardListener;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.gizmos.Gizmos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 在原版每帧开启 Gizmos 收集作用域后，追加配置卡相连机器的 3D 线框高亮。 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererGizmoMixin
{
    @Inject(method = "collectPerFrameGizmos", at = @At("RETURN"))
    private void beyonddimensions$collectConfigCardGizmos(CallbackInfoReturnable<Gizmos.TemporaryCollection> cir)
    {
        ConfigCardListener.onCollectGizmos();
    }
}
