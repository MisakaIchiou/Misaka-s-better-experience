package com.example.inventory;

import com.example.MisakaMod;
import com.example.config.ModConfigServerStore;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 关闭额外栏位时，把栏位里的物品放回玩家背包。
 *
 * 为什么需要：栏位里的东西存在玩家的附着数据里（Attachment），
 * 关掉开关只是让格子和功能失效，附着数据还留着——
 * 所以重进世界时会"看起来丢了一次、再开又回来"。
 * 关闭时主动取出并塞回背包，就不再有悬空物品。
 */
public final class SlotMigration {

    private SlotMigration() {
    }

    /**
     * 按当前配置把已关闭栏位里的物品收回背包。
     *
     * @return 是否真的搬动过物品（用于判断要不要回显）
     */
    public static boolean reclaimDisabledSlots(Player player) {
        var config = ModConfigServerStore.get(player);
        boolean moved = false;

        if (!config.elytraSlotEnabled) {
            moved |= reclaim(player, MisakaMod.ELYTRA_SLOT);
        }
        if (!config.totemSlotEnabled) {
            moved |= reclaim(player, MisakaMod.TOTEM_SLOT);
        }
        return moved;
    }

    private static boolean reclaim(Player player, net.fabricmc.fabric.api.attachment.v1.AttachmentType<ItemStack> type) {
        ItemStack stack = player.getAttached(type);
        if (stack == null || stack.isEmpty()) return false;

        ItemStack copy = stack.copy();
        // 先清空栏位，避免背包放不下时物品仍挂在栏位上
        player.setAttached(type, ItemStack.EMPTY);

        if (!player.getInventory().add(copy)) {
            // 背包满了就掉在脚下，总比凭空消失好
            player.drop(copy, false, net.minecraft.util.Prediction.SERVER_ONLY);
        }
        return true;
    }
}