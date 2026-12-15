package com.example.client;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CopperChestBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * 准星容器预览的布局与配色。
 *
 * 布局按方块类型生成：普通容器默认 9 列网格（漏斗 5×1、箱子 9×3），
 * 发射器/投掷器为 3×3，熔炉类为“输入竖两格 + 右侧输出”，
 * 酿造台为“上方燃料/材料 + 下方三格药水”。
 */
public final class ContainerPeekStyle {

    /** 默认窗口底色：中性灰。 */
    public static final int DEFAULT_TINT = 0xFF808080;
    /** 箱子/陷阱箱的木棕色。 */
    private static final int CHEST_TINT = 0xFFA87840;
    /** 末影箱的墨绿色。 */
    private static final int ENDER_CHEST_TINT = 0xFF183B34;
    /**
     * 石质机器的灰白色。
     * 与原版 GUI 底色一致，这样原版进度图标自带的浅灰背景才能和面板融合。
     */
    private static final int STONE_TINT = 0xFFC6C6C6;
    /** 铜箱子四种氧化阶段的颜色。 */
    private static final int COPPER_TINT = 0xFFD07A56;
    private static final int EXPOSED_COPPER_TINT = 0xFFB88A70;
    private static final int WEATHERED_COPPER_TINT = 0xFF6FA882;
    private static final int OXIDIZED_COPPER_TINT = 0xFF58A898;

    /** 相邻槽位的步距（16px 格子 + 2px 间距）。 */
    private static final int SLOT_STEP = 18;

    // 以下图标坐标均相对预览内容区，与原版 GUI 中相对槽位的位置一致。
    public static final int FURNACE_FLAME_X = 0;
    public static final int FURNACE_FLAME_Y = 19;
    public static final int FURNACE_ARROW_X = 23;
    public static final int FURNACE_ARROW_Y = 17;
    public static final int BREWING_FUEL_X = 43;
    public static final int BREWING_FUEL_Y = 30;
    public static final int BREWING_PROGRESS_X = 80;
    public static final int BREWING_PROGRESS_Y = 2;
    public static final int BREWING_BUBBLES_X = 46;
    public static final int BREWING_BUBBLES_BOTTOM_Y = 29;

    /**
     * 一个槽位的绘制位置。
     *
     * @param itemIndex 对应服务端返回的容器槽位顺序
     * @param x         内容区内的左上角 X（像素）
     * @param y         内容区内的左上角 Y（像素）
     */
    public record SlotPos(int itemIndex, int x, int y) {
    }

    /**
     * 预览内容区尺寸（不含外框 padding）以及需要绘制的槽位。
     */
    public record Layout(int width, int height, List<SlotPos> slots) {
    }

    private ContainerPeekStyle() {
    }

    /** 根据方块类型和实际槽位数生成布局。 */
    public static Layout layoutOf(BlockState state, int slotCount) {
        if (slotCount <= 0) {
            return new Layout(0, 0, List.of());
        }

        Block block = state.getBlock();
        if (block instanceof DispenserBlock) {
            // 发射器/投掷器：原版 3×3
            return gridLayout(slotCount, 3);
        }
        if (block instanceof AbstractFurnaceBlock) {
            // 熔炉/高炉/烟熏炉
            return furnaceLayout(slotCount);
        }
        if (block instanceof BrewingStandBlock) {
            // 酿造台
            return brewingStandLayout(slotCount);
        }
        // 箱子/木桶/潜影盒/漏斗/末影箱等：默认最多 9 列
        return gridLayout(slotCount, 9);
    }

    /** 按固定列数排成网格，槽位序号按行优先分配。 */
    private static Layout gridLayout(int slotCount, int columns) {
        int cols = Math.min(columns, slotCount);
        int rows = (slotCount + columns - 1) / columns;
        List<SlotPos> slots = new ArrayList<>(slotCount);
        for (int i = 0; i < slotCount; i++) {
            slots.add(new SlotPos(i, (i % columns) * SLOT_STEP, (i / columns) * SLOT_STEP));
        }
        return new Layout(cols * SLOT_STEP, rows * SLOT_STEP, slots);
    }

    /**
     * 熔炉类：左侧输入/燃料上下两格，右侧输出一格（垂直居中）。
     * 容器槽位顺序：0=输入，1=燃料，2=输出。
     */
    private static Layout furnaceLayout(int slotCount) {
        List<SlotPos> slots = new ArrayList<>(3);
        // 坐标取自原版熔炉界面（相对输入槽），给进度箭头留出与原版相同的间距
        addIfPresent(slots, 0, 0, 0, slotCount);    // 输入
        addIfPresent(slots, 1, 0, 36, slotCount);   // 燃料
        addIfPresent(slots, 2, 60, 18, slotCount);  // 输出
        return new Layout(78, 54, slots);
    }

    /**
     * 酿造台：左上燃料、上方中间材料，下方三格药水（中间药水略低，贴近原版界面）。
     * 容器槽位顺序：0/1/2=药水，3=材料，4=燃料。
     */
    private static Layout brewingStandLayout(int slotCount) {
        List<SlotPos> slots = new ArrayList<>(5);
        // 坐标取自原版酿造台界面（相对原版 GUI 左上角平移），给进度图标留出原版间距
        addIfPresent(slots, 4, 0, 3, slotCount);    // 燃料
        addIfPresent(slots, 3, 62, 3, slotCount);   // 材料
        addIfPresent(slots, 0, 39, 37, slotCount);  // 药水 1
        addIfPresent(slots, 1, 62, 44, slotCount);  // 药水 2（略低）
        addIfPresent(slots, 2, 85, 37, slotCount);  // 药水 3
        return new Layout(103, 62, slots);
    }

    private static void addIfPresent(List<SlotPos> slots, int itemIndex, int x, int y, int slotCount) {
        if (itemIndex < slotCount) {
            slots.add(new SlotPos(itemIndex, x, y));
        }
    }

    /** 石质机器（熔炉系、酿造台、发射器/投掷器）：面板使用原版浅灰底，不额外压暗。 */
    public static boolean isStoneMachine(BlockState state) {
        Block block = state.getBlock();
        return block instanceof AbstractFurnaceBlock
                || block instanceof BrewingStandBlock
                || block instanceof DispenserBlock;
    }

    /** 由方块物品推断预览底色（背包内悬停潜影盒/末影箱时使用）。 */
    public static int tintOfItem(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem blockItem) {
            return tintOf(blockItem.getBlock().defaultBlockState());
        }
        return -1;
    }

    /** 根据方块类型取预览窗口底色（ARGB，不透明）。 */
    public static int tintOf(BlockState state) {
        Block block = state.getBlock();

        // 潜影盒按染料染色，保持原有配色
        int shulker = ShulkerColors.tintOfBlockState(state);
        if (shulker != -1) {
            return shulker;
        }

        // 铜箱子（含涂蜡、各氧化阶段）：按 WeatherState 取对应颜色
        if (block instanceof CopperChestBlock copper) {
            return switch (copper.getState()) {
                case UNAFFECTED -> COPPER_TINT;
                case EXPOSED -> EXPOSED_COPPER_TINT;
                case WEATHERED -> WEATHERED_COPPER_TINT;
                case OXIDIZED -> OXIDIZED_COPPER_TINT;
            };
        }
        // 箱子与陷阱箱（铜箱子已在上面处理）
        if (block instanceof ChestBlock) {
            return CHEST_TINT;
        }
        // 末影箱
        if (block instanceof EnderChestBlock) {
            return ENDER_CHEST_TINT;
        }
        // 熔炉/高炉/烟熏炉/酿造台/发射器/投掷器：石质灰白色
        if (block instanceof AbstractFurnaceBlock
                || block instanceof BrewingStandBlock
                || block instanceof DispenserBlock) {
            return STONE_TINT;
        }
        return DEFAULT_TINT;
    }
}
