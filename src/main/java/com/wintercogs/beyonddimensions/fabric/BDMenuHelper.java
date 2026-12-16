package com.wintercogs.beyonddimensions.fabric;

import com.wintercogs.beyonddimensions.common.menu.SwitchMenuProvider;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** Fabric 1.20.1 扩展菜单工具：兼容原 Forge IForgeMenuType / NetworkHooks.openScreen。 */
public final class BDMenuHelper
{
    private BDMenuHelper() {}

    @FunctionalInterface
    public interface MenuFactory<T extends AbstractContainerMenu>
    {
        T create(int containerId, Inventory inventory, FriendlyByteBuf extraData);
    }

    public static <T extends AbstractContainerMenu> ExtendedScreenHandlerType<T> create(MenuFactory<T> factory)
    {
        return new ExtendedScreenHandlerType<>(factory::create);
    }

    public static void openMenu(Player player, MenuProvider provider)
    {
        openMenu(player, provider, buf -> {});
    }

    public static void openMenu(Player player, MenuProvider provider, BlockPos pos)
    {
        openMenu(player, provider, buf -> buf.writeBlockPos(pos));
    }

    public static void openMenu(Player player, MenuProvider provider, Consumer<FriendlyByteBuf> extraWriter)
    {
        openMenu(player, provider, extraWriter, !(provider instanceof SwitchMenuProvider));
    }

    public static void openMenu(Player player, MenuProvider provider, Consumer<FriendlyByteBuf> extraWriter, boolean closeCurrentScreen)
    {
        if (player == null || provider == null)
        {
            return;
        }
        player.openMenu(new ExtendedScreenHandlerFactory()
        {
            @Override
            public boolean shouldCloseCurrentScreen()
            {
                return closeCurrentScreen;
            }

            @Override
            public void writeScreenOpeningData(ServerPlayer serverPlayer, FriendlyByteBuf buf)
            {
                if (extraWriter != null)
                {
                    extraWriter.accept(buf);
                }
            }

            @Override
            public @NotNull Component getDisplayName()
            {
                return provider.getDisplayName();
            }

            @Override
            public @Nullable AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player p)
            {
                return provider.createMenu(containerId, playerInventory, p);
            }
        });
    }
}
