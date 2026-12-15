package com.example.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * 客户端请求某个坐标的容器内容（准星查看用）。
 *
 * 原版协议不会把已放置容器的内容同步到客户端，所以联机时必须向服务端要。
 */
public record ContainerRequestPacket(BlockPos pos) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath("misaka-mod", "container_request");
    public static final CustomPacketPayload.Type<ContainerRequestPacket> TYPE = new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<ByteBuf, ContainerRequestPacket> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ContainerRequestPacket::pos,
            ContainerRequestPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}