package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * 准星查看容器的按键（默认 Shift，可在按键设置里改）。
 */
public final class PeekKeyHandler {

    public static final String KEY_NAME = "key.misaka-mod.peek_container";
    private static KeyMapping peekKey;

    private PeekKeyHandler() {
    }

    public static void register(KeyMapping.Category category) {
        peekKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                KEY_NAME,
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_LSHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            // 打开界面时不参与
            if (client.gui.screen() != null) {
                ContainerPeekHandler.clear();
                return;
            }
            // 没按住按键时不必读取，也避免持续发包
            if (!peekKey.isDown()) {
                ContainerPeekHandler.clear();
                return;
            }
            ContainerPeekHandler.tick(client);
        });
    }

    public static boolean isDown() {
        return peekKey != null && peekKey.isDown();
    }

    public static KeyMapping mapping() {
        return peekKey;
    }
}