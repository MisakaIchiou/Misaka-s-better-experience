package com.example.client.gui;

import com.example.config.ModConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 模组设置页（主界面入口，用于修改单机/开房时的本地配置）。
 *
 * 每次改动都会走 ClientConfigManager.set(...)，同时更新内存配置与本地文件；
 * 进入多人游戏后生效的是房主/服务器下发的统一配置，本页的本地值不再覆盖服务端。
 */
public class ModConfigScreen extends Screen {

    private final Screen parent;
    private final ModConfig config;

    private static final int ROW_HEIGHT = 24;
    private static final int WIDGET_WIDTH = 220;

    public ModConfigScreen(Screen parent, ModConfig config) {
        super(Component.translatable("screen.misaka-mod.config.title"));
        this.parent = parent;
        // 直接操作同一份配置对象，避免副本不同步
        this.config = config;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 4;
        int x = centerX - WIDGET_WIDTH / 2;

        this.addRenderableWidget(CycleButton.onOffBuilder(config.elytraSlotEnabled)
                .create(x, y, WIDGET_WIDTH, 20,
                        Component.translatable("config.misaka-mod.elytra_slot"),
                        (button, value) -> {
                            config.elytraSlotEnabled = value;
                            commit();
                        }));
        y += ROW_HEIGHT;

        this.addRenderableWidget(CycleButton.onOffBuilder(config.totemSlotEnabled)
                .create(x, y, WIDGET_WIDTH, 20,
                        Component.translatable("config.misaka-mod.totem_slot"),
                        (button, value) -> {
                            config.totemSlotEnabled = value;
                            commit();
                        }));
        y += ROW_HEIGHT;

        this.addRenderableWidget(CycleButton.onOffBuilder(config.potionStackEnabled)
                .create(x, y, WIDGET_WIDTH, 20,
                        Component.translatable("config.misaka-mod.potion_stack"),
                        (button, value) -> {
                            config.potionStackEnabled = value;
                            commit();
                        }));
        y += ROW_HEIGHT;

        this.addRenderableWidget(Button.builder(stackLabel("config.misaka-mod.potion_stack_size", config.potionStackSize),
                        b -> {
                            config.potionStackSize = nextStackSize(config.potionStackSize);
                            b.setMessage(stackLabel("config.misaka-mod.potion_stack_size", config.potionStackSize));
                            commit();
                        })
                .bounds(x, y, WIDGET_WIDTH, 20).build());
        y += ROW_HEIGHT;

        this.addRenderableWidget(CycleButton.onOffBuilder(config.totemStackEnabled)
                .create(x, y, WIDGET_WIDTH, 20,
                        Component.translatable("config.misaka-mod.totem_stack"),
                        (button, value) -> {
                            config.totemStackEnabled = value;
                            commit();
                        }));
        y += ROW_HEIGHT;

        this.addRenderableWidget(Button.builder(stackLabel("config.misaka-mod.totem_stack_size", config.totemStackSize),
                        b -> {
                            config.totemStackSize = nextStackSize(config.totemStackSize);
                            b.setMessage(stackLabel("config.misaka-mod.totem_stack_size", config.totemStackSize));
                            commit();
                        })
                .bounds(x, y, WIDGET_WIDTH, 20).build());
        y += ROW_HEIGHT + 12;

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds(x, y, WIDGET_WIDTH, 20).build());
    }

    private static Component stackLabel(String key, int value) {
        return Component.translatable(key).append(": ").append(String.valueOf(value));
    }

    private static int nextStackSize(int current) {
        int[] steps = {1, 8, 16, 32, 64, 99};
        for (int i = 0; i < steps.length; i++) {
            if (steps[i] == current) {
                return steps[(i + 1) % steps.length];
            }
        }
        return 16;
    }

    private void commit() {
        config.clamp();
        // 这是关键：统一走 Manager，内存/文件/服务端三处一起更新
        ClientConfigManagerBridge.save(config);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        commit();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}