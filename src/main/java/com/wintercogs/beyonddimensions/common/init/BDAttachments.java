package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.menu.workbench.PlayerWorkbenches;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;

/**
 * Fabric 实体数据附件注册：保存玩家工作台暂存物品与偏好，死亡后保留
 */
@SuppressWarnings("UnstableApiUsage")
public class BDAttachments
{
    public static final AttachmentType<PlayerWorkbenches> WORKBENCHES = AttachmentRegistry.<PlayerWorkbenches>builder()
            .initializer(PlayerWorkbenches::new)
            .persistent(PlayerWorkbenches.CODEC)
            .copyOnDeath()
            .buildAndRegister(ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, "crafting_grid"));

    public static void register()
    {
        // 触发静态初始化完成附件注册
    }
}
