package com.wintercogs.beyonddimensions.common.init;

import com.wintercogs.beyonddimensions.api.dimensionnet.data.NetDataType;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.registry.BDRegistries;
import com.wintercogs.beyonddimensions.common.menu.state.EnergyHistory;
import com.wintercogs.beyonddimensions.fabric.BDHolder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/**
 * BD 自己挂在维度网络上的数据，由 {@link BDNetTasks} 的每刻任务推进
 */
public final class BDNetDataTypes
{
    public static final BDHolder<NetDataType<EnergyHistory>> ENERGY_HISTORY = register("energy_history",
            NetDataType.builder(EnergyHistory::new).merge((kept, absorbed) -> kept).build());

    private BDNetDataTypes()
    {
    }

    private static <T> BDHolder<NetDataType<T>> register(String name, NetDataType<T> type)
    {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BDConstants.MODID, name);
        Registry.register(BDRegistries.NET_DATA_TYPES, id, type);
        return new BDHolder<>(id, type);
    }

    public static void register()
    {
        // 触发静态初始化
    }
}
