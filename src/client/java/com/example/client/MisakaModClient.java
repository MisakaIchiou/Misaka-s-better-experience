package com.example.client;

import com.example.client.config.ClientConfigManager;
import com.example.client.gui.ConfigScreenHook;
import com.example.client.network.ClientNetworkHandler;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;

public class MisakaModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 配置要在最前面：槽位与堆叠逻辑依赖它
        ClientConfigManager.init();

        // 按键分类只能注册一次，两个按键共用
        KeyMapping.Category category = SortKeyHandler.category();
        SortKeyHandler.register(category);
        PeekKeyHandler.register(category);

        ContainerPeekHud.register();
        ClientNetworkHandler.register();
        ConfigScreenHook.register();
    }
}