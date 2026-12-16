package com.wintercogs.beyonddimensions.integration.module.jei;

import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import com.wintercogs.beyonddimensions.api.storage.key.StackKeyRegistry;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.wintercogs.beyonddimensions.client.ui.InventoryScreenAccess;
import com.wintercogs.beyonddimensions.api.storage.fluid.FluidStack;
import com.wintercogs.beyonddimensions.api.storage.key.impl.FluidStackKey;
import com.wintercogs.beyonddimensions.common.menu.widget.slot.AbstractStackTypedSlot;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

// 为网络接口注册JEI拖拽支持
public class NetInterfaceGhostHandler<S extends Screen> implements IGhostIngredientHandler<S>
{

    @Override
    public <I> List<Target<I>> getTargetsTyped(S screen, ITypedIngredient<I> ingredient, boolean doStart)
    {
        List<Target<I>> targets = new ArrayList<>();

        var menu = InventoryScreenAccess.menu(screen);
        if (menu == null) return targets;
        for (Slot slot : menu.slots)
        {
            if (slot.isActive() && slot.isFake() && slot instanceof AbstractStackTypedSlot sSlot && InventoryScreenAccess.slot(screen, slot) != null)
            {
                targets.add(new IStackTarget<>(sSlot, screen));
            }
        }

        return targets;
    }

    @Override
    public void onComplete()
    {
    }

    private static class IStackTarget<I> implements Target<I>
    {
        private final AbstractStackTypedSlot slot;
        private final com.wintercogs.beyonddimensions.common.menu.BDBaseMenu menu;
        private final Rect2i area;


        public IStackTarget(AbstractStackTypedSlot slot, Screen screen)
        {
            this.slot = slot;
            this.menu = InventoryScreenAccess.menu(screen);
            this.area = InventoryScreenAccess.slot(screen, slot);
        }

        @Override
        public Rect2i getArea()
        {
            return area;
        }

        // 当玩家把物品拖过来时发生的事情
        @Override // I是类似 ItemStack的类
        public void accept(I ingredient)
        {
            Object stackKey = ingredient;
            IStackKey<?> dragging = ItemStackKey.EMPTY;
            if (ingredient instanceof IJeiFluidIngredient jeiFluid)
            {
                dragging = new FluidStackKey(FluidStack.fromFluidVariant(jeiFluid.getFluidVariant(), 1));
            }
            else
            {
                for (IStackKey<?> type : StackKeyRegistry.getAllTypes())
                {
                    if (type.getStackClass().isAssignableFrom(stackKey.getClass()))
                    {
                        KeyAmount ka = type.fromStackObject(ingredient);
                        if (ka != null)
                        {
                            dragging = ka.key();
                        }
                        break;
                    }
                }
            }

            if (menu != null) menu.commands().ghost(slot.index, new KeyAmount(dragging, 1));

        }
    }
}
