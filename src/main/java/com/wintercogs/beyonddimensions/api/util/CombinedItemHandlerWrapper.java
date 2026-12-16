package com.wintercogs.beyonddimensions.api.util;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;

import java.util.List;

/**
 * 组合多个 Fabric Storage<ItemVariant> 的便捷包装（替代原版 CombinedItemHandlerWrapper）。
 */
public class CombinedItemHandlerWrapper extends CombinedStorage<ItemVariant, Storage<ItemVariant>>
{
    @SafeVarargs
    public CombinedItemHandlerWrapper(Storage<ItemVariant>... storages)
    {
        super(List.of(storages));
    }
}
