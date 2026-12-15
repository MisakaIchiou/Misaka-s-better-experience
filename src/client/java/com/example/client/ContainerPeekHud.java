package com.example.client;

import com.example.network.ContainerStats;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * 准星旁的容器内容浮层。
 *
 * 显示效果沿用 tooltip 预览的样式：16px 格子 + 半透明/染色底 + 物品与数量角标，
 * 布局与底色由 {@link ContainerPeekStyle} 按方块类型给出；
 * 熔炉类额外绘制原版烧制进度（火焰 + 箭头）与方块名称，
 * 酿造台额外绘制原版燃料条、酿造进度条与气泡。
 * 挂在准星之后绘制，因此只在按住按键时出现。
 */
public class ContainerPeekHud implements HudElement {

    private static final Identifier ID = Identifier.fromNamespaceAndPath("misaka-mod", "container_peek");
    private static final int SLOT_PIXELS = 16;
    private static final int PADDING = 4;
    /** 熔炉类标题占用的高度。 */
    private static final int TITLE_HEIGHT = 12;
    private static final int TITLE_COLOR = 0xFF404040;

    // 原版进度图标所在界面贴图
    private static final Identifier FURNACE_TEXTURE =
            Identifier.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final Identifier BLAST_FURNACE_TEXTURE =
            Identifier.withDefaultNamespace("textures/gui/container/blast_furnace.png");
    private static final Identifier SMOKER_TEXTURE =
            Identifier.withDefaultNamespace("textures/gui/container/smoker.png");
    private static final Identifier BREWING_STAND_TEXTURE =
            Identifier.withDefaultNamespace("textures/gui/container/brewing_stand.png");

    // 原版进度 sprite
    private static final Identifier FURNACE_LIT_SPRITE =
            Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final Identifier FURNACE_BURN_SPRITE =
            Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final Identifier BLAST_FURNACE_LIT_SPRITE =
            Identifier.withDefaultNamespace("container/blast_furnace/lit_progress");
    private static final Identifier BLAST_FURNACE_BURN_SPRITE =
            Identifier.withDefaultNamespace("container/blast_furnace/burn_progress");
    private static final Identifier SMOKER_LIT_SPRITE =
            Identifier.withDefaultNamespace("container/smoker/lit_progress");
    private static final Identifier SMOKER_BURN_SPRITE =
            Identifier.withDefaultNamespace("container/smoker/burn_progress");
    private static final Identifier BREWING_FUEL_SPRITE =
            Identifier.withDefaultNamespace("container/brewing_stand/fuel_length");
    private static final Identifier BREWING_PROGRESS_SPRITE =
            Identifier.withDefaultNamespace("container/brewing_stand/brew_progress");
    private static final Identifier BREWING_BUBBLES_SPRITE =
            Identifier.withDefaultNamespace("container/brewing_stand/bubbles");

    /** 与原版 BrewingStandScreen 相同的每个酿造阶段气泡高度。 */
    private static final int[] BUBBLE_LENGTHS = {29, 24, 20, 16, 11, 6, 0};

    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, ID, new ContainerPeekHud());
    }

    private ContainerPeekHud() {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.gui.screen() != null) return;
        if (!PeekKeyHandler.isDown()) return;

        List<ItemStack> items = ContainerPeekHandler.currentItems();
        if (items == null || items.isEmpty()) return;

        ContainerPeekStyle.Layout layout = ContainerPeekHandler.currentLayout();
        if (layout == null || layout.width() <= 0 || layout.height() <= 0) return;

        BlockState state = ContainerPeekHandler.currentState();
        if (state == null) return;

        // 熔炉类在顶部显示方块名称（原版语言文件，自动跟随游戏语言）
        Component title = state.getBlock() instanceof AbstractFurnaceBlock ? state.getBlock().getName() : null;
        int titleWidth = title == null ? 0 : mc.font.width(title);
        int titleHeight = title == null ? 0 : TITLE_HEIGHT;
        int contentWidth = title == null ? layout.width() : Math.max(layout.width(), titleWidth + 6);

        // 外框尺寸：标题区 + 内容区 + 四周等宽留白
        int panelWidth = contentWidth + PADDING * 2;
        int panelHeight = titleHeight + layout.height() + PADDING * 2;

        // 放在准星右下方，避免挡住准星本身
        int screenW = graphics.guiWidth();
        int screenH = graphics.guiHeight();
        int originX = screenW / 2 + 10;
        int originY = screenH / 2 + 10;

        // 贴边时翻到另一侧
        if (originX + panelWidth > screenW - 4) {
            originX = screenW / 2 - 10 - panelWidth;
        }
        if (originY + panelHeight > screenH - 4) {
            originY = screenH / 2 - 10 - panelHeight;
        }
        // 防止翻到负坐标
        originX = Math.max(4, originX);
        originY = Math.max(4, originY);

        int tint = ContainerPeekHandler.currentTint();
        if (tint == -1) {
            tint = ContainerPeekStyle.DEFAULT_TINT;
        }
        // 石质机器直接使用原版 GUI 的浅灰底，让原版进度图标自带的底色与面板融合
        int background = ContainerPeekStyle.isStoneMachine(state) ? tint : darken(tint);
        int slotTint = lighten(tint);

        graphics.fill(originX, originY, originX + panelWidth, originY + panelHeight, background);

        // 内容区（标题下方），如果标题比布局宽则水平居中
        int contentX = originX + PADDING + (contentWidth - layout.width()) / 2;
        int contentY = originY + PADDING + titleHeight;

        // 熔炉类与酿造台直接铺原版 GUI 背景（格子边框、空进度条、酿造台图标等），
        // 这样进度图标和槽位外观都与打开原版界面时一致。
        boolean vanillaSlots = false;
        if (state.getBlock() instanceof AbstractFurnaceBlock) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, furnaceTexture(state),
                    contentX - 1, contentY - 1, 55.0F, 16.0F, 80, 56, 256, 256);
            vanillaSlots = true;
        } else if (state.getBlock() instanceof BrewingStandBlock) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, BREWING_STAND_TEXTURE,
                    contentX - 1, contentY - 1, 16.0F, 13.0F, 105, 64, 256, 256);
            vanillaSlots = true;
        }

        if (title != null) {
            int titleX = originX + PADDING + (contentWidth - titleWidth) / 2;
            int titleY = originY + PADDING + 2;
            graphics.text(mc.font, title, titleX, titleY, TITLE_COLOR, false);
        }

        ContainerStats stats = ContainerPeekHandler.currentStats();
        if (stats != null) {
            if (state.getBlock() instanceof AbstractFurnaceBlock) {
                renderFurnaceProgress(graphics, state, stats, contentX, contentY);
            } else if (state.getBlock() instanceof BrewingStandBlock) {
                renderBrewingProgress(graphics, stats, contentX, contentY);
            }
        }

        for (ContainerPeekStyle.SlotPos slot : layout.slots()) {
            int itemIndex = slot.itemIndex();
            if (itemIndex < 0 || itemIndex >= items.size()) continue;

            int slotX = contentX + slot.x();
            int slotY = contentY + slot.y();
            if (!vanillaSlots) {
                graphics.fill(slotX, slotY, slotX + SLOT_PIXELS, slotY + SLOT_PIXELS, slotTint);
            }

            ItemStack stack = items.get(itemIndex);
            if (!stack.isEmpty()) {
                graphics.item(stack, slotX, slotY, itemIndex);
                graphics.itemDecorations(mc.font, stack, slotX, slotY);
            }
        }
    }

    private static Identifier furnaceTexture(BlockState state) {
        if (state.getBlock() instanceof BlastFurnaceBlock) {
            return BLAST_FURNACE_TEXTURE;
        }
        if (state.getBlock() instanceof SmokerBlock) {
            return SMOKER_TEXTURE;
        }
        return FURNACE_TEXTURE;
    }

    /**
     * 绘制熔炉/高炉/烟熏炉的燃料火焰与烧制进度。
     * 裁剪方式与坐标均照原版 AbstractFurnaceScreen，保证进度与原版界面一致；
     * 空进度槽已包含在上方铺设的原版 GUI 背景里。
     */
    private static void renderFurnaceProgress(GuiGraphicsExtractor graphics, BlockState state,
                                              ContainerStats stats, int x, int y) {
        Identifier litSprite;
        Identifier burnSprite;
        if (state.getBlock() instanceof BlastFurnaceBlock) {
            litSprite = BLAST_FURNACE_LIT_SPRITE;
            burnSprite = BLAST_FURNACE_BURN_SPRITE;
        } else if (state.getBlock() instanceof SmokerBlock) {
            litSprite = SMOKER_LIT_SPRITE;
            burnSprite = SMOKER_BURN_SPRITE;
        } else {
            litSprite = FURNACE_LIT_SPRITE;
            burnSprite = FURNACE_BURN_SPRITE;
        }

        int flameX = x + ContainerPeekStyle.FURNACE_FLAME_X;
        int flameY = y + ContainerPeekStyle.FURNACE_FLAME_Y;
        int arrowX = x + ContainerPeekStyle.FURNACE_ARROW_X;
        int arrowY = y + ContainerPeekStyle.FURNACE_ARROW_Y;

        // 燃料火焰进度
        if (stats.litTime() > 0) {
            int duration = stats.litDuration() != 0 ? stats.litDuration() : 200;
            float litProgress = Mth.clamp((float) stats.litTime() / (float) duration, 0.0F, 1.0F);
            int litHeight = Mth.ceil(litProgress * 13.0F) + 1;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, litSprite,
                    14, 14, 0, 14 - litHeight,
                    flameX, flameY + 14 - litHeight, 14, litHeight);
        }

        // 烧制进度箭头
        float burnProgress = (stats.cookingTotalTime() != 0 && stats.cookingProgress() != 0)
                ? Mth.clamp((float) stats.cookingProgress() / (float) stats.cookingTotalTime(), 0.0F, 1.0F)
                : 0.0F;
        int burnWidth = Mth.ceil(burnProgress * 24.0F);
        if (burnWidth > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, burnSprite,
                    24, 16, 0, 0,
                    arrowX, arrowY, burnWidth, 16);
        }
    }

    /**
     * 绘制酿造台的燃料条、酿造进度条与气泡，公式和裁剪方式照原版 BrewingStandScreen。
     */
    private static void renderBrewingProgress(GuiGraphicsExtractor graphics, ContainerStats stats, int x, int y) {
        int fuelX = x + ContainerPeekStyle.BREWING_FUEL_X;
        int fuelY = y + ContainerPeekStyle.BREWING_FUEL_Y;
        int progressX = x + ContainerPeekStyle.BREWING_PROGRESS_X;
        int progressY = y + ContainerPeekStyle.BREWING_PROGRESS_Y;
        int bubblesX = x + ContainerPeekStyle.BREWING_BUBBLES_X;

        // 空燃料条、空进度条、空气泡已包含在铺设的原版 GUI 背景里

        // 燃料条
        int totalFuel = stats.totalBrewFuel();
        int fuelWidth = totalFuel > 0
                ? Mth.clamp(Mth.positiveCeilDiv(18 * stats.brewFuel(), totalFuel), 0, 18)
                : 0;
        if (fuelWidth > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BREWING_FUEL_SPRITE,
                    18, 4, 0, 0,
                    fuelX, fuelY, fuelWidth, 4);
        }

        // 酿造进度与气泡
        int brewTime = stats.brewTime();
        int totalBrewTime = stats.totalBrewTime();
        if (brewTime > 0 && totalBrewTime > 0) {
            int progressHeight = (int) (28.0F * (1.0F - (float) brewTime / (float) totalBrewTime));
            if (progressHeight > 0) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BREWING_PROGRESS_SPRITE,
                        9, 28, 0, 0,
                        progressX, progressY, 9, progressHeight);
            }

            int bubbleHeight = BUBBLE_LENGTHS[brewTime / 2 % 7];
            if (bubbleHeight > 0) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BREWING_BUBBLES_SPRITE,
                        12, 29, 0, 29 - bubbleHeight,
                        bubblesX, y + ContainerPeekStyle.BREWING_BUBBLES_BOTTOM_Y - bubbleHeight,
                        12, bubbleHeight);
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
