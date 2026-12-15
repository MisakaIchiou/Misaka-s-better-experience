package com.example.network;

import com.example.config.ModConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * 服务端把统一配置下发给客户端。
 *
 * 单机/局域网以房主的配置为准，专用服务器以服务端 config/misaka-mod.json 为准；
 * 所有玩家收到同一份配置，避免多人时各自的堆叠上限不同导致不同步。
 */
public record ConfigSyncPacket(
        boolean elytraSlotEnabled,
        boolean totemSlotEnabled,
        boolean potionStackEnabled,
        int potionStackSize,
        boolean totemStackEnabled,
        int totemStackSize
) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath("misaka-mod", "config_sync");
    public static final CustomPacketPayload.Type<ConfigSyncPacket> TYPE = new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<ByteBuf, ConfigSyncPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ConfigSyncPacket::elytraSlotEnabled,
            ByteBufCodecs.BOOL, ConfigSyncPacket::totemSlotEnabled,
            ByteBufCodecs.BOOL, ConfigSyncPacket::potionStackEnabled,
            ByteBufCodecs.VAR_INT, ConfigSyncPacket::potionStackSize,
            ByteBufCodecs.BOOL, ConfigSyncPacket::totemStackEnabled,
            ByteBufCodecs.VAR_INT, ConfigSyncPacket::totemStackSize,
            ConfigSyncPacket::new
    );

    public static ConfigSyncPacket of(ModConfig config) {
        return new ConfigSyncPacket(
                config.elytraSlotEnabled,
                config.totemSlotEnabled,
                config.potionStackEnabled,
                config.potionStackSize,
                config.totemStackEnabled,
                config.totemStackSize
        );
    }

    public ModConfig toConfig() {
        ModConfig config = new ModConfig();
        config.elytraSlotEnabled = elytraSlotEnabled;
        config.totemSlotEnabled = totemSlotEnabled;
        config.potionStackEnabled = potionStackEnabled;
        config.potionStackSize = potionStackSize;
        config.totemStackEnabled = totemStackEnabled;
        config.totemStackSize = totemStackSize;
        config.clamp();
        return config;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}