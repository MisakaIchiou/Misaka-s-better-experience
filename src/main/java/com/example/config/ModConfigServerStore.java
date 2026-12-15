package com.example.config;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * 服务端统一配置入口。
 *
 * 多人游戏里不再按玩家保存各自的配置，而是所有玩家共用一份：
 *  - 单机 / 局域网（集成服务器与房主客户端同进程）：以房主的客户端配置为准；
 *  - 专用服务器：以服务端目录下的 config/misaka-mod.json 为准（启动时加载）。
 *
 * 两种情况在进程内都保存在 {@link ClientConfigHolder} 中：专用服务器上它就是
 * 服务端加载的文件配置，集成服务器上它就是房主当前的客户端配置。
 * 专用服务器的玩家登录后会收到 ConfigSyncPacket，客户端据此切换成同一份配置。
 */
public final class ModConfigServerStore {

    private ModConfigServerStore() {
    }

    public static void register() {
        // 配置已不再按玩家保存，无需注册玩家数据清理逻辑
    }

    /** 服务端当前生效的统一配置。 */
    public static ModConfig get() {
        return ClientConfigHolder.get();
    }

    public static ModConfig get(ServerPlayer player) {
        return get();
    }

    /** 供槽位等只能拿到 Player 的地方使用。 */
    public static ModConfig get(Player player) {
        return get();
    }

    public static void clear() {
        // 统一配置随进程生命周期存在，无需清理
    }
}
