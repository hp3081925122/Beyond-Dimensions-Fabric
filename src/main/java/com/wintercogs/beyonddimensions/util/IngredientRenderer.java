package com.wintercogs.beyonddimensions.util;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

/**
 * 基于 Minecraft 26.1.2 GuiGraphicsExtractor 的通用平铺精灵渲染器（用于流体等资源图标绘制）。
 */
public class IngredientRenderer
{
    private static final int TEXTURE_SIZE = 16;

    // 仅用于新生魔艺的魔源渲染
    public static final Material ARS_SOURCE = new Material(Identifier.fromNamespaceAndPath("ars_nouveau", "block/mana_still"));
    // 仅用于植物魔法的魔力渲染
    public static final Material BOTANIA_MANA = new Material(Identifier.fromNamespaceAndPath("botania", "block/mana_water"));

    public static void drawTiledSprite(
            GuiGraphicsExtractor guiGraphics,
            final int tiledWidth,
            final int tiledHeight,
            int color,
            long scaledAmount,
            TextureAtlasSprite sprite,
            int posX,
            int posY
    )
    {
        if (sprite == null || tiledWidth <= 0 || tiledHeight <= 0 || scaledAmount <= 0)
        {
            return;
        }
        int argb = (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
        final int xTileCount = tiledWidth / TEXTURE_SIZE;
        final int xRemainder = tiledWidth - (xTileCount * TEXTURE_SIZE);
        final long yTileCount = scaledAmount / TEXTURE_SIZE;
        final long yRemainder = scaledAmount - (yTileCount * TEXTURE_SIZE);
        final int yStart = tiledHeight + posY;

        for (int xTile = 0; xTile <= xTileCount; xTile++)
        {
            for (int yTile = 0; yTile <= yTileCount; yTile++)
            {
                int width = (xTile == xTileCount) ? xRemainder : TEXTURE_SIZE;
                int height = (int) ((yTile == yTileCount) ? yRemainder : TEXTURE_SIZE);
                int x = posX + (xTile * TEXTURE_SIZE);
                int y = yStart - ((yTile + 1) * TEXTURE_SIZE);
                if (width > 0 && height > 0)
                {
                    int maskTop = TEXTURE_SIZE - height;
                    guiGraphics.enableScissor(x, y + maskTop, x + width, y + TEXTURE_SIZE);
                    guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, TEXTURE_SIZE, TEXTURE_SIZE, argb);
                    guiGraphics.disableScissor();
                }
            }
        }
    }
}
