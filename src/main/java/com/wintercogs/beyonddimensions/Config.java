package com.wintercogs.beyonddimensions;

import com.wintercogs.beyonddimensions.common.menu.widget.StorageSort;
import com.wintercogs.beyonddimensions.config.ClientConfigRuntime;
import com.wintercogs.beyonddimensions.config.ServerConfigRuntime;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * 零额外前置的原生 TOML 配置系统，完整对齐 v0.8.11 Client / Common / Server 全部配置项与持久化写入能力。
 */
public final class Config
{
    public final StartUpConfig startUpConfig = new StartUpConfig();
    public final ClientConfig clientConfig = new ClientConfig();
    public final CommonConfig commonConfig = new CommonConfig();
    public final ServerConfig serverConfig = new ServerConfig();

    public static Config INSTANCE = new Config();

    private Config()
    {
    }

    public static void init()
    {
        if (INSTANCE == null)
        {
            INSTANCE = new Config();
        }
        INSTANCE.commonConfig.load();
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
        {
            INSTANCE.clientConfig.load();
        }
        INSTANCE.serverConfig.loadDefaultTemplate();
    }

    public static void loadServerConfig(MinecraftServer server)
    {
        if (INSTANCE == null)
        {
            INSTANCE = new Config();
        }
        Path worldDir = server.getWorldPath(LevelResource.ROOT).resolve("serverconfig");
        INSTANCE.serverConfig.loadFrom(worldDir.resolve("beyonddimensions-server.toml"));
    }

    /**
     * 轻量配置值包装，兼容原版 Config.INSTANCE.clientConfig.XXX.get()/set()/save() 调用。
     */
    public static final class ConfigValue<T>
    {
        private T value;
        private final T defaultValue;
        private final Runnable saveHook;

        public ConfigValue(T defaultValue, Runnable saveHook)
        {
            this.defaultValue = defaultValue;
            this.value = defaultValue;
            this.saveHook = saveHook;
        }

        public T get()
        {
            return value;
        }

        public T getDefault()
        {
            return defaultValue;
        }

        public void set(T newValue)
        {
            this.value = newValue != null ? newValue : defaultValue;
        }

        public void save()
        {
            if (saveHook != null)
            {
                saveHook.run();
            }
        }
    }

    public static final class StartUpConfig
    {
    }

    public static final class ClientConfig
    {
        private final Path path = FabricLoader.getInstance().getConfigDir().resolve("beyonddimensions-client.toml");

        public final ConfigValue<Boolean> DISABLE_MULTI_NETWORK_SWITCHING = new ConfigValue<>(false, this::save);

        public final ConfigValue<StorageSort> STORAGE_SORT = new ConfigValue<>(StorageSort.NAME, this::save);
        public final ConfigValue<Boolean> STORAGE_USE_SECONDARY_SORT = new ConfigValue<>(true, this::save);
        public final ConfigValue<StorageSort> STORAGE_SECONDARY_SORT = new ConfigValue<>(StorageSort.INSERTED_TIME, this::save);
        public final ConfigValue<Boolean> STORAGE_REVERSE = new ConfigValue<>(false, this::save);
        public final ConfigValue<Integer> STORAGE_ROWS = new ConfigValue<>(5, this::save);
        public final ConfigValue<Integer> STORAGE_COLUMNS = new ConfigValue<>(9, this::save);
        public final ConfigValue<Integer> STORAGE_UI_SCALE = new ConfigValue<>(0, this::save);
        public final ConfigValue<Integer> STORAGE_AUTO_MIN_ROWS = new ConfigValue<>(3, this::save);
        public final ConfigValue<Boolean> STORAGE_KEEP_SEARCH = new ConfigValue<>(false, this::save);
        public final ConfigValue<String> STORAGE_SEARCH = new ConfigValue<>("", this::save);
        public final ConfigValue<Boolean> STORAGE_RIGHT_CLICK_MENU = new ConfigValue<>(true, this::save);
        public final ConfigValue<String> STORAGE_WORKBENCH = new ConfigValue<>("beyonddimensions:crafting", this::save);
        public final ConfigValue<Boolean> STORAGE_WORKBENCH_SHOWN = new ConfigValue<>(true, this::save);

        public final ConfigValue<Boolean> CRAFTING_RETURN_TO_STORAGE = new ConfigValue<>(false, this::save);
        public final ConfigValue<Boolean> CRAFTING_KEEP_GRID = new ConfigValue<>(false, this::save);

        public final ConfigValue<Boolean> RECIPE_VIEWER_SYNC_SEARCH = new ConfigValue<>(true, this::save);
        public final ConfigValue<Boolean> RECIPE_VIEWER_EMI_NETWORK_CONTENTS = new ConfigValue<>(false, this::save);

        public void load()
        {
            Map<String, String> map = readSimpleToml(path);
            DISABLE_MULTI_NETWORK_SWITCHING.set(parseBool(map.get("disable_multi_network_switching"), false));

            STORAGE_SORT.set(parseEnum(map.get("storage.sort"), StorageSort.class, StorageSort.NAME));
            STORAGE_USE_SECONDARY_SORT.set(parseBool(map.get("storage.use_secondary_sort"), true));
            STORAGE_SECONDARY_SORT.set(parseEnum(map.get("storage.secondary_sort"), StorageSort.class, StorageSort.INSERTED_TIME));
            STORAGE_REVERSE.set(parseBool(map.get("storage.reverse"), false));
            STORAGE_ROWS.set(clampInt(parseInt(map.get("storage.rows"), 5), 2, 99));
            STORAGE_COLUMNS.set(clampInt(parseInt(map.get("storage.columns"), 9), 9, 99));
            STORAGE_UI_SCALE.set(clampInt(parseInt(map.get("storage.ui_scale"), 0), -1, 16));
            STORAGE_AUTO_MIN_ROWS.set(clampInt(parseInt(map.get("storage.auto_min_rows"), 3), 2, 99));
            STORAGE_KEEP_SEARCH.set(parseBool(map.get("storage.keep_search"), false));
            STORAGE_SEARCH.set(parseString(map.get("storage.search"), ""));
            STORAGE_RIGHT_CLICK_MENU.set(parseBool(map.get("storage.right_click_menu"), true));
            STORAGE_WORKBENCH.set(parseString(map.get("storage.workbench"), "beyonddimensions:crafting"));
            STORAGE_WORKBENCH_SHOWN.set(parseBool(map.get("storage.workbench_shown"), true));

            CRAFTING_RETURN_TO_STORAGE.set(parseBool(map.get("crafting.return_to_storage"), false));
            CRAFTING_KEEP_GRID.set(parseBool(map.get("crafting.keep_grid"), false));

            RECIPE_VIEWER_SYNC_SEARCH.set(parseBool(map.get("recipe_viewer.sync_search"), true));
            RECIPE_VIEWER_EMI_NETWORK_CONTENTS.set(parseBool(map.get("recipe_viewer.emi_network_contents"), false));

            onLoaded();
            if (!Files.exists(path))
            {
                save();
            }
        }

        public void save()
        {
            StringBuilder sb = new StringBuilder();
            sb.append("# 是否禁用多网络切换功能\n");
            sb.append("disable_multi_network_switching = ").append(DISABLE_MULTI_NETWORK_SWITCHING.get()).append("\n\n");

            sb.append("# 存储界面；在界面中改动时会写回这里\n");
            sb.append("[storage]\n");
            sb.append("sort = \"").append(STORAGE_SORT.get().name()).append("\"\n");
            sb.append("use_secondary_sort = ").append(STORAGE_USE_SECONDARY_SORT.get()).append("\n");
            sb.append("secondary_sort = \"").append(STORAGE_SECONDARY_SORT.get().name()).append("\"\n");
            sb.append("reverse = ").append(STORAGE_REVERSE.get()).append("\n");
            sb.append("rows = ").append(STORAGE_ROWS.get()).append("\n");
            sb.append("columns = ").append(STORAGE_COLUMNS.get()).append("\n");
            sb.append("ui_scale = ").append(STORAGE_UI_SCALE.get()).append("\n");
            sb.append("auto_min_rows = ").append(STORAGE_AUTO_MIN_ROWS.get()).append("\n");
            sb.append("keep_search = ").append(STORAGE_KEEP_SEARCH.get()).append("\n");
            sb.append("search = \"").append(escapeTomlString(STORAGE_SEARCH.get())).append("\"\n");
            sb.append("right_click_menu = ").append(STORAGE_RIGHT_CLICK_MENU.get()).append("\n");
            sb.append("workbench = \"").append(escapeTomlString(STORAGE_WORKBENCH.get())).append("\"\n");
            sb.append("workbench_shown = ").append(STORAGE_WORKBENCH_SHOWN.get()).append("\n\n");

            sb.append("# 合成区\n");
            sb.append("[crafting]\n");
            sb.append("return_to_storage = ").append(CRAFTING_RETURN_TO_STORAGE.get()).append("\n");
            sb.append("keep_grid = ").append(CRAFTING_KEEP_GRID.get()).append("\n\n");

            sb.append("# 配方查看器（JEI / EMI）\n");
            sb.append("[recipe_viewer]\n");
            sb.append("sync_search = ").append(RECIPE_VIEWER_SYNC_SEARCH.get()).append("\n");
            sb.append("emi_network_contents = ").append(RECIPE_VIEWER_EMI_NETWORK_CONTENTS.get()).append("\n");

            writeFile(path, sb.toString());
            onLoaded();
        }

        public void onLoaded()
        {
            ClientConfigRuntime.disableMultiNetworkSwitching = DISABLE_MULTI_NETWORK_SWITCHING.get();

            ClientConfigRuntime.storageSort = STORAGE_SORT.get();
            ClientConfigRuntime.storageUseSecondarySort = STORAGE_USE_SECONDARY_SORT.get();
            ClientConfigRuntime.storageSecondarySort = STORAGE_SECONDARY_SORT.get();
            ClientConfigRuntime.storageReverse = STORAGE_REVERSE.get();
            ClientConfigRuntime.storageRows = STORAGE_ROWS.get();
            ClientConfigRuntime.storageColumns = STORAGE_COLUMNS.get();
            ClientConfigRuntime.storageUiScale = STORAGE_UI_SCALE.get();
            ClientConfigRuntime.storageAutoMinRows = STORAGE_AUTO_MIN_ROWS.get();
            ClientConfigRuntime.storageKeepSearch = STORAGE_KEEP_SEARCH.get();
            ClientConfigRuntime.storageSearch = STORAGE_SEARCH.get();
            ClientConfigRuntime.storageRightClickMenu = STORAGE_RIGHT_CLICK_MENU.get();
            ClientConfigRuntime.storageWorkbench = STORAGE_WORKBENCH.get();
            ClientConfigRuntime.storageWorkbenchShown = STORAGE_WORKBENCH_SHOWN.get();

            ClientConfigRuntime.craftingReturnToStorage = CRAFTING_RETURN_TO_STORAGE.get();
            ClientConfigRuntime.craftingKeepGrid = CRAFTING_KEEP_GRID.get();

            ClientConfigRuntime.recipeViewerSyncSearch = RECIPE_VIEWER_SYNC_SEARCH.get();
            ClientConfigRuntime.recipeViewerEmiNetworkContents = RECIPE_VIEWER_EMI_NETWORK_CONTENTS.get();
        }
    }

    public static final class CommonConfig
    {
        public void load()
        {
            onLoaded();
        }

        public void onLoaded()
        {
        }
    }

    public static final class ServerConfig
    {
        private final Path defaultTemplatePath = FabricLoader.getInstance().getConfigDir().resolve("beyonddimensions-server.toml");
        private Path activePath = defaultTemplatePath;

        public final ConfigValue<Boolean> INTERFACE_RECEIVE = new ConfigValue<>(true, this::save);
        public final ConfigValue<Boolean> INTERFACE_OUTPUT = new ConfigValue<>(true, this::save);
        public final ConfigValue<Boolean> INTERFACE_PUSH_OUT = new ConfigValue<>(true, this::save);
        public final ConfigValue<Integer> INTERFACE_CAPACITY = new ConfigValue<>(27, this::save);
        public final ConfigValue<List<String>> INTERFACE_BLOCKED_INPUT_TYPES = new ConfigValue<>(List.of(), this::save);

        public final ConfigValue<Long> FRAGMENT_TRANSFER_TIME = new ConfigValue<>(3600L, this::save);
        public final ConfigValue<Integer> CRYSTAL_GENERATE_TIME = new ConfigValue<>(600, this::save);

        public void loadDefaultTemplate()
        {
            loadFrom(defaultTemplatePath);
        }

        public void loadFrom(Path targetPath)
        {
            this.activePath = targetPath;
            Path readPath = Files.exists(targetPath) ? targetPath : defaultTemplatePath;
            Map<String, String> map = readSimpleToml(readPath);

            INTERFACE_RECEIVE.set(parseBool(map.get("interface.receive"), true));
            INTERFACE_OUTPUT.set(parseBool(map.get("interface.output"), true));
            INTERFACE_PUSH_OUT.set(parseBool(map.get("interface.push_out"), true));
            INTERFACE_CAPACITY.set(clampInt(parseInt(map.get("interface.capacity"), 27), 1, 27));

            List<String> rawList = parseStringList(map.get("interface.blocked_input_types"));
            List<String> valid = new ArrayList<>();
            for (String s : rawList)
            {
                if (ResourceLocation.tryParse(s) != null)
                {
                    valid.add(s);
                }
            }
            INTERFACE_BLOCKED_INPUT_TYPES.set(valid);

            FRAGMENT_TRANSFER_TIME.set(Math.max(1L, parseLong(map.get("space_time.fragment_transfer_time"), 3600L)));
            CRYSTAL_GENERATE_TIME.set(Math.max(0, parseInt(map.get("space_time.crystal_generate_time"), 600)));

            onLoaded();
            if (!Files.exists(targetPath))
            {
                save();
            }
        }

        public void save()
        {
            StringBuilder sb = new StringBuilder();
            sb.append("# 网络接口\n");
            sb.append("[interface]\n");
            sb.append("receive = ").append(INTERFACE_RECEIVE.get()).append("\n");
            sb.append("output = ").append(INTERFACE_OUTPUT.get()).append("\n");
            sb.append("push_out = ").append(INTERFACE_PUSH_OUT.get()).append("\n");
            sb.append("capacity = ").append(INTERFACE_CAPACITY.get()).append("\n");
            sb.append("blocked_input_types = [");
            List<String> list = INTERFACE_BLOCKED_INPUT_TYPES.get();
            for (int i = 0; i < list.size(); i++)
            {
                if (i > 0) sb.append(", ");
                sb.append("\"").append(escapeTomlString(list.get(i))).append("\"");
            }
            sb.append("]\n\n");

            sb.append("# 时空材料\n");
            sb.append("[space_time]\n");
            sb.append("fragment_transfer_time = ").append(FRAGMENT_TRANSFER_TIME.get()).append("\n");
            sb.append("crystal_generate_time = ").append(CRYSTAL_GENERATE_TIME.get()).append("\n");

            writeFile(activePath, sb.toString());
            onLoaded();
        }

        public void onLoaded()
        {
            ServerConfigRuntime.interfaceReceive = INTERFACE_RECEIVE.get();
            ServerConfigRuntime.interfaceOutput = INTERFACE_OUTPUT.get();
            ServerConfigRuntime.interfacePushOut = INTERFACE_PUSH_OUT.get();
            ServerConfigRuntime.interfaceCapacity = INTERFACE_CAPACITY.get();
            ServerConfigRuntime.setInterfaceBlockedInputStackTypes(INTERFACE_BLOCKED_INPUT_TYPES.get());

            ServerConfigRuntime.fragmentTransferTime = FRAGMENT_TRANSFER_TIME.get();
            ServerConfigRuntime.crystalGenerateTime = CRYSTAL_GENERATE_TIME.get();
        }
    }

    // ---- 支持分节的轻量 TOML 读写辅助 ----

    private static Map<String, String> readSimpleToml(Path path)
    {
        Map<String, String> result = new LinkedHashMap<>();
        if (path == null || !Files.exists(path))
        {
            return result;
        }
        try
        {
            String section = "";
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8))
            {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#"))
                {
                    continue;
                }
                if (trimmed.startsWith("[") && trimmed.endsWith("]"))
                {
                    section = trimmed.substring(1, trimmed.length() - 1).trim();
                    continue;
                }
                int eq = trimmed.indexOf('=');
                if (eq <= 0) continue;
                String key = trimmed.substring(0, eq).trim();
                String val = trimmed.substring(eq + 1).trim();
                String fullKey = section.isEmpty() ? key : section + "." + key;
                result.put(fullKey, val);
                result.putIfAbsent(key, val);
            }
        }
        catch (IOException e)
        {
            BeyondDimensions.LOGGER.warn("Failed to read config file {}: {}", path, e.getMessage());
        }
        return result;
    }

    private static void writeFile(Path path, String content)
    {
        if (path == null) return;
        try
        {
            if (path.getParent() != null)
            {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, content, StandardCharsets.UTF_8);
        }
        catch (IOException e)
        {
            BeyondDimensions.LOGGER.warn("Failed to write config file {}: {}", path, e.getMessage());
        }
    }

    private static boolean parseBool(String raw, boolean fallback)
    {
        if (raw == null) return fallback;
        String s = stripComment(raw);
        if ("true".equalsIgnoreCase(s)) return true;
        if ("false".equalsIgnoreCase(s)) return false;
        return fallback;
    }

    private static int parseInt(String raw, int fallback)
    {
        if (raw == null) return fallback;
        try
        {
            return Integer.parseInt(stripComment(raw));
        }
        catch (NumberFormatException e)
        {
            return fallback;
        }
    }

    private static long parseLong(String raw, long fallback)
    {
        if (raw == null) return fallback;
        try
        {
            return Long.parseLong(stripComment(raw));
        }
        catch (NumberFormatException e)
        {
            return fallback;
        }
    }

    private static String parseString(String raw, String fallback)
    {
        if (raw == null) return fallback;
        String s = raw.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2)
        {
            return s.substring(1, s.length() - 1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return s;
    }

    private static List<String> parseStringList(String raw)
    {
        List<String> list = new ArrayList<>();
        if (raw == null) return list;
        String s = raw.trim();
        if (!s.startsWith("[") || !s.endsWith("]")) return list;
        String inner = s.substring(1, s.length() - 1).trim();
        if (inner.isEmpty()) return list;
        for (String part : inner.split(","))
        {
            String item = parseString(part, "").trim();
            if (!item.isEmpty())
            {
                list.add(item);
            }
        }
        return list;
    }

    private static <E extends Enum<E>> E parseEnum(String raw, Class<E> enumType, E fallback)
    {
        if (raw == null) return fallback;
        String name = parseString(stripComment(raw), "").trim();
        try
        {
            return Enum.valueOf(enumType, name);
        }
        catch (IllegalArgumentException e)
        {
            return fallback;
        }
    }

    private static String stripComment(String raw)
    {
        int hash = raw.indexOf('#');
        return (hash >= 0 ? raw.substring(0, hash) : raw).trim();
    }

    private static int clampInt(int v, int min, int max)
    {
        return Math.max(min, Math.min(max, v));
    }

    private static String escapeTomlString(String s)
    {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
