package com.example.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 配置读写：config/misaka-mod.json。
 *
 * 读写失败一律回退到默认值，不抛异常——配置坏掉不该让游戏起不来。
 */
final class ConfigIO {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "misaka-mod.json";

    private ConfigIO() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    static ModConfig read() {
        Path path = file();
        ModConfig config = new ModConfig();
        if (!Files.exists(path)) {
            write(config);
            return config;
        }
        try {
            String text = Files.readString(path, StandardCharsets.UTF_8);
            JsonObject obj = JsonParser.parseString(text).getAsJsonObject();

            if (obj.has("elytraSlotEnabled")) config.elytraSlotEnabled = obj.get("elytraSlotEnabled").getAsBoolean();
            if (obj.has("totemSlotEnabled")) config.totemSlotEnabled = obj.get("totemSlotEnabled").getAsBoolean();
            if (obj.has("potionStackEnabled")) config.potionStackEnabled = obj.get("potionStackEnabled").getAsBoolean();
            if (obj.has("potionStackSize")) config.potionStackSize = obj.get("potionStackSize").getAsInt();
            if (obj.has("totemStackEnabled")) config.totemStackEnabled = obj.get("totemStackEnabled").getAsBoolean();
            if (obj.has("totemStackSize")) config.totemStackSize = obj.get("totemStackSize").getAsInt();
            config.clamp();
        } catch (Exception e) {
            // 配置损坏时回落默认值，并保留原文件以便排查
            config = new ModConfig();
        }
        return config;
    }

    static void write(ModConfig config) {
        try {
            Path path = file();
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(config), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }
}