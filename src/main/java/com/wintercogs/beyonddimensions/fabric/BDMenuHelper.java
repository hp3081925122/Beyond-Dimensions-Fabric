package com.wintercogs.beyonddimensions.fabric;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Fabric 26.1.2 扩展菜单工具：通过原始字节负载透传 RegistryFriendlyByteBuf。
 */
public final class BDMenuHelper
{
    private BDMenuHelper()
    {
    }

    public record Payload(byte[] data)
    {
        public static final StreamCodec<RegistryFriendlyByteBuf, Payload> STREAM_CODEC =
                ByteBufCodecs.BYTE_ARRAY.map(Payload::new, Payload::data).cast();

        public RegistryFriendlyByteBuf toBuf(net.minecraft.core.RegistryAccess registryAccess)
        {
            return new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), registryAccess);
        }
    }

    @FunctionalInterface
    public interface MenuFactory<T extends AbstractContainerMenu>
    {
        T create(int containerId, Inventory inventory, RegistryFriendlyByteBuf extraData);
    }

    public static <T extends AbstractContainerMenu> ExtendedMenuType<T, Payload> create(MenuFactory<T> factory)
    {
        return new ExtendedMenuType<>((syncId, inventory, payload) -> {
            RegistryFriendlyByteBuf buf = payload.toBuf(inventory.player.registryAccess());
            try
            {
                return factory.create(syncId, inventory, buf);
            }
            finally
            {
                buf.release();
            }
        }, Payload.STREAM_CODEC);
    }

    public static void openMenu(Player player, MenuProvider provider)
    {
        openMenu(player, provider, buf -> {});
    }

    public static void openMenu(Player player, MenuProvider provider, BlockPos pos)
    {
        openMenu(player, provider, buf -> buf.writeBlockPos(pos));
    }

    public static void openMenu(Player player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extraWriter)
    {
        openMenu(player, provider, extraWriter, !(provider instanceof com.wintercogs.beyonddimensions.common.menu.SwitchMenuProvider));
    }

    public static void openMenu(Player player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extraWriter, boolean closeCurrentScreen)
    {
        if (player == null || provider == null)
        {
            return;
        }
        player.openMenu(new ExtendedMenuProvider<Payload>()
        {
            @Override
            public boolean shouldCloseCurrentScreen()
            {
                return closeCurrentScreen;
            }

            @Override
            public Payload getScreenOpeningData(ServerPlayer serverPlayer)
            {
                RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), serverPlayer.registryAccess());
                try
                {
                    if (extraWriter != null)
                    {
                        extraWriter.accept(buf);
                    }
                    byte[] bytes = new byte[buf.readableBytes()];
                    buf.readBytes(bytes);
                    return new Payload(bytes);
                }
                finally
                {
                    buf.release();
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
