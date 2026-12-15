
package com.example.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record EnderChestDataPacket(List<ItemStack> items) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("misaka-mod", "ender_chest_data");
    public static final CustomPacketPayload.Type<EnderChestDataPacket> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, EnderChestDataPacket> CODEC =
        StreamCodec.composite(
            ItemStack.OPTIONAL_LIST_STREAM_CODEC, EnderChestDataPacket::items,
            EnderChestDataPacket::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
