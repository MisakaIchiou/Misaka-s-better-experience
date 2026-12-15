package com.example.client;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * 潜影盒配色与内容的统一取值。
 *
 * tooltip 预览和准星预览共用，保证两处颜色一致。
 */
public final class ShulkerColors {

    /** 无色/白色潜影盒的默认底色。 */
    private static final int DEFAULT_TINT = 0xFF9A9A9A;

    private ShulkerColors() {
    }

    /** 由物品堆栈推断潜影盒颜色；非潜影盒返回 -1。 */
    public static int tintOf(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) return -1;
        Block block = blockItem.getBlock();
        if (!(block instanceof ShulkerBoxBlock shulker)) return -1;
        return tintOfColor(shulker.getColor());
    }

    /** 由世界中已被瞄准的方块状态推断颜色；非潜影盒返回 -1。 */
    public static int tintOfBlockState(BlockState state) {
        if (!(state.getBlock() instanceof ShulkerBoxBlock shulker)) return -1;
        return tintOfColor(shulker.getColor());
    }

    private static int tintOfColor(DyeColor color) {
        if (color == null) return DEFAULT_TINT;
        // getFireworkColor 是 0xRRGGBB，补上不透明通道
        int rgb = color.getFireworkColor() & 0xFFFFFF;
        return 0xFF000000 | rgb;
    }

    /** 是否是潜影盒。 */
    public static boolean isShulkerBox(ItemStack stack) {
        return stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof ShulkerBoxBlock;
    }

    /** 取潜影盒内容；非潜影盒或无内容返回 null。 */
    public static List<ItemStack> contentsOf(ItemStack stack) {
        if (!isShulkerBox(stack)) return null;
        ItemContainerContents contents = stack.getComponents().get(DataComponents.CONTAINER);
        if (contents == null || contents == ItemContainerContents.EMPTY) return null;
        return new ArrayList<>(contents.itemCopies().toList());
    }
}