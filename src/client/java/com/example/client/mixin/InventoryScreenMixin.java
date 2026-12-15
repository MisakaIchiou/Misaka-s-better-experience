package com.example.client.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {

    /** 背包界面背景的标准底色（原版背包图该区域用的是这个灰）。 */
    private static final int BACKGROUND = 0xFFC6C6C6;

    @Inject(method = "extractBackground", at = @At("RETURN"))
    private void drawTotemSlotBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        InventoryScreen screen = (InventoryScreen)(Object)this;
        int leftPos, topPos;
        try {
            var f1 = AbstractContainerScreen.class.getDeclaredField("leftPos");
            f1.setAccessible(true);
            leftPos = f1.getInt(screen);
            var f2 = AbstractContainerScreen.class.getDeclaredField("topPos");
            f2.setAccessible(true);
            topPos = f2.getInt(screen);
        } catch (Exception e) {
            return;
        }

        if (screen.getMenu().slots.size() > 46) {
            Slot totemSlot = screen.getMenu().slots.get(46);
            int x = leftPos + totemSlot.x;
            int y = topPos + totemSlot.y;

            if (totemSlot.isActive()) {
                graphics.blitSprite(
                    net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    net.minecraft.resources.Identifier.withDefaultNamespace("container/slot"),
                    x - 1, y - 1, 18, 18
                );
            } else {
                // 关闭时原版背景贴图上仍画着这个格子，用背包底色盖掉
                graphics.fill(x - 1, y - 1, x + 17, y + 17, BACKGROUND);
            }
        }

        if (screen.getMenu().slots.size() > 47) {
            Slot elytraSlot = screen.getMenu().slots.get(47);
            int x = leftPos + elytraSlot.x;
            int y = topPos + elytraSlot.y;

            if (elytraSlot.isActive()) {
                graphics.blitSprite(
                    net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    net.minecraft.resources.Identifier.withDefaultNamespace("container/slot"),
                    x - 1, y - 1, 18, 18
                );
            } else {
                graphics.fill(x - 1, y - 1, x + 17, y + 17, BACKGROUND);
            }
        }
    }
}
