package com.wintercogs.beyonddimensions.integration.module.jade;

import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;
import snownee.jade.api.ui.Element;

/**
 * Jade 26.1 提示里的一种资源：图标与数量均由资源自身渲染器绘制，与存储界面格子保持一致。
 */
final class ResourceElement extends Element
{
    private final KeyAmount stack;
    private final boolean small;

    private ResourceElement(KeyAmount stack, boolean small)
    {
        this.stack = stack;
        this.small = small;
        this.width = small ? 10 : 18;
        this.height = small ? 9 : 18;
    }

    static Element of(KeyAmount stack)
    {
        return new ResourceElement(stack, false);
    }

    static Element small(KeyAmount stack)
    {
        return new ResourceElement(stack, true).offset(0, -1).narration((Component) null);
    }

    static String amountText(KeyAmount stack)
    {
        return stack.key().getRender().getCountText(stack.amount());
    }

    static Component name(IStackKey<?> key)
    {
        if (key instanceof ItemStackKey itemKey)
            return itemKey.getReadOnlyStack().getHoverName();
        return key.getRender().getDisplayName(key);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gui, int mouseX, int mouseY, float partialTick)
    {
        IStackKey<?> key = stack.key();
        Matrix3x2fStack pose = gui.pose();
        pose.pushMatrix();
        pose.translate(getX() + 1, getY() + 1);
        if (small)
            pose.scale(0.5F, 0.5F);
        key.getRender().render(gui, key, 0, 0);
        if (!small && stack.amount() != 1)
            key.getRender().renderAmount(gui, stack.amount(), 0, 0);
        pose.popMatrix();
    }

    @Override
    public Component getNarration()
    {
        return Component.literal("%s %s".formatted(stack.amount(), name(stack.key()).getString()));
    }
}
