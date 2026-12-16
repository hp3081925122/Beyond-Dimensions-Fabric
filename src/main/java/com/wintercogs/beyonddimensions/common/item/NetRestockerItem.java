package com.wintercogs.beyonddimensions.common.item;

import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.api.machine.MachineType;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.beyonddimensions.common.init.BDDataComponents;
import com.wintercogs.beyonddimensions.common.init.BDMachineSettings;
import com.wintercogs.beyonddimensions.common.init.BDMachineTypes;
import com.wintercogs.beyonddimensions.common.machine.setting.FuzzyMode;
import com.wintercogs.beyonddimensions.common.machine.setting.ReceiveMode;
import com.wintercogs.beyonddimensions.common.menu.NetRestockerMenu;
import com.wintercogs.beyonddimensions.util.BDMath;
import net.minecraft.network.chat.Component;
import com.wintercogs.beyonddimensions.fabric.BDMenuHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.Container;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.npc.InventoryCarrier;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class NetRestockerItem extends BaseMachineItem
{
    public static final int capacity = 41;

    public NetRestockerItem(Properties properties)
    {
        super(properties.stacksTo(1));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand)
    {
        super.use(level, player, usedHand);
        ItemStack itemstack = player.getItemInHand(usedHand);
        if (usedHand != InteractionHand.MAIN_HAND || player.isShiftKeyDown())
        {
            return InteractionResultHolder.fail(itemstack);
        }

        if (!level.isClientSide())
        {
            BDMenuHelper.openMenu(player, new SimpleMenuProvider((containerId, inv, serverPlayer) ->
                            new NetRestockerMenu(containerId, inv, itemstack),
                            Component.translatable("menu.title.beyonddimensions.restocker_menu")),
                    buf -> buf.writeEnum(usedHand));
        }
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }

    @Override
    public void checkComponents(ItemStack stack)
    {
        super.checkComponents(stack);
        ensureSlots(stack, capacity);
    }

    @Override
    public MachineType machineType()
    {
        return BDMachineTypes.NET_RESTOCKER.get();
    }

    @Override
    public boolean shouldWork(ItemStack stack, Level level, Entity holder, int slotId, boolean isSelected)
    {
        return super.shouldWork(stack, level, holder, slotId, isSelected)
                && NetedItem.getNet(stack) != null;
    }

    @Override
    public void workContent(ItemStack stack, Level level, Entity holder, int slotId, boolean isSelected)
    {
        super.workContent(stack, level, holder, slotId, isSelected);

        UnifiedStorage storage = NetedItem.getNet(stack).getUnifiedStorage();
        List<KeyAmount> templates = stack.getOrDefault(BDDataComponents.ISTACK_SLOTS, new ArrayList<>());

        FuzzyMode fuzzyMode = settings(stack).get(BDMachineSettings.FUZZY.get());
        ReceiveMode receiveMode = settings(stack).get(BDMachineSettings.RECEIVE.get());

        if (holder instanceof Player player)
        {
            Inventory inventory = player.getInventory();
            boolean inventoryChanged = false;

            for (int templateSlot = 0; templateSlot < capacity && templateSlot < templates.size(); templateSlot++)
            {
                KeyAmount template = templates.get(templateSlot);

                ItemStack currentStack = getPlayerSlotStack(player, templateSlot);

                if (receiveMode == ReceiveMode.OPEN
                        && !currentStack.isEmpty()
                        && canRecycle(currentStack)
                        && !slotMatchesTemplate(currentStack, template, fuzzyMode))
                {
                    ItemStackKey currentKey = new ItemStackKey(currentStack);
                    KeyAmount remainder = storage.insert(currentKey, currentStack.getCount(), false);
                    int accepted = currentStack.getCount() - BDMath.clampLongToInt(remainder.amount());
                    if (accepted > 0)
                    {
                        currentStack.shrink(accepted);
                        setPlayerSlotStack(player, templateSlot, currentStack.isEmpty() ? ItemStack.EMPTY : currentStack);
                        inventoryChanged = true;
                        currentStack = getPlayerSlotStack(player, templateSlot);
                    }
                }

                if (!(template.key() instanceof ItemStackKey targetKey) || template.isEmpty())
                    continue;

                if (currentStack.isEmpty() && !canPlaceInPlayerTemplateSlot(player, templateSlot, targetKey.getReadOnlyStack()))
                    continue;

                int targetCount = BDMath.clampLongToInt(targetKey.getVanillaMaxStackSize());
                if (targetCount <= 0)
                    continue;

                int missing;
                if (currentStack.isEmpty())
                {
                    missing = targetCount;
                }
                else if (ItemStack.isSameItemSameComponents(currentStack, targetKey.getReadOnlyStack()))
                {
                    missing = targetCount - currentStack.getCount();
                }
                else
                {
                    continue;
                }

                if (missing <= 0)
                    continue;

                ItemStack existing = currentStack;
                int slot = templateSlot;
                // 槽位已有物品时只补同一种，空槽才按模糊匹配挑变体
                KeyAmount moved = storage.extractInto(targetKey, missing, existing.isEmpty() && fuzzyMode == FuzzyMode.ENABLE,
                        offer -> playerSlotAccepts(player, slot, existing, offer),
                        taken -> setPlayerSlotStack(player, slot, ((ItemStackKey) taken.key()).copyStackWithCount(existing.getCount() + taken.amount()))
                                ? 0L : taken.amount());
                if (!moved.isEmpty())
                    inventoryChanged = true;
            }

            if (inventoryChanged)
            {
                inventory.setChanged();
            }
            return;
        }

        if (!(holder instanceof LivingEntity living))
            return;

        Container entityInv = null;
        if (living instanceof InventoryCarrier carrier)
            entityInv = carrier.getInventory();
        else if (living instanceof Container container)
            entityInv = container;
        if (entityInv == null)
            return;

        for (int templateSlot = 0; templateSlot < Math.min(capacity, Math.min(templates.size(), entityInv.getContainerSize())); templateSlot++)
        {
            KeyAmount template = templates.get(templateSlot);
            ItemStack currentStack = entityInv.getItem(templateSlot);

            if (receiveMode == ReceiveMode.OPEN
                    && !currentStack.isEmpty()
                    && canRecycle(currentStack)
                    && !slotMatchesTemplate(currentStack, template, fuzzyMode))
            {
                ItemStackKey currentKey = new ItemStackKey(currentStack);
                KeyAmount remainder = storage.insert(currentKey, currentStack.getCount(), true);
                int accepted = currentStack.getCount() - BDMath.clampLongToInt(remainder.amount());
                if (accepted > 0)
                {
                    ItemStack extracted = entityInv.removeItem(templateSlot, accepted);
                    if (!extracted.isEmpty())
                    {
                        storage.insert(new ItemStackKey(extracted), extracted.getCount(), false);
                        currentStack = entityInv.getItem(templateSlot);
                    }
                }
            }

            if (!(template.key() instanceof ItemStackKey targetKey) || template.isEmpty())
                continue;

            int targetCount = BDMath.clampLongToInt(targetKey.getVanillaMaxStackSize());
            if (targetCount <= 0)
                continue;

            int missing;
            if (currentStack.isEmpty())
            {
                missing = targetCount;
            }
            else if (ItemStack.isSameItemSameComponents(currentStack, targetKey.getReadOnlyStack()))
            {
                missing = targetCount - currentStack.getCount();
            }
            else
            {
                continue;
            }

            if (missing <= 0)
                continue;

            Container target = entityInv;
            int slot = templateSlot;
            ItemStack existing = currentStack;
            storage.extractInto(targetKey, missing, currentStack.isEmpty() && fuzzyMode == FuzzyMode.ENABLE,
                    offer -> offer.key() instanceof ItemStackKey key && target.canPlaceItem(slot, key.getReadOnlyStack())
                            ? Math.min(offer.amount(), key.getVanillaMaxStackSize() - existing.getCount()) : 0L,
                    taken -> {
                        ItemStack toInsert = ((ItemStackKey) taken.key()).copyStackWithCount(taken.amount());
                        if (existing.isEmpty())
                            target.setItem(slot, toInsert);
                        else
                        {
                            ItemStack merged = existing.copy();
                            merged.grow(toInsert.getCount());
                            target.setItem(slot, merged);
                        }
                        target.setChanged();
                        return 0L;
                    });
        }
    }

    // 玩家槽位能收下多少：空槽要能放下这种物品，有物品时只收同一种，最多补到一组
    private long playerSlotAccepts(Player player, int templateSlot, ItemStack existing, KeyAmount offer)
    {
        if (!(offer.key() instanceof ItemStackKey key))
            return 0L;
        ItemStack stack = key.getReadOnlyStack();
        if (existing.isEmpty() ? !canPlaceInPlayerTemplateSlot(player, templateSlot, stack) : !ItemStack.isSameItemSameComponents(existing, stack))
            return 0L;
        return Math.min(offer.amount(), key.getVanillaMaxStackSize() - existing.getCount());
    }

    private boolean slotMatchesTemplate(ItemStack stackInSlot, KeyAmount template, FuzzyMode fuzzyMode)
    {
        if (stackInSlot.isEmpty() || template.isEmpty() || !(template.key() instanceof ItemStackKey templateKey))
            return false;

        if (fuzzyMode == FuzzyMode.ENABLE)
            return templateKey.isSame(new ItemStackKey(stackInSlot));

        return ItemStack.isSameItemSameComponents(stackInSlot, templateKey.getReadOnlyStack());
    }

    private boolean canRecycle(ItemStack stack)
    {
        return !(stack.getItem() instanceof NetRestockerItem);
    }

    private ItemStack getPlayerSlotStack(Player player, int templateSlot)
    {
        Inventory inventory = player.getInventory();
        if (templateSlot < 27)
            return inventory.getItem(templateSlot + 9);
        if (templateSlot < 36)
            return inventory.getItem(templateSlot - 27);

        return switch (templateSlot)
        {
            case 36 -> player.getItemBySlot(EquipmentSlot.HEAD);
            case 37 -> player.getItemBySlot(EquipmentSlot.CHEST);
            case 38 -> player.getItemBySlot(EquipmentSlot.LEGS);
            case 39 -> player.getItemBySlot(EquipmentSlot.FEET);
            case 40 -> player.getItemBySlot(EquipmentSlot.OFFHAND);
            default -> ItemStack.EMPTY;
        };
    }

    private boolean setPlayerSlotStack(Player player, int templateSlot, ItemStack stack)
    {
        Inventory inventory = player.getInventory();
        if (templateSlot < 27)
        {
            inventory.setItem(templateSlot + 9, stack);
            return true;
        }
        if (templateSlot < 36)
        {
            inventory.setItem(templateSlot - 27, stack);
            return true;
        }

        EquipmentSlot equipmentSlot = switch (templateSlot)
        {
            case 36 -> EquipmentSlot.HEAD;
            case 37 -> EquipmentSlot.CHEST;
            case 38 -> EquipmentSlot.LEGS;
            case 39 -> EquipmentSlot.FEET;
            case 40 -> EquipmentSlot.OFFHAND;
            default -> null;
        };

        if (equipmentSlot == null)
            return false;

        if (!canPlaceInPlayerTemplateSlot(player, templateSlot, stack))
            return false;

        player.setItemSlot(equipmentSlot, stack);
        return true;
    }

    private boolean canPlaceInPlayerTemplateSlot(Player player, int templateSlot, ItemStack stack)
    {
        if (templateSlot < 36)
            return true;

        if (stack.isEmpty())
            return true;

        return switch (templateSlot)
        {
            case 36 -> player.getEquipmentSlotForItem(stack) == EquipmentSlot.HEAD;
            case 37 -> player.getEquipmentSlotForItem(stack) == EquipmentSlot.CHEST;
            case 38 -> player.getEquipmentSlotForItem(stack) == EquipmentSlot.LEGS;
            case 39 -> player.getEquipmentSlotForItem(stack) == EquipmentSlot.FEET;
            case 40 -> true;
            default -> false;
        };
    }

    @Override
    public int getTicksPerWork(ItemStack stack, Level level, Entity holder, int slotId, boolean isSelected)
    {
        return 10;
    }
}
