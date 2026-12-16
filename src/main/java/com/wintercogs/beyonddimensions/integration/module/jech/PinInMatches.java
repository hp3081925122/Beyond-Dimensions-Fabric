package com.wintercogs.beyonddimensions.integration.module.jech;

import java.lang.reflect.Method;

/**
 * 通用拼音搜索（JECH）反射兼容适配器，避免在 26.1.2 编译期硬依赖 JECH。
 */
public class PinInMatches
{
    private static volatile boolean resolved = false;
    private static Method containsMethod;

    public static boolean contains(String str, String other)
    {
        if (!resolved)
        {
            synchronized (PinInMatches.class)
            {
                if (!resolved)
                {
                    try
                    {
                        Class<?> matchClass = Class.forName("me.towdium.jecharacters.utils.Match");
                        containsMethod = matchClass.getMethod("contains", CharSequence.class, CharSequence.class);
                    }
                    catch (Throwable ignored)
                    {
                        try
                        {
                            Class<?> matchClass = Class.forName("me.towdium.jecharacters.utils.Match");
                            containsMethod = matchClass.getMethod("contains", String.class, String.class);
                        }
                        catch (Throwable ignored2)
                        {
                            containsMethod = null;
                        }
                    }
                    resolved = true;
                }
            }
        }
        if (containsMethod != null)
        {
            try
            {
                Object res = containsMethod.invoke(null, str, other);
                if (res instanceof Boolean b)
                {
                    return b;
                }
            }
            catch (Throwable ignored)
            {
            }
        }
        return str != null && other != null && str.toLowerCase().contains(other.toLowerCase());
    }
}
