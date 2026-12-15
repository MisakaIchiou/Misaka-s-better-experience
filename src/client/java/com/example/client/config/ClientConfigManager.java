package com.example.client.config;

import com.example.config.ClientConfigHolder;
import com.example.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

/**
 * 客户端配置管理：加载本地文件、保存，并接收服务端统一下发的配置。
 *
 * 本地文件只作为单机/局域网房主的配置来源；连接远程服务器后，
 * 生效配置由服务端下发覆盖（见 applyServerConfig），断开时恢复本地文件。
 */
public final class ClientConfigManager {

    private static ModConfig config = new ModConfig();

    private ClientConfigManager() {
    }

    public static void init() {
        config = ModConfig.loadFromDisk();
        ClientConfigHolder.set(config);

        // 退出服务器时恢复本地配置，避免服务器设置残留到下一次单机
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            config = ModConfig.loadFromDisk();
            ClientConfigHolder.set(config);
        });
    }

    public static ModConfig get() {
        return config;
    }

    public static void set(ModConfig newConfig) {
        newConfig.clamp();
        config = newConfig;
        ClientConfigHolder.set(config);
        config.saveToDisk();
    }

    /** 保存到本地文件（仅单机/房主配置使用）。 */
    public static void save() {
        config.clamp();
        ClientConfigHolder.set(config);
        config.saveToDisk();
    }

    /**
     * 应用服务端下发的统一配置。
     *
     * 只改当前生效配置，不写本地文件，也不修改 settings 界面持有的本地对象；
     * 这样多人游戏里所有客户端（包括非房主）的堆叠上限、栏位开关都与
     * 房主/服务器保持一致。
     */
    public static void applyServerConfig(ModConfig serverConfig) {
        serverConfig.clamp();
        ClientConfigHolder.set(serverConfig);
    }
}
