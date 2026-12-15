package net.hanhai.projecteunitex.util;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import net.hanhai.projecteunitex.Projecteunitex;
import net.hanhai.projecteunitex.config.ModConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class UnitResourceReloader extends SimplePreparableReloadListener<Map<Integer, String>> {
    private static final Type MAP_TYPE = new TypeToken<Map<Integer, String>>() {}.getType();
    private static final Gson GSON = new Gson();
    private static final ResourceLocation DEFAULT_UNITS_FILE = ResourceLocation.fromNamespaceAndPath(Projecteunitex.MODID,"units/default_units.json");

    @Override
    protected @NotNull Map<Integer, String> prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
        Map<Integer, String> mergedMap = new HashMap<>();

        Map<ResourceLocation, Resource> externalResources = resourceManager.listResources(
                "units",
                location -> location.getNamespace().equals(Projecteunitex.MODID) && location.getPath().endsWith(".json")
        );

        Resource defaultRes = externalResources.get(DEFAULT_UNITS_FILE);
        boolean loadedFromExternal = false;

        if (defaultRes != null) {
            try (InputStreamReader reader = new InputStreamReader(defaultRes.open(), StandardCharsets.UTF_8)) {
                Map<Integer,String> externalMap = parseUnitFile(reader,"default_units.json",ModConfig.unit_system);
                if (externalMap == null) {
                    throw new Exception("default_units.json解析失败，已自动略过。");
                }
                mergedMap.putAll(externalMap);
                loadedFromExternal = true;
            } catch (Exception e) {
                System.err.println("[单位拓展] 外部 default_units.json 解析失败，将使用 Jar 包内置保底！");
            }
            externalResources.remove(DEFAULT_UNITS_FILE);
        }

        if (!loadedFromExternal) {
            if (ModConfig.unit_system == 3) {
                try (InputStreamReader reader = new InputStreamReader(
                        Objects.requireNonNull(UnitResourceReloader.class.getResourceAsStream("/assets/" + Projecteunitex.MODID + "/units/default_units.json")), StandardCharsets.UTF_8)) {
                    Map<Integer, String> builtinMap = GSON.fromJson(reader, MAP_TYPE);
                    if (builtinMap != null) {
                        mergedMap.putAll(builtinMap);
                    }
                } catch (Exception e) {
                    System.err.println("[单位拓展] 致命错误：连 Jar 包内置的 default_units.json 都读不到，请检查打包是否完整！");
                    Projecteunitex.LOGGER.error(e.toString());
                }
            }
            System.out.println("[单位拓展] 内置default_units.json不适用于当前进制，如果没有加载适用于当前进制的单位资源包所有单位都将用科学计数法显示");
        }

        for (Map.Entry<ResourceLocation, Resource> entry : externalResources.entrySet()) {
            try (InputStreamReader reader = new InputStreamReader(entry.getValue().open(), StandardCharsets.UTF_8)) {
                Map<Integer,String> externalMap = parseUnitFile(reader,entry.getKey().toDebugFileName(),ModConfig.unit_system);
                if (externalMap == null) {
                    throw new Exception(entry.getKey().toDebugFileName() + "解析失败或不适用于当前进制，已自动略过。");
                }
                mergedMap.putAll(externalMap);
            } catch (Exception e) {
                System.err.println("[单位拓展] 解析外部资源包失败或该资源包不适用于当前进制，文件: " + entry.getKey() + "，请检查JSON格式或更改到合适进制！");
            }
        }

        return mergedMap;
    }

    @Override
    protected void apply(Map<Integer, String> object, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
        FormatHelper.UNIT_CACHE = object;
        System.out.println("[单位拓展] 单位系统加载完毕，当前总计 " + object.size() + " 个单位。");
    }

    private static Map<Integer, String> parseUnitFile(InputStreamReader reader, String name, int currentSystem)
            throws Exception {
        JsonElement rootEl = JsonParser.parseReader(reader);
        if (!rootEl.isJsonObject()) {
            return null;
        }

        JsonObject root = rootEl.getAsJsonObject();
        JsonElement sysEl = root.get("system");
        int system = getSystem(sysEl);
        if (system != currentSystem || system == -1) {
            return null;
        }
        JsonElement unitsEl = root.get("units");
        if (unitsEl == null || !unitsEl.isJsonObject()) {
            throw new Exception(name + " 缺少 units 对象");
        }

        Map<Integer, String> result = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : unitsEl.getAsJsonObject().entrySet()) {
            int level;
            try {
                level = Integer.parseInt(entry.getKey());
            } catch (NumberFormatException e) {
                continue;
            }

            JsonElement value = entry.getValue();
            if (value == null || !value.isJsonPrimitive()
                    || !value.getAsJsonPrimitive().isString()) {
                continue;
            }

            result.put(level, value.getAsString());
        }

        return result;
    }

    private static int getSystem(JsonElement sysEl) {
        if (sysEl == null || !sysEl.isJsonPrimitive() || sysEl.getAsString().trim().contains(".")) {
            return -1;
        }
        int system;
        try {
            system = Integer.parseInt(sysEl.getAsString().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
        return system;
    }
}
