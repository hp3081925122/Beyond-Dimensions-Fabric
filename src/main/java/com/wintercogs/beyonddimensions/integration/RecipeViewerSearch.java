package com.wintercogs.beyonddimensions.integration;

import com.wintercogs.beyonddimensions.integration.module.jei.JeiSearchText;
import org.jetbrains.annotations.Nullable;

/**
 * 与已安装的配方查看器（JEI）同步搜索文字，未安装时不会加载对应的类。
 */
public final class RecipeViewerSearch
{
    private static final int MAX_LENGTH = 128;

    private RecipeViewerSearch()
    {
    }

    public static @Nullable String get()
    {
        if (ModPresence.isLoaded(OtherModIds.JEI))
        {
            return JeiSearchText.get();
        }
        return null;
    }

    public static void set(String text)
    {
        String fitted = text.substring(0, Math.min(text.length(), MAX_LENGTH));
        if (ModPresence.isLoaded(OtherModIds.JEI))
        {
            JeiSearchText.set(fitted);
        }
    }
}
