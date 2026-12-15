package com.example.client.network;

import com.example.client.ContainerPeekHandler;
import com.example.client.config.ClientConfigManager;
import com.example.network.ConfigSyncPacket;
import com.example.network.ContainerDataPacket;
import com.example.network.EnderChestDataPacket;
import com.example.network.EnderChestRequestPacket;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ClientNetworkHandler {
    private static final Map<UUID, List<ItemStack>> enderChestCache = new HashMap<>();
    private static final Map<UUID, Long> lastRequestTime = new HashMap<>();
    private static final long CACHE_DURATION = 5000;

    public static void register() {
        // 只注册接收处理器，不注册包类型（包类型已在 main 初始化器中注册）
        ClientPlayNetworking.registerGlobalReceiver(EnderChestDataPacket.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                if (context.client().player != null) {
                    enderChestCache.put(context.client().player.getUUID(), payload.items());
                    lastRequestTime.put(context.client().player.getUUID(), System.currentTimeMillis());
                }
            });
        });

        // 准星查看：服务端回传的容器内容
        ClientPlayNetworking.registerGlobalReceiver(ContainerDataPacket.TYPE, (payload, context) -> {
            context.client().execute(() -> ContainerPeekHandler.onData(payload));
        });

        // 服务端统一下发的配置（房主或服务器配置）
        ClientPlayNetworking.registerGlobalReceiver(ConfigSyncPacket.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                // 房主自己的单机/局域网世界以本机配置为准，服务端下发的就是同一份；
                // 远程客户端则改用服务端配置，避免每个玩家堆叠上限不一致。
                if (context.client().getSingleplayerServer() == null) {
                    ClientConfigManager.applyServerConfig(payload.toConfig());
                }
            });
        });

        // 每 tick 检查末影箱缓存：提前请求，保证打开背包悬停末影箱物品、
        // 或按住按键看末影箱时缓存里已经有内容，不必等第一次悬停才发请求。
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.getConnection() == null) {
                if (!enderChestCache.isEmpty() || !lastRequestTime.isEmpty()) {
                    clearCache();
                }
                return;
            }
            requestEnderChestIfDue(client.player.getUUID(), CACHE_DURATION);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clearCache());
    }

    public static List<ItemStack> getEnderChestItems() {
        return getEnderChestItems(CACHE_DURATION);
    }

    /**
     * 取当前玩家末影箱内容；超过 maxAgeMs 没有请求过时会发一次请求。
     * 返回 null 表示还没有缓存（请求刚发出，等服务端回包）。
     */
    public static List<ItemStack> getEnderChestItems(long maxAgeMs) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.getConnection() == null) return null;

        UUID playerId = mc.player.getUUID();
        requestEnderChestIfDue(playerId, maxAgeMs);
        return enderChestCache.get(playerId);
    }

    private static void requestEnderChestIfDue(UUID playerId, long maxAgeMs) {
        long now = System.currentTimeMillis();
        Long lastTime = lastRequestTime.get(playerId);
        if (lastTime != null && (now - lastTime) <= maxAgeMs) return;

        // 服务端还没声明接收该通道时不要发，避免非房主刚进服时请求被丢掉
        if (!ClientPlayNetworking.canSend(EnderChestRequestPacket.TYPE)) return;

        try {
            ClientPlayNetworking.send(new EnderChestRequestPacket());
            lastRequestTime.put(playerId, now);
        } catch (Exception ignored) {
            // 发送失败不记录时间，下一 tick 会重试
        }
    }

    public static void clearCache() {
        enderChestCache.clear();
        lastRequestTime.clear();
    }
}
