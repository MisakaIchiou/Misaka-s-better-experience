package com.example.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * 容器实时进度数据，随 {@link ContainerDataPacket} 一起同步到客户端。
 *
 * 熔炉/高炉/烟熏炉使用 litTime/litDuration/cookingProgress/cookingTotalTime；
 * 酿造台使用 brewTime/totalBrewTime/brewFuel/totalBrewFuel；
 * 其它容器全部为 0。
 */
public record ContainerStats(
        int litTime,
        int litDuration,
        int cookingProgress,
        int cookingTotalTime,
        int brewTime,
        int totalBrewTime,
        int brewFuel,
        int totalBrewFuel
) {
    public static final ContainerStats EMPTY = new ContainerStats(0, 0, 0, 0, 0, 0, 0, 0);

    public static final StreamCodec<ByteBuf, ContainerStats> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ContainerStats::litTime,
            ByteBufCodecs.VAR_INT, ContainerStats::litDuration,
            ByteBufCodecs.VAR_INT, ContainerStats::cookingProgress,
            ByteBufCodecs.VAR_INT, ContainerStats::cookingTotalTime,
            ByteBufCodecs.VAR_INT, ContainerStats::brewTime,
            ByteBufCodecs.VAR_INT, ContainerStats::totalBrewTime,
            ByteBufCodecs.VAR_INT, ContainerStats::brewFuel,
            ByteBufCodecs.VAR_INT, ContainerStats::totalBrewFuel,
            ContainerStats::new
    );
}
