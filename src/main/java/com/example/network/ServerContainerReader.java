package com.example.network;

import com.example.mixin.BrewingStandDataAccessor;
import com.example.mixin.FurnaceDataAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * 服务端读取"玩家正对的那个容器"的内容与进度。
 *
 * 这是原版协议不给客户端的数据，只能由服务端解析后回传。
 * 为避免变成"透视箱子"的外挂，做了三重约束：
 *  - 只允许箱子里真实存在容器方块实体的坐标；
 *  - 距离必须很近（准星够得到），超过 8 格直接拒绝；
 *  - 每个玩家有最小的请求间隔，防止刷包。
 */
public final class ServerContainerReader {

    private static final int MAX_SLOTS = 27;
    private static final double MAX_DISTANCE_SQR = 8.0 * 8.0;
    /**
     * 动画容器（熔炉类/酿造台）的客户端约每 tick 请求一次（约 50ms 间隔），
     * 这里只保留很短的防刷包下限，避免把正常刷新误判成刷包丢掉。
     */
    private static final long MIN_INTERVAL_MS = 20L;

    /** 读取结果：容器内容 + 实时进度数据。 */
    public record Result(List<ItemStack> items, ContainerStats stats) {
    }

    private ServerContainerReader() {
    }

    public static void handle(ServerPlayer player, BlockPos pos, long lastRequestAt, java.util.function.LongConsumer updateLastRequest) {
        long now = System.currentTimeMillis();
        if (now - lastRequestAt < MIN_INTERVAL_MS) {
            return;
        }
        updateLastRequest.accept(now);

        ServerLevel level = player.level();
        Result result = read(level, player, pos);
        if (result == null) {
            return;
        }
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
                player, new ContainerDataPacket(pos, result.items(), result.stats()));
    }

    /** 返回 null 表示该坐标不可读。 */
    private static Result read(ServerLevel level, ServerPlayer player, BlockPos pos) {
        if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > MAX_DISTANCE_SQR) {
            return null;
        }
        if (!level.isLoaded(pos)) {
            return null;
        }

        BlockEntity entity = level.getBlockEntity(pos);
        if (entity == null) {
            return null;
        }
        return readEntity(entity, player.getEnderChestInventory(), true);
    }

    /** 供客户端在本机单机环境下直接读取（无需网络往返）。 */
    public static Result readLocal(net.minecraft.world.level.Level level,
                                   net.minecraft.world.entity.player.Player player,
                                   BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return null;
        }
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity == null) {
            return null;
        }
        return readEntity(entity, null, false);
    }

    private static Result readEntity(BlockEntity entity, net.minecraft.world.Container enderChest, boolean serverSide) {
        Container container;
        if (entity instanceof EnderChestBlockEntity) {
            // 末影箱内容按玩家个人数据，用玩家自己的末影箱库存。
            // 必须先判断末影箱，不能依赖它是否继承普通容器基类。
            // 客户端本地读取时拿不到服务端玩家对象，交由网络路径处理。
            if (!serverSide || enderChest == null) {
                return null;
            }
            container = enderChest;
        } else if (entity instanceof BaseContainerBlockEntity base) {
            container = base;
        } else {
            return null;
        }

        // 按容器真实槽位数回传：漏斗 5 格、发射器 9 格、箱子/潜影盒 27 格。
        // 不能统一补成 27 格，否则客户端会把漏斗当成 27 格箱子画出来。
        int size = Math.min(container.getContainerSize(), MAX_SLOTS);
        List<ItemStack> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(container.getItem(i).copy());
        }
        return new Result(list, statsOf(entity));
    }

    /** 读取熔炉类/酿造台的实时进度；其它容器返回空数据。 */
    private static ContainerStats statsOf(BlockEntity entity) {
        if (entity instanceof AbstractFurnaceBlockEntity) {
            ContainerData data = ((FurnaceDataAccessor) entity).misakaGetDataAccess();
            if (data == null || data.getCount() < AbstractFurnaceBlockEntity.NUM_DATA_VALUES) {
                return ContainerStats.EMPTY;
            }
            return new ContainerStats(
                    data.get(AbstractFurnaceBlockEntity.DATA_LIT_TIME),
                    data.get(AbstractFurnaceBlockEntity.DATA_LIT_DURATION),
                    data.get(AbstractFurnaceBlockEntity.DATA_COOKING_PROGRESS),
                    data.get(AbstractFurnaceBlockEntity.DATA_COOKING_TOTAL_TIME),
                    0, 0, 0, 0
            );
        }
        if (entity instanceof BrewingStandBlockEntity) {
            ContainerData data = ((BrewingStandDataAccessor) entity).misakaGetDataAccess();
            if (data == null || data.getCount() < BrewingStandBlockEntity.NUM_DATA_VALUES) {
                return ContainerStats.EMPTY;
            }
            return new ContainerStats(
                    0, 0, 0, 0,
                    data.get(BrewingStandBlockEntity.DATA_BREW_TIME),
                    data.get(BrewingStandBlockEntity.DATA_TOTAL_BREW_TIME),
                    data.get(BrewingStandBlockEntity.DATA_FUEL_USES),
                    data.get(BrewingStandBlockEntity.DATA_TOTAL_FUEL_USES)
            );
        }
        return ContainerStats.EMPTY;
    }
}
