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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Supplier;

/** BD 自定义注册表（Fabric 1.20.1），同时提供与上游一致的 getValue/getKey 兼容视图。 */
public final class BDRegistries
{
    public static final ResourceKey<Registry<NetDataType<?>>> NET_DATA_TYPE_KEY =
            ResourceKey.createRegistryKey(new ResourceLocation(BDConstants.MODID, "net_data_type"));

    public static final Registry<NetDataType<?>> NET_DATA_TYPE_REGISTRY =
            FabricRegistryBuilder.from(new MappedRegistry<>(NET_DATA_TYPE_KEY, Lifecycle.stable())).buildAndRegister();

    public static final Supplier<RegistryView<NetDataType<?>>> NET_DATA_TYPES =
            () -> new RegistryView<>(NET_DATA_TYPE_REGISTRY);

    public static final ResourceKey<Registry<MachineSetting<?>>> MACHINE_SETTING_KEY =
            ResourceKey.createRegistryKey(new ResourceLocation(BDConstants.MODID, "machine_setting"));

    public static final Registry<MachineSetting<?>> MACHINE_SETTING_REGISTRY =
            FabricRegistryBuilder.from(new MappedRegistry<>(MACHINE_SETTING_KEY, Lifecycle.stable())).buildAndRegister();

    public static final Supplier<RegistryView<MachineSetting<?>>> MACHINE_SETTINGS =
            () -> new RegistryView<>(MACHINE_SETTING_REGISTRY);

    public static final ResourceKey<Registry<MachineType>> MACHINE_TYPE_KEY =
            ResourceKey.createRegistryKey(new ResourceLocation(BDConstants.MODID, "machine_type"));

    public static final Registry<MachineType> MACHINE_TYPE_REGISTRY =
            FabricRegistryBuilder.from(new MappedRegistry<>(MACHINE_TYPE_KEY, Lifecycle.stable())).buildAndRegister();

    public static final Supplier<RegistryView<MachineType>> MACHINE_TYPES =
            () -> new RegistryView<>(MACHINE_TYPE_REGISTRY);

    private BDRegistries() {}

    public static void register()
    {
        // 触发静态初始化以确保全部自定义注册表在启动期注册完成
    }

    /** 兼容 Forge IForgeRegistry 常用查询签名的轻量只读视图。 */
    public record RegistryView<T>(Registry<T> registry) implements Iterable<T>
    {
        public @Nullable T getValue(@Nullable ResourceLocation id)
        {
            return id == null ? null : registry.get(id);
        }

        public @Nullable T get(@Nullable ResourceLocation id)
        {
            return id == null ? null : registry.get(id);
        }

        public @Nullable ResourceLocation getKey(@Nullable T value)
        {
            return value == null ? null : registry.getKey(value);
        }

        public boolean containsKey(@Nullable ResourceLocation id)
        {
            return id != null && registry.containsKey(id);
        }

        public Set<ResourceLocation> getKeys()
        {
            return registry.keySet();
        }

        public Collection<T> getValues()
        {
            return registry.stream().toList();
        }

        @Override
        public @NotNull Iterator<T> iterator()
        {
            return registry.iterator();
        }
    }
}
