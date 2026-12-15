package com.example.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 服务端回传容器内容与实时进度。
 *
 * items 按容器真实槽位数传递（漏斗 5 格、发射器 9 格、箱子/潜影盒/末影箱 27 格），
 * 空槽为 ItemStack.EMPTY；客户端根据列表长度动态决定格子行数与列数。
 * stats 用于熔炉类与酿造台的原版进度图标渲染。
 */
public record ContainerDataPacket(BlockPos pos, List<ItemStack> items, ContainerStats stats) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath("misaka-mod", "container_data");
    public static final CustomPacketPayload.Type<ContainerDataPacket> TYPE = new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, ContainerDataPacket> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ContainerDataPacket::pos,
            ItemStack.OPTIONAL_LIST_STREAM_CODEC, ContainerDataPacket::items,
            ContainerStats.CODEC, ContainerDataPacket::stats,
            ContainerDataPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
