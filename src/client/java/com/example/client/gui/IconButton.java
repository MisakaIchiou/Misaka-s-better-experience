package com.example.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/**
 * 主界面上的方形设置按钮。
 *
 * 20x20 里放不下完整标题，也不使用贴图（贴图路径或 UV 稍有偏差就会画成白块），
 * 直接用居中的大写字母 M 作为标识。
 */
public class IconButton extends Button {

    private static final String GLYPH = "M";

    public IconButton(int x, int y, int size, OnPress onPress) {
        super(x, y, size, size, Component.empty(), onPress, DEFAULT_NARRATION);
        setTooltip(Tooltip.create(Component.translatable("screen.misaka-mod.config.entry")));
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int centerX = this.getX() + this.getWidth() / 2;
        // 字号高度约 9px，往上偏移 4px 让字在方框里垂直居中
        int centerY = this.getY() + this.getHeight() / 2 - 4;
        graphics.centeredText(
                net.minecraft.client.Minecraft.getInstance().font,
                Component.literal(GLYPH),
                centerX, centerY, 0xFFFFFFFF);
    }
}