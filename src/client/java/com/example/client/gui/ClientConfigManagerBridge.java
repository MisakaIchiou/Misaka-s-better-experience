package com.example.client.gui;

import com.example.client.config.ClientConfigManager;
import com.example.config.ModConfig;

/**
 * 设置页与配置管理之间的桥。
 *
 * 独立成一个类，避免 gui 包直接依赖 config 包的内部实现细节，
 * 也让"改配置"只有一条路径：内存 + 文件 + 服务端同步。
 */
final class ClientConfigManagerBridge {

    private ClientConfigManagerBridge() {
    }

    static void save(ModConfig config) {
        ClientConfigManager.set(config);
    }
}