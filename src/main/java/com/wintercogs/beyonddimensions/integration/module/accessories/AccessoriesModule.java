package com.wintercogs.beyonddimensions.integration.module.accessories;

import com.wintercogs.beyonddimensions.common.init.BDItems;
import com.wintercogs.beyonddimensions.integration.AccessorySlotHelper;
import com.wintercogs.beyonddimensions.integration.IIntegrationModule;
import com.wintercogs.beyonddimensions.integration.OtherModIds;
import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.slot.SlotEntryReference;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * Accessories 饰品栏联动模块：
 * 1. 向 AccessorySlotHelper 注册饰品槽检索能力；
 * 2. 为便携终端、磁铁、喂食器、补货器与经验交换棒注册 Accessory 每 tick 逻辑。
 */
public class AccessoriesModule implements IIntegrationModule
{
    @Override
    public String modId()
    {
        return OtherModIds.ACCESSORIES;
    }

    @Override
    public void onBootstrap()
    {
        AccessorySlotHelper.registerProvider(new AccessorySlotHelper.Provider()
        {
            @Override
            public @Nullable ItemStack findFirst(Player player, Predicate<ItemStack> predicate)
            {
                return AccessoriesCapability.getOptionally(player)
                        .map(cap -> {
                            SlotEntryReference ref = cap.getFirstEquipped(predicate);
                            return ref != null ? ref.stack() : null;
                        })
                        .orElse(null);
            }

            @Override
            public void collectAll(Player player, Predicate<ItemStack> predicate, List<ItemStack> out)
            {
                AccessoriesCapability.getOptionally(player).ifPresent(cap -> {
                    for (SlotEntryReference ref : cap.getEquipped(predicate))
                    {
                        ItemStack stack = ref.stack();
                        if (stack != null && !stack.isEmpty())
                        {
                            out.add(stack);
                        }
                    }
                });
            }
        });
    }

    @Override
    public void onCommonSetup()
    {
        Accessory tickableAccessory = new Accessory()
        {
            @Override
            public void tick(ItemStack stack, SlotReference reference)
            {
                LivingEntity entity = reference.entity();
                if (entity != null && !entity.level().isClientSide())
                {
                    stack.inventoryTick(entity.level(), entity, reference.slot(), false);
                }
            }
        };

        registerAccessory(BDItems.NET_TERMINAL_ITEM.get(), tickableAccessory);
        registerAccessory(BDItems.NET_MAGNET_ITEM.get(), tickableAccessory);
        registerAccessory(BDItems.NET_FEEDER_ITEM.get(), tickableAccessory);
        registerAccessory(BDItems.NET_RESTOCKER_ITEM.get(), tickableAccessory);
        registerAccessory(BDItems.XP_EXCHANGE_ITEM.get(), tickableAccessory);
    }

    private static void registerAccessory(Item item, Accessory accessory)
    {
        AccessoriesAPI.registerAccessory(item, accessory);
    }
}
