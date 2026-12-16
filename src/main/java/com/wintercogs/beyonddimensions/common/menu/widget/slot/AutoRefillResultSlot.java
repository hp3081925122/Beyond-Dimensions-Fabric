package com.wintercogs.beyonddimensions.common.menu.widget.slot;

import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.beyonddimensions.common.menu.widget.CraftingWidget;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.NotNull;

public class AutoRefillResultSlot extends ResultSlot
{
    private final CraftingContainer craftSlots;
    private final ResultContainer resultSlots;
    private final Player player;
    private final CraftingWidget crafting;

    public AutoRefillResultSlot(CraftingWidget crafting, Player player, CraftingContainer craftSlots, ResultContainer resultSlots, int slot, int xPosition, int yPosition)
    {
        super(player, craftSlots, resultSlots, slot, xPosition, yPosition);
        this.crafting = crafting;
        this.player = player;
        this.craftSlots = craftSlots;
        this.resultSlots = resultSlots;
    }

    public AutoRefillResultSlot(CraftingWidget crafting, Player player, CraftingContainer craftSlots, ResultContainer resultSlots, int slot)
    {
        this(crafting, player, craftSlots, resultSlots, slot, 0, 0);
    }

    @Override
    public void onTake(@NotNull Player player, @NotNull ItemStack craftedStack)
    {
        if (player.level().isClientSide()) return;

        Recipe<?> recipe = resultSlots.getRecipeUsed();
        this.checkTakeAchievements(craftedStack);

        NonNullList<ItemStack> remainingItems = crafting.remainingItems(recipe, craftSlots);
        crafting.consumeIngredients(() -> consumeIngredients(player, remainingItems));
    }

    private void consumeIngredients(Player player, NonNullList<ItemStack> remainingItems)
    {
        int craftTimes = 1;

        for (int slotIndex = 0; slotIndex < remainingItems.size(); ++slotIndex)
        {
            ItemStack slotStack = this.craftSlots.getItem(slotIndex);
            ItemStack recipeRemainder = remainingItems.get(slotIndex);

            if (!slotStack.isEmpty())
            {
                int itemsToRemove = craftTimes;

                if (slotStack.getCount() <= itemsToRemove)
                {
                    ItemStackKey toRemoveKey = new ItemStackKey(slotStack);

                    int extracted = (int) crafting.storage().extract(toRemoveKey, itemsToRemove, false, false).amount();
                    itemsToRemove -= extracted;

                    for (int i = 0; i < player.getInventory().items.size() && itemsToRemove > 0; i++)
                    {
                        ItemStack invStack = player.getInventory().items.get(i);
                        if (ItemStack.isSameItemSameTags(invStack, toRemoveKey.getReadOnlyStack()))
                        {
                            int shrinkAmount = Math.min(itemsToRemove, invStack.getCount());
                            invStack.shrink(shrinkAmount);
                            player.getInventory().items.set(i, invStack.isEmpty() ? ItemStack.EMPTY : invStack);
                            itemsToRemove -= shrinkAmount;
                        }
                    }
                }

                if (itemsToRemove > 0)
                {
                    this.craftSlots.removeItem(slotIndex, itemsToRemove);
                }
                slotStack = this.craftSlots.getItem(slotIndex);
            }

            if (!recipeRemainder.isEmpty())
            {
                int remainderCount = craftTimes;
                ItemStackKey remainderKey = new ItemStackKey(recipeRemainder);

                if (slotStack.isEmpty() && remainderCount > 0)
                {
                    this.craftSlots.setItem(slotIndex, remainderKey.copyStackWithCount(1));
                    remainderCount--;
                }
                if (remainderCount > 0)
                {
                    remainderCount = (int) crafting.storage().insert(remainderKey, remainderCount, false).amount();
                }
                if (remainderCount > 0)
                {
                    ItemStack insertStack = remainderKey.copyStackWithCount(remainderCount);
                    this.player.getInventory().add(insertStack);
                    remainderCount = insertStack.getCount();
                }
                if (remainderCount > 0)
                {
                    this.player.drop(remainderKey.copyStackWithCount(remainderCount), false);
                }
            }
        }
    }
}
