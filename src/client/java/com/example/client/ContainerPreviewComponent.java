package com.example.client;

import com.example.ContainerPreviewData;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 容器预览组件（tooltip 用）。
 *
 * 布局规则：内容区四周留白等宽，格子之间用 SLOT_SIZE 等距排布，
 * 不再出现"右边/下边多一截"的错位。
 */
public class ContainerPreviewComponent implements ClientTooltipComponent {

    private static final int COLS = 9;
    private static final int ROWS = 3;
    private static final int SLOT_SIZE = 18;
    private static final int PADDING = 4;

    private final List<ItemStack> items;
    /** 底色（潜影盒按染色取色），-1 表示用默认深色。 */
    private final int tint;

    public ContainerPreviewComponent(ContainerPreviewData data) {
        this(data, -1);
    }

    public ContainerPreviewComponent(ContainerPreviewData data, int tint) {
        this.items = data.getItems();
        this.tint = tint;
    }

    @Override
    public int getHeight(Font font) {
        return ROWS * SLOT_SIZE + PADDING * 2;
    }

    @Override
    public int getWidth(Font font) {
        return COLS * SLOT_SIZE + PADDING * 2;
    }

    @Override
    public void extractText(GuiGraphicsExtractor graphics, Font font, int x, int y) {
    }

    @Override
    public void extractImage(Font font, int x, int y, int w, int h, GuiGraphicsExtractor graphics) {
        int width = getWidth(font);
        int height = getHeight(font);

        // 外框：与内容四边等宽（都是 PADDING）
        int background = tint == -1 ? 0xC0101010 : darken(tint);
        graphics.fill(x, y, x + width, y + height, background);

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int idx = row * COLS + col;
                int slotX = x + PADDING + col * SLOT_SIZE;
                int slotY = y + PADDING + row * SLOT_SIZE;

                // 每格固定 16x16，剩余 2px 作为格间距，四边留白一致
                graphics.fill(slotX, slotY, slotX + 16, slotY + 16,
                        tint == -1 ? 0x40FFFFFF : lighten(tint));

                if (idx < items.size() && !items.get(idx).isEmpty()) {
                    ItemStack stack = items.get(idx);
                    graphics.item(stack, slotX, slotY, idx);
                    graphics.itemDecorations(font, stack, slotX, slotY);
                }
            }
        }
    }

    private static int darken(int argb) {
        int r = (int) (((argb >> 16) & 0xFF) * 0.75);
        int g = (int) (((argb >> 8) & 0xFF) * 0.75);
        int b = (int) ((argb & 0xFF) * 0.75);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int lighten(int argb) {
        int r = Math.min(255, (int) (((argb >> 16) & 0xFF) * 1.25) + 30);
        int g = Math.min(255, (int) (((argb >> 8) & 0xFF) * 1.25) + 30);
        int b = Math.min(255, (int) ((argb & 0xFF) * 1.25) + 30);
        return 0x60000000 | (r << 16) | (g << 8) | b;
    }
}