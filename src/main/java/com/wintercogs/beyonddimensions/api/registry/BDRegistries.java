package com.wintercogs.beyonddimensions.api.registry;

import com.mojang.serialization.Lifecycle;
import com.wintercogs.beyonddimensions.api.dimensionnet.data.NetDataType;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.machine.MachineSetting;
import com.wintercogs.beyonddimensions.api.machine.MachineType;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * BD 提供给附属的自定义注册表（Fabric 原生注册表构建）
 */
public final class BDRegistries
{
    public static final ResourceKey<Registry<NetDataType<?>>> NET_DATA_TYPE_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, "net_data_type"));

    public static final Registry<NetDataType<?>> NET_DATA_TYPES =
            FabricRegistryBuilder.from(new MappedRegistry<>(NET_DATA_TYPE_KEY, Lifecycle.stable())).buildAndRegister();

    public static final ResourceKey<Registry<MachineSetting<?>>> MACHINE_SETTING_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, "machine_setting"));

    public static final Registry<MachineSetting<?>> MACHINE_SETTINGS =
            FabricRegistryBuilder.from(new MappedRegistry<>(MACHINE_SETTING_KEY, Lifecycle.stable())).buildAndRegister();

    public static final ResourceKey<Registry<MachineType>> MACHINE_TYPE_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, "machine_type"));

    public static final Registry<MachineType> MACHINE_TYPES =
            FabricRegistryBuilder.from(new MappedRegistry<>(MACHINE_TYPE_KEY, Lifecycle.stable())).buildAndRegister();

    private BDRegistries()
    {
    }

    public static void init()
    {
        // 静态字段初始化即完成三张自定义注册表注册
    }
}
