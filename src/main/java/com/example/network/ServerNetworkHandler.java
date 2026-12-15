package com.example.network;

import com.example.config.ModConfigServerStore;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ServerNetworkHandler {

    private static final Map<UUID, Long> LAST_CONTAINER_REQUEST = new HashMap<>();
    /** 玩家进入世界后，等待客户端声明可接收 ConfigSyncPacket 的通道，再下发统一配置。 */
    private static final Map<UUID, Integer> PENDING_CONFIG_SYNC = new HashMap<>();
    private static final int MAX_CONFIG_SYNC_WAIT_TICKS = 200;

    public static void register() {
        // 注册所有包类型（两端都需要）
        PayloadTypeRegistry.serverboundPlay().register(EnderChestRequestPacket.TYPE, EnderChestRequestPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EnderChestDataPacket.TYPE, EnderChestDataPacket.CODEC);
        // 配置由服务端单向下发，不再接受客户端上报覆盖
        PayloadTypeRegistry.clientboundPlay().register(ConfigSyncPacket.TYPE, ConfigSyncPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ContainerRequestPacket.TYPE, ContainerRequestPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ContainerDataPacket.TYPE, ContainerDataPacket.CODEC);

        // 末影箱内容请求：按请求者自己的末影箱库存回传
        ServerPlayNetworking.registerGlobalReceiver(EnderChestRequestPacket.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            var enderChest = player.getEnderChestInventory();
            List<ItemStack> items = new ArrayList<>(enderChest.getContainerSize());
            for (int i = 0; i < enderChest.getContainerSize(); i++) {
                items.add(enderChest.getItem(i).copy());
            }
            ServerPlayNetworking.send(player, new EnderChestDataPacket(items));
        });

        // 准星查看容器内容
        ServerPlayNetworking.registerGlobalReceiver(ContainerRequestPacket.TYPE, (payload, context) -> {
            var player = context.player();
            ServerContainerReader.handle(
                    player,
                    payload.pos(),
                    LAST_CONTAINER_REQUEST.getOrDefault(player.getUUID(), 0L),
                    at -> LAST_CONTAINER_REQUEST.put(player.getUUID(), at)
            );
        });

        // 玩家进入世界后，把统一配置（房主或服务器配置）发给该玩家
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                PENDING_CONFIG_SYNC.put(handler.getPlayer().getUUID(), 0));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.getPlayer().getUUID();
            PENDING_CONFIG_SYNC.remove(id);
            LAST_CONTAINER_REQUEST.remove(id);
        });
        ServerTickEvents.END_SERVER_TICK.register(ServerNetworkHandler::sendPendingConfig);
    }

    private static void sendPendingConfig(MinecraftServer server) {
        if (PENDING_CONFIG_SYNC.isEmpty()) return;

        Iterator<Map.Entry<UUID, Integer>> iterator = PENDING_CONFIG_SYNC.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                iterator.remove();
                continue;
            }

            if (ServerPlayNetworking.canSend(player, ConfigSyncPacket.TYPE)) {
                ServerPlayNetworking.send(player, ConfigSyncPacket.of(ModConfigServerStore.get()));
                iterator.remove();
            } else if (entry.getValue() >= MAX_CONFIG_SYNC_WAIT_TICKS) {
                // 客户端没装本模组（或一直没声明该通道）：不发，避免未知自定义包
                iterator.remove();
            } else {
                entry.setValue(entry.getValue() + 1);
            }
        }
    }

    public static void clear() {
        LAST_CONTAINER_REQUEST.clear();
        PENDING_CONFIG_SYNC.clear();
    }
}
