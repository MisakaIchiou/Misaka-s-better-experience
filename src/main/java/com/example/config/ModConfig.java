package com.example.config;

/**
 * 模组配置项。
 *
 * 单机/局域网房主的配置保存在客户端 config 目录下的 json 里；
 * 专用服务器的配置保存在服务端目录的 config/misaka-mod.json 里。
 * 多人游戏里所有玩家统一使用房主或服务器的配置，不再按玩家各自生效。
 */
public final class ModConfig {

    /** 额外鞘翅栏开关。 */
    public boolean elytraSlotEnabled = true;
    /** 额外不死图腾栏开关。 */
    public boolean totemSlotEnabled = true;

    /** 药水堆叠上限修改开关。 */
    public boolean potionStackEnabled = true;
    /** 药水堆叠上限。 */
    public int potionStackSize = 16;

    /** 不死图腾堆叠上限修改开关。 */
    public boolean totemStackEnabled = true;
    /** 不死图腾堆叠上限。 */
    public int totemStackSize = 16;

    public int stackLimit() {
        return 99;
    }

    public ModConfig copy() {
        ModConfig c = new ModConfig();
        c.elytraSlotEnabled = elytraSlotEnabled;
        c.totemSlotEnabled = totemSlotEnabled;
        c.potionStackEnabled = potionStackEnabled;
        c.potionStackSize = potionStackSize;
        c.totemStackEnabled = totemStackEnabled;
        c.totemStackSize = totemStackSize;
        return c;
    }

    public void clamp() {
        potionStackSize = Math.max(1, Math.min(stackLimit(), potionStackSize));
        totemStackSize = Math.max(1, Math.min(stackLimit(), totemStackSize));
    }

    /** 仅在客户端使用：从文件加载/保存到 config/misaka-mod.json。 */
    public static ModConfig loadFromDisk() {
        return ConfigIO.read();
    }

    public void saveToDisk() {
        clamp();
        ConfigIO.write(this);
    }
}