package com.example.client.mixin;

import com.example.client.HoveredSlotHelper;
import com.example.client.ShiftClickDrag;
import com.example.client.SortKeyHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 26.3 中界面打开后鼠标事件由界面接管，全局按键与按键状态轮询都拿不到点击，
 * 因此中键整理、Shift+左键拖拽改在这里直接处理。
 */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerInputMixin {

    /** 中键：整理悬浮区域；没有悬浮则整理整个容器。 */
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void misaka$onMouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (!SortKeyHandler.isSortButton(event.button())) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        // 创造模式下中键是原版的复制物品（pick block），不能拦截；
        // 创造模式背包和创造模式下打开的容器都保持原版行为。
        if (mc.player.isCreative()) return;
        HoveredSlotHelper.sort(mc);
        cir.setReturnValue(true);
    }

    /** 按住 Shift 左键拖动：经过的槽位逐个快速移动。 */
    @Inject(method = "mouseDragged", at = @At("HEAD"))
    private void misaka$onMouseDragged(MouseButtonEvent event, double dragX, double dragY, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return;
        if (!event.hasShiftDown()) return;
        Minecraft mc = Minecraft.getInstance();
        ShiftClickDrag.onDrag(mc, HoveredSlotHelper.get(mc));
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void misaka$onMouseReleased(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        ShiftClickDrag.reset();
    }
}