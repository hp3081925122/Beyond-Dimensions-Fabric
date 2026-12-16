package com.wintercogs.beyonddimensions.integration;

import java.util.List;

/**
 * 显式声明本模组在 Fabric 1.21.1 支持的动态反射联动模块清单（避免类未加载时触发 NoClassDefFoundError）。
 */
public final class ModuleRegistry
{
    public record ModuleEntry(String modId, String className)
    {
    }

    public static final List<ModuleEntry> COMMON_MODULES = List.of(
            new ModuleEntry(OtherModIds.REFINED_STORAGE, "com.wintercogs.beyonddimensions.integration.module.rs.RSModule"),
            new ModuleEntry(OtherModIds.TRINKETS, "com.wintercogs.beyonddimensions.integration.module.trinkets.TrinketsModule"),
            new ModuleEntry(OtherModIds.ACCESSORIES, "com.wintercogs.beyonddimensions.integration.module.accessories.AccessoriesModule")
    );

    public static final List<ModuleEntry> CLIENT_MODULES = List.of(
            new ModuleEntry(OtherModIds.POLYMORPH, "com.wintercogs.beyonddimensions.integration.module.polymorph.PolymorphClientModule")
    );

    private ModuleRegistry()
    {
    }
}
