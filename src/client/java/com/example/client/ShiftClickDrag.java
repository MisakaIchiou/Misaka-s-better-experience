package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

/**
 * Shift + 左键拖拽逐槽快速移动。
 *
 * 26.3 起，窗口打开界面后鼠标事件会被界面接管，MouseHandler 不会再更新
 * 按键按下状态，因此不能再通过轮询判断左键是否按下。改为由
 * ContainerInputMixin 在 mouseDragged 事件里直接驱动。
 */
public class ShiftClickDrag {

    private static Slot lastHoveredSlot = null;

    public static void onDrag(Minecraft mc, Slot hovered) {
        if (mc.player == null || mc.gameMode == null) return;
        if (mc.player.isCreative()) return;

        if (hovered == null || hovered.getItem().isEmpty()) {
            lastHoveredSlot = null;
            return;
        }
        if (hovered == lastHoveredSlot) return;
        lastHoveredSlot = hovered;

        AbstractContainerMenu handler = mc.player.containerMenu;
        int slotIndex = handler.slots.indexOf(hovered);
        if (slotIndex < 0) return;

        mc.gameMode.handleContainerInput(
                handler.containerId, slotIndex, 0,
                ContainerInput.QUICK_MOVE, mc.player);
    }

    /** 松开鼠标或离开界面时清空状态，避免下次拖拽误判。 */
    public static void reset() {
        lastHoveredSlot = null;
    }
}