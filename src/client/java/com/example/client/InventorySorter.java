package com.example.client;

import com.example.inventory.ElytraSlot;
import com.example.inventory.TotemSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerInput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InventorySorter {

    private static final Logger LOGGER = LoggerFactory.getLogger("MisakaMod");

    public static void sortArea(Slot hoveredSlot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        // 创造模式禁用一键整理，把中键留给原版复制物品
        if (mc.player.isCreative()) return;

        AbstractContainerMenu handler = mc.player.containerMenu;
        if (handler == null) return;
        // 光标上拿着收纳袋时不整理：任何一次点击都可能被收纳袋吞入物品
        if (handler.getCarried().getItem() instanceof BundleItem) return;

        List<Slot> slots = getSlotsForArea(handler, hoveredSlot);
        if (slots == null || slots.isEmpty()) return;

        slots = excludeBundles(slots);
        if (slots.isEmpty()) return;

        consolidateItems(mc, handler, slots);
        sortSlots(mc, handler, slots);
        clearCursor(mc, handler, slots);
    }

    public static void sortContainer() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        if (mc.player.isCreative()) return;

        AbstractContainerMenu handler = mc.player.containerMenu;
        if (handler == null) return;
        if (handler.getCarried().getItem() instanceof BundleItem) return;

        List<Slot> containerSlots = getContainerSlots(handler);
        if (containerSlots == null || containerSlots.isEmpty()) return;

        containerSlots = excludeBundles(containerSlots);
        if (containerSlots.isEmpty()) return;

        consolidateItems(mc, handler, containerSlots);
        sortSlots(mc, handler, containerSlots);
        clearCursor(mc, handler, containerSlots);
    }

    /**
     * 收纳袋不参与排序：原版点击槽位时，光标上的收纳袋会把点到的物品吸进去，
     * 所以必须把装有收纳袋的槽位整个排除在点击序列之外。
     */
    private static List<Slot> excludeBundles(List<Slot> slots) {
        List<Slot> result = new ArrayList<>(slots.size());
        for (Slot slot : slots) {
            if (!(slot.getItem().getItem() instanceof BundleItem)) {
                result.add(slot);
            }
        }
        return result;
    }

    private static void clearCursor(Minecraft mc, AbstractContainerMenu handler, List<Slot> safeSlots) {
        if (handler.getCarried().isEmpty()) return;

        // 先放回正在整理的区域
        for (Slot slot : safeSlots) {
            if (slot.getItem().isEmpty()) {
                int absIdx = handler.slots.indexOf(slot);
                clickSlot(mc, handler, absIdx, 0, ContainerInput.PICKUP);
                return;
            }
        }

        // 再找排序区域之外的普通玩家空槽位（不碰合成/装备/附加栏位）
        int fallback = findEmptyPlayerSlot(handler, safeSlots);
        if (fallback >= 0) {
            clickSlot(mc, handler, fallback, 0, ContainerInput.PICKUP);
        }
    }

    /** 可以作为临时放置点的普通玩家槽位（排除合成/装备/副手与模组附加栏位）。 */
    private static boolean isPlainSlot(Slot slot) {
        String className = slot.getClass().getSimpleName();
        if (className.contains("Result") || className.contains("Armor")
                || className.contains("Offhand") || className.contains("Crafting")) {
            return false;
        }
        if (slot instanceof TotemSlot || slot instanceof ElytraSlot) return false;
        return slot.isActive();
    }

    private static List<Slot> getSlotsForArea(AbstractContainerMenu handler, Slot hoveredSlot) {
        int hoveredIdx = handler.slots.indexOf(hoveredSlot);
        if (hoveredIdx == -1) return null;

        if (handler instanceof ChestMenu || handler instanceof ShulkerBoxMenu) {
            int playerSlotStart = getPlayerSlotStart(handler);
            if (hoveredIdx < playerSlotStart) {
                List<Slot> slots = new ArrayList<>();
                for (int i = 0; i < playerSlotStart; i++) {
                    slots.add(handler.slots.get(i));
                }
                return slots;
            } else {
                List<Slot> slots = new ArrayList<>();
                int hotbarStart = handler.slots.size() - 9;
                for (int i = playerSlotStart; i < hotbarStart; i++) {
                    String className = handler.slots.get(i).getClass().getSimpleName();
                    if (className.contains("Result") || className.contains("Armor")
                            || className.contains("Offhand") || className.contains("Crafting")) continue;
                    slots.add(handler.slots.get(i));
                }
                return slots;
            }
        } else if (handler instanceof InventoryMenu) {
            if (hoveredIdx >= 36 && hoveredIdx <= 44) {
                List<Slot> slots = new ArrayList<>();
                for (int i = 36; i <= 44; i++) {
                    slots.add(handler.slots.get(i));
                }
                return slots;
            } else {
                List<Slot> slots = new ArrayList<>();
                for (int i = 9; i < 36; i++) {
                    slots.add(handler.slots.get(i));
                }
                return slots;
            }
        }
        return null;
    }

    private static List<Slot> getContainerSlots(AbstractContainerMenu handler) {
        if (handler instanceof InventoryMenu) {
            List<Slot> slots = new ArrayList<>();
            for (int i = 9; i < 36; i++) {
                slots.add(handler.slots.get(i));
            }
            return slots;
        } else if (handler instanceof ChestMenu || handler instanceof ShulkerBoxMenu) {
            int playerSlotStart = getPlayerSlotStart(handler);
            if (playerSlotStart <= 0) return null;
            List<Slot> slots = new ArrayList<>();
            for (int i = 0; i < playerSlotStart; i++) {
                slots.add(handler.slots.get(i));
            }
            return slots;
        }
        return null;
    }

    private static void consolidateItems(Minecraft mc, AbstractContainerMenu handler, List<Slot> slots) {
        int maxIterations = 200;
        int iterations = 0;
        boolean progress = true;
        while (progress && iterations < maxIterations) {
            progress = false;
            iterations++;
            for (int i = 0; i < slots.size(); i++) {
                ItemStack stackI = slots.get(i).getItem();
                if (stackI.isEmpty() || stackI.getCount() >= stackI.getMaxStackSize()) continue;

                for (int j = i + 1; j < slots.size(); j++) {
                    ItemStack stackJ = slots.get(j).getItem();
                    if (stackJ.isEmpty()) continue;
                    if (!ItemStack.isSameItemSameComponents(stackI, stackJ)) continue;

                    int countI = slots.get(i).getItem().getCount();
                    int maxStack = slots.get(i).getItem().getMaxStackSize();
                    if (countI >= maxStack) break;

                    int absI = handler.slots.indexOf(slots.get(i));
                    int absJ = handler.slots.indexOf(slots.get(j));

                    clickSlot(mc, handler, absJ, 0, ContainerInput.PICKUP);

                    int currentI = slots.get(i).getItem().getCount();
                    if (currentI < maxStack) {
                        clickSlot(mc, handler, absI, 0, ContainerInput.PICKUP);
                    }

                    if (!mc.player.containerMenu.getCarried().isEmpty()) {
                        clickSlot(mc, handler, absJ, 0, ContainerInput.PICKUP);
                    }
                    progress = true;
                }
            }
        }
    }

    private static int findEmptyInSlots(List<Slot> slots) {
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).getItem().isEmpty()) return i;
        }
        return -1;
    }

    private static void sortSlots(Minecraft mc, AbstractContainerMenu handler, List<Slot> slots) {
        List<ItemStack> items = new ArrayList<>();
        for (Slot slot : slots) {
            if (!slot.getItem().isEmpty()) {
                items.add(slot.getItem().copy());
            }
        }
        if (items.size() <= 1) return;

        items.sort(Comparator
                .comparing((ItemStack s) -> s.getHoverName().getString())
                .thenComparingInt(ItemStack::getDamageValue));

        int emptyPlayerSlot = findEmptyPlayerSlot(handler, slots);
        int maxSwaps = 200;
        int swaps = 0;

        for (int i = 0; i < slots.size() && swaps < maxSwaps; i++) {
            ItemStack current = slots.get(i).getItem();
            ItemStack target = i < items.size() ? items.get(i) : ItemStack.EMPTY;

            if (stacksMatch(current, target)) continue;

            if (!target.isEmpty()) {
                int sourceIdx = findStackInSlots(slots, target, i + 1);
                if (sourceIdx == -1) continue;

                int absI = handler.slots.indexOf(slots.get(i));
                int absSource = handler.slots.indexOf(slots.get(sourceIdx));

                if (current.isEmpty()) {
                    if (emptyPlayerSlot >= 0) {
                        clickSlot(mc, handler, emptyPlayerSlot, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, absSource, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, absI, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, emptyPlayerSlot, 0, ContainerInput.PICKUP);
                    } else {
                        clickSlot(mc, handler, absSource, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, absI, 0, ContainerInput.PICKUP);
                        if (absI != absSource) {
                            clickSlot(mc, handler, absSource, 0, ContainerInput.PICKUP);
                        }
                    }
                } else {
                    if (emptyPlayerSlot >= 0) {
                        clickSlot(mc, handler, emptyPlayerSlot, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, absI, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, absSource, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, absI, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, emptyPlayerSlot, 0, ContainerInput.PICKUP);
                    } else {
                        clickSlot(mc, handler, absI, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, absSource, 0, ContainerInput.PICKUP);
                        clickSlot(mc, handler, absI, 0, ContainerInput.PICKUP);
                    }
                }
                swaps++;
            } else {
                if (!current.isEmpty() && emptyPlayerSlot >= 0) {
                    int absI = handler.slots.indexOf(slots.get(i));
                    clickSlot(mc, handler, emptyPlayerSlot, 0, ContainerInput.PICKUP);
                    clickSlot(mc, handler, absI, 0, ContainerInput.PICKUP);
                    clickSlot(mc, handler, emptyPlayerSlot, 0, ContainerInput.PICKUP);
                    swaps++;
                }
            }
        }
        if (swaps >= maxSwaps) {
            LOGGER.warn("Sort hit max swaps ({}), stopping", maxSwaps);
        }
    }

    private static int getPlayerSlotStart(AbstractContainerMenu handler) {
        if (handler instanceof ChestMenu chestMenu) {
            return chestMenu.getRowCount() * 9;
        }
        if (handler instanceof ShulkerBoxMenu) {
            return 27;
        }
        for (int i = 0; i < handler.slots.size(); i++) {
            String className = handler.slots.get(i).getClass().getSimpleName();
            if (className.contains("Result") || className.contains("Armor") || className.contains("Offhand")) {
                return i;
            }
        }
        return handler.slots.size();
    }

    private static int findEmptyPlayerSlot(AbstractContainerMenu handler, List<Slot> slots) {
        // 临时槽位必须来自玩家背包/快捷栏，且不能落在待排序区域内
        int start;
        int end;
        if (handler instanceof InventoryMenu) {
            start = 9;
            end = 45;
        } else if (handler instanceof ChestMenu || handler instanceof ShulkerBoxMenu) {
            start = getPlayerSlotStart(handler);
            end = handler.slots.size();
        } else {
            return -1;
        }

        Set<Slot> sorted = new HashSet<>(slots);
        for (int i = end - 1; i >= start; i--) {
            Slot slot = handler.slots.get(i);
            if (sorted.contains(slot)) continue;
            if (!isPlainSlot(slot)) continue;
            if (slot.getItem().isEmpty()) return i;
        }
        return -1;
    }

    private static int findStackInSlots(List<Slot> slots, ItemStack target, int fromIndex) {
        for (int i = fromIndex; i < slots.size(); i++) {
            if (ItemStack.isSameItemSameComponents(slots.get(i).getItem(), target)
                    && !slots.get(i).getItem().isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    private static boolean stacksMatch(ItemStack a, ItemStack b) {
        if (a.isEmpty() && b.isEmpty()) return true;
        if (a.isEmpty() || b.isEmpty()) return false;
        return ItemStack.isSameItemSameComponents(a, b) && a.getCount() == b.getCount();
    }

    private static void clickSlot(Minecraft mc, AbstractContainerMenu handler,
                                   int slotId, int button, ContainerInput actionType) {
        if (mc.gameMode == null) return;
        mc.gameMode.handleContainerInput(handler.containerId, slotId, button, actionType, mc.player);
    }
}
