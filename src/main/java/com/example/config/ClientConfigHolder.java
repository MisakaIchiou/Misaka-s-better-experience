package com.example.config;

/**
 * 当前进程内生效的统一配置持有者。
 *
 *  - 单机/局域网房主：这里就是房主的客户端配置（集成服务器与客户端同进程）；
 *  - 专用服务器：这里就是服务端启动时加载的 config/misaka-mod.json；
 *  - 远程客户端：进服后由服务端下发 ConfigSyncPacket 覆盖，
 *    断开连接时 ClientConfigManager 会恢复成本地文件配置。
 *
 * 槽位、堆叠上限等逻辑都读这一份，保证多人游戏里所有玩家一致。
 */
public final class ClientConfigHolder {

    private static volatile ModConfig current = new ModConfig();

    private ClientConfigHolder() {
    }

    public static ModConfig get() {
        return current;
    }

    public static void set(ModConfig config) {
        config.clamp();
        current = config;
    }
}