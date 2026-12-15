package com.example.client.gui;

import com.example.client.config.ClientConfigManager;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * 在主界面「开始游戏」左侧放一个方形设置按钮。
 *
 * 挂在 AFTER_INIT 上，而每次窗口缩放都会重新 init，
 * 所以必须做幂等判断，否则按钮会越变越多。
 */
public final class ConfigScreenHook {

    private static final int SIZE = 20;
    private static final int GAP = 8;

    private ConfigScreenHook() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof TitleScreen)) return;

            var widgets = Screens.getWidgets(screen);

            // 幂等保护：已经加过就不再重复添加，防止缩放后出现两个
            for (var widget : widgets) {
                if (widget instanceof IconButton) {
                    return;
                }
            }

            // 以「单人游戏」按钮为锚点，放在它左侧并保持同一水平线
            Button anchor = findSingleplayer(widgets);

            int x = anchor != null ? anchor.getX() - SIZE - GAP : scaledWidth / 2 - 100 - SIZE - GAP;
            int y = anchor != null ? anchor.getY() + (anchor.getHeight() - SIZE) / 2 : scaledHeight / 4 + 48;

            widgets.add(new IconButton(x, y, SIZE,
                    b -> client.gui.setScreen(new ModConfigScreen(
                            screen,
                            ClientConfigManager.get()))));
        });
    }

    private static Button findSingleplayer(java.util.List<net.minecraft.client.gui.components.AbstractWidget> widgets) {
        for (var widget : widgets) {
            if (widget instanceof Button button
                    && button.getMessage().getContents() instanceof TranslatableContents t
                    && "menu.singleplayer".equals(t.getKey())) {
                return button;
            }
        }
        return null;
    }
}