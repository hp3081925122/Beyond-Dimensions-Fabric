package com.wintercogs.beyonddimensions.util;

import com.wintercogs.beyonddimensions.BeyondDimensions;
import com.wintercogs.beyonddimensions.api.ids.BDConstants;
import com.wintercogs.beyonddimensions.api.storage.key.IStackKey;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 搜索用的资源提示框缓存（仅客户端）。切换世界、玩家、语言或重载资源后，整个缓存进入新的世代。
 */
public final class TooltipHelper
{
    public static final int MAX_CACHED = 2048;
    public static final int MAX_PENDING = 256;
    private static final int PREFETCH_PER_TICK = 5;

    private record Key(IStackKey<?> resource, long amount, boolean advanced)
    {
    }

    private static final AtomicLong REQUESTED_EPOCH = new AtomicLong();
    private static final LinkedHashMap<Key, List<Component>> CACHE = new LinkedHashMap<>(256, 0.75f, true);
    private static final LinkedHashMap<Key, KeyAmount> PENDING = new LinkedHashMap<>();
    private static long observedEpoch = -1;
    private static WeakReference<Level> world = new WeakReference<>(null);
    private static WeakReference<Player> player = new WeakReference<>(null);
    private static Language language;

    private TooltipHelper()
    {
    }

    public static void registerClientReloadListener()
    {
        ClientTickEvents.END_CLIENT_TICK.register(TooltipHelper::onClientTick);
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener()
                {
                    @Override
                    public ResourceLocation getFabricId()
                    {
                        return new ResourceLocation(BDConstants.MODID, "tooltip_cache");
                    }

                    @Override
                    public void onResourceManagerReload(ResourceManager resourceManager)
                    {
                        REQUESTED_EPOCH.incrementAndGet();
                    }
                }
        );
    }

    private static void ensureContext()
    {
        Minecraft mc = Minecraft.getInstance();
        Language currentLanguage = Language.getInstance();
        if (observedEpoch == REQUESTED_EPOCH.get() && world.get() == mc.level && player.get() == mc.player && language == currentLanguage)
            return;
        CACHE.clear();
        PENDING.clear();
        world = new WeakReference<>(mc.level);
        player = new WeakReference<>(mc.player);
        language = currentLanguage;
        observedEpoch = REQUESTED_EPOCH.incrementAndGet();
    }

    public static long epoch()
    {
        ensureContext();
        return observedEpoch;
    }

    private static void onClientTick(Minecraft mc)
    {
        ensureContext();
        if (mc.level == null || mc.player == null)
            return;
        for (int count = 0; count < PREFETCH_PER_TICK && !PENDING.isEmpty(); count++)
        {
            Iterator<Map.Entry<Key, KeyAmount>> iterator = PENDING.entrySet().iterator();
            Map.Entry<Key, KeyAmount> next = iterator.next();
            iterator.remove();
            TooltipFlag flag = next.getKey().advanced() ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;
            getTooltipLines(next.getValue(), mc.player, flag);
        }
    }

    public static List<Component> getTooltipLines(KeyAmount stack, TooltipFlag flag)
    {
        return getTooltipLines(stack, Minecraft.getInstance().player, flag);
    }

    public static List<Component> getTooltipLines(KeyAmount stack, @Nullable Player currentPlayer, TooltipFlag flag)
    {
        ensureContext();
        Key key = new Key(stack.key(), stack.amount(), flag.isAdvanced());
        PENDING.remove(key);
        List<Component> cached = CACHE.get(key);
        if (cached != null)
            return cached;

        List<Component> result;
        try
        {
            result = List.copyOf(stack.key().getRender().getTooltipLines(stack.key(), stack.amount(), currentPlayer, flag));
        }
        catch (RuntimeException failure)
        {
            BeyondDimensions.LOGGER.warn("Could not load tooltip for resource type {}", stack.key().getTypeId(), failure);
            result = List.of();
        }
        CACHE.put(key, result);
        while (CACHE.size() > MAX_CACHED)
        {
            removeOldest(CACHE);
        }
        return result;
    }

    public static void readAsCache(List<KeyAmount> stacks, @Nullable Player currentPlayer, TooltipFlag flag)
    {
        ensureContext();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.player != currentPlayer)
            return;
        for (KeyAmount stack : stacks)
        {
            if (stack.isEmpty())
                continue;
            Key key = new Key(stack.key(), 1, flag.isAdvanced());
            if (CACHE.containsKey(key))
                continue;
            PENDING.putIfAbsent(key, new KeyAmount(stack.key(), 1));
            while (PENDING.size() > MAX_PENDING)
            {
                removeOldest(PENDING);
            }
        }
    }

    public static void clearCache()
    {
        REQUESTED_EPOCH.incrementAndGet();
        if (Minecraft.getInstance().isSameThread())
            ensureContext();
    }

    private static void removeOldest(LinkedHashMap<Key, ?> map)
    {
        Iterator<Key> oldest = map.keySet().iterator();
        oldest.next();
        oldest.remove();
    }
}
