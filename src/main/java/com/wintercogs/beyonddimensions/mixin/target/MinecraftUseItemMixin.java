package com.wintercogs.beyonddimensions.mixin.target;

import com.wintercogs.beyonddimensions.client.event.listener.ConfigCardListener;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 拦截机器配置卡右键操作，避免触发原版打开机器界面并保持与 NeoForge 一致的复制/粘贴手势。 */
@Mixin(Minecraft.class)
public abstract class MinecraftUseItemMixin
{
    @Shadow
    private int rightClickDelay;

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void beyonddimensions$onStartUseItem(CallbackInfo ci)
    {
        Minecraft self = (Minecraft) (Object) this;
        if (self.gameMode == null || self.gameMode.isDestroying())
        {
            return;
        }
        if (ConfigCardListener.onUseMainHand(self))
        {
            this.rightClickDelay = 4;
            ci.cancel();
        }
    }
}
