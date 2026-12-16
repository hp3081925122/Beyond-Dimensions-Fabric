package com.wintercogs.beyonddimensions.api.storage.key;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wintercogs.beyonddimensions.util.StringFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/** StackKey 渲染接口（Fabric 1.20.1）。 */
public interface IStackRender
{
    @Environment(EnvType.CLIENT)
    void render(GuiGraphics gui, IStackKey<?> key, int x, int y);

    @Environment(EnvType.CLIENT)
    default void renderAmount(GuiGraphics gui, long amount, int x, int y)
    {
        String text = getCountText(amount);
        if (text.isEmpty())
            return;
        Font font = Minecraft.getInstance().font;
        float scale = 2f / 3f;
        PoseStack pose = gui.pose();
        pose.pushPose();
        pose.translate(x + 16 - font.width(text) * scale, y + 16 - 8 * scale, 200);
        pose.scale(scale, scale, 1);
        gui.drawString(font, text, 0, 0, 0xFFFFFF, true);
        pose.popPose();
    }

    default String getCountText(long count)
    {
        return count < 0 ? "" : StringFormat.formatCompact(count);
    }

    Component getDisplayName(IStackKey<?> key);

    List<Component> getTooltipLines(IStackKey<?> key, long amount, @Nullable Player player, TooltipFlag tooltipFlag);

    Optional<TooltipComponent> getTooltipImage(IStackKey<?> key);

    @Environment(EnvType.CLIENT)
    void renderTooltip(GuiGraphics gui, Font font, IStackKey<?> key, long amount, int mouseX, int mouseY);
}
