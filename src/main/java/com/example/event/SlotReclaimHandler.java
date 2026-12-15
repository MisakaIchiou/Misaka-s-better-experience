package com.example.event;

import com.example.inventory.SlotMigration;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;

/**
 * 玩家进入世界时检查一遍：若某个栏位已被关闭，
 * 就把还留在里面的物品收回背包，避免"看起来丢了、再开又回来"。
 */
public final class SlotReclaimHandler {

    private SlotReclaimHandler() {
    }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            // 延迟一 tick：等玩家数据和背包都就绪
            server.execute(() -> SlotMigration.reclaimDisabledSlots(player));
        });
    }
}