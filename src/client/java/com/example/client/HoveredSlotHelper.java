package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

import java.lang.reflect.Field;

/**
 * 悬浮槽位读取与排序入口。
 *
 * 26.3 中 hoveredSlot 字段仍在，但只在每帧 extractContents 时按鼠标位置刷新；
 * 鼠标事件里取到的可能是上一帧的值，所以缓存字段并额外用界面自带的
 * getHoveredSlot 兜底，按当前鼠标位置实时计算。
 */
public final class HoveredSlotHelper {

    private static Field hoveredSlotField;

    private HoveredSlotHelper() {
    }

    public static Slot get(Minecraft mc) {
        if (!(mc.gui.screen() instanceof AbstractContainerScreen<?> screen)) return null;

        if (hoveredSlotField == null) {
            try {
                hoveredSlotField = AbstractContainerScreen.class.getDeclaredField("hoveredSlot");
                hoveredSlotField.setAccessible(true);
            } catch (Exception e) {
                return null;
            }
        }

        try {
            Slot cached = (Slot) hoveredSlotField.get(screen);
            if (cached != null) return cached;
        } catch (Exception ignored) {
        }

        try {
            var m = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot", double.class, double.class);
            m.setAccessible(true);
            return (Slot) m.invoke(screen, mc.mouseHandler.xpos(), mc.mouseHandler.ypos());
        } catch (Exception e) {
            return null;
        }
    }

    /** 中键整理：优先整理悬浮区域，没有悬浮则整理整个容器。 */
    public static void sort(Minecraft mc) {
        Slot hovered = get(mc);
        if (hovered != null) {
            InventorySorter.sortArea(hovered);
        } else {
            InventorySorter.sortContainer();
        }
    }
}