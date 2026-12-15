
package com.example.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record EnderChestRequestPacket() implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("misaka-mod", "ender_chest_request");
    public static final CustomPacketPayload.Type<EnderChestRequestPacket> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, EnderChestRequestPacket> CODEC = StreamCodec.unit(new EnderChestRequestPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
