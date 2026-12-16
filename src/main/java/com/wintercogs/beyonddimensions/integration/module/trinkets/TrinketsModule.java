package com.wintercogs.beyonddimensions.integration.module.trinkets;

import com.wintercogs.beyonddimensions.common.init.BDItems;
import com.wintercogs.beyonddimensions.integration.AccessorySlotHelper;
import com.wintercogs.beyonddimensions.integration.IIntegrationModule;
import com.wintercogs.beyonddimensions.integration.OtherModIds;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * Trinkets 饰品栏联动模块：
 * 1. 向 AccessorySlotHelper 注册饰品槽检索能力（支持快捷键打开便携终端/磁铁与开关磁铁）；
 * 2. 为便携终端、磁铁、喂食器、补货器与经验交换棒注册 Trinket 每 tick 逻辑。
 */
public class TrinketsModule implements IIntegrationModule
{
    @Override
    public String modId()
    {
        return OtherModIds.TRINKETS;
    }

    @Override
    public void onBootstrap()
    {
        AccessorySlotHelper.registerProvider(new AccessorySlotHelper.Provider()
        {
            @Override
            public @Nullable ItemStack findFirst(Player player, Predicate<ItemStack> predicate)
            {
                return TrinketsApi.getTrinketComponent(player)
                        .map(comp -> {
                            List<Tuple<SlotReference, ItemStack>> list = comp.getEquipped(predicate);
                            return list.isEmpty() ? null : list.getFirst().getB();
                        })
                        .orElse(null);
            }

            @Override
            public void collectAll(Player player, Predicate<ItemStack> predicate, List<ItemStack> out)
            {
                TrinketsApi.getTrinketComponent(player).ifPresent(comp -> {
                    for (Tuple<SlotReference, ItemStack> entry : comp.getEquipped(predicate))
                    {
                        ItemStack stack = entry.getB();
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
        Trinket tickableTrinket = new Trinket()
        {
            @Override
            public void tick(ItemStack stack, SlotReference slot, LivingEntity entity)
            {
                if (entity != null && !entity.level().isClientSide())
                {
                    stack.inventoryTick(entity.level(), entity, slot.index(), false);
                }
            }
        };

        registerTrinket(BDItems.NET_TERMINAL_ITEM.get(), tickableTrinket);
        registerTrinket(BDItems.NET_MAGNET_ITEM.get(), tickableTrinket);
        registerTrinket(BDItems.NET_FEEDER_ITEM.get(), tickableTrinket);
        registerTrinket(BDItems.NET_RESTOCKER_ITEM.get(), tickableTrinket);
        registerTrinket(BDItems.XP_EXCHANGE_ITEM.get(), tickableTrinket);
    }

    private static void registerTrinket(Item item, Trinket trinket)
    {
        TrinketsApi.registerTrinket(item, trinket);
    }
}
