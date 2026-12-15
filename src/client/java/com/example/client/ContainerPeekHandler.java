package com.example.client;

import com.example.client.network.ClientNetworkHandler;
import com.example.network.ContainerDataPacket;
import com.example.network.ContainerRequestPacket;
import com.example.network.ContainerStats;
import com.example.network.ServerContainerReader;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 准星查看容器内容。
 *
 * 原版协议不会把已放置容器的内容同步给客户端，所以：
 *  - 单机（集成服务器在同一进程）：普通容器直接在服务端世界读，无需联网；
 *  - 末影箱：内容是每个玩家自己的数据，统一走末影箱专用请求通道；
 *  - 联机：向服务端发请求，由服务端校验距离后回传；
 *  - 服务端未装本模组：读不到，界面不显示（不会假装有数据）。
 */
public final class ContainerPeekHandler {

    private static final Map<Long, ContainerDataPacket> CACHE = new ConcurrentHashMap<>();
    private static final Map<Long, Long> REQUEST_TIME = new ConcurrentHashMap<>();
    private static final long CLIENT_REQUEST_INTERVAL_MS = 300L;

    private static BlockPos currentPos;
    private static List<ItemStack> currentItems;
    /** 当前被瞄准容器方块的方块状态，用于决定预览布局与配色。 */
    private static BlockState currentState;
    /** 当前容器的实时进度（熔炉烧制、酿造台酿造等）。 */
    private static ContainerStats currentStats = ContainerStats.EMPTY;
    /** 当前容器预览底色，-1 表示尚未确定。 */
    private static int currentTint = -1;

    private ContainerPeekHandler() {
    }

    /** 每帧调用：更新当前准星指向的容器内容。 */
    public static void tick(Minecraft mc) {
        currentPos = null;
        currentItems = null;
        currentState = null;
        currentStats = ContainerStats.EMPTY;
        currentTint = -1;

        if (mc.player == null || mc.level == null) return;

        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult blockHit)) return;
        if (hit.getType() != HitResult.Type.BLOCK) return;

        BlockPos pos = blockHit.getBlockPos();
        if (!isSupportedContainer(mc, pos)) return;

        currentPos = pos;
        // 记录方块状态并取对应底色（箱子棕、铜箱氧化色、末影箱墨绿、石质机器灰白、默认灰）
        BlockState state = mc.level.getBlockState(pos);
        currentState = state;
        currentTint = ContainerPeekStyle.tintOf(state);

        // 末影箱内容是每个玩家自己的数据：统一走末影箱专用请求通道，
        // 由服务端按请求者读取并回传。单机/联机、房主/非房主都走同一条路径，
        // 不再依赖 ContainerDataPacket 里按容器方块实体读取的分支。
        if (mc.level.getBlockEntity(pos) instanceof EnderChestBlockEntity) {
            currentItems = ClientNetworkHandler.getEnderChestItems(300L);
            return;
        }

        IntegratedServer integrated = mc.getSingleplayerServer();
        if (integrated != null) {
            var serverLevel = integrated.getLevel(mc.level.dimension());
            if (serverLevel != null) {
                ServerContainerReader.Result result = ServerContainerReader.readLocal(
                        serverLevel, mc.player, pos);
                if (result != null) {
                    currentItems = result.items();
                    currentStats = result.stats();
                    return;
                }
            }
        }

        // 联机：走缓存 + 请求。
        // 熔炉类与酿造台有逐 tick 变化的动画，每 tick 请求一次（约 20 次/秒）；
        // 其它容器没有动画，保持低频请求即可。
        long key = pos.asLong();
        long now = System.currentTimeMillis();
        Long last = REQUEST_TIME.get(key);
        long interval = isAnimatedContainer(state) ? 0L : CLIENT_REQUEST_INTERVAL_MS;
        if (last == null || now - last >= interval) {
            REQUEST_TIME.put(key, now);
            try {
                ClientPlayNetworking.send(new ContainerRequestPacket(pos));
            } catch (Exception ignored) {
            }
        }
        ContainerDataPacket cached = CACHE.get(key);
        currentItems = cached == null ? null : cached.items();
        currentStats = cached == null ? ContainerStats.EMPTY : cached.stats();
    }

    public static void onData(ContainerDataPacket packet) {
        CACHE.put(packet.pos().asLong(), packet);
    }

    public static BlockPos currentPos() {
        return currentPos;
    }

    /** 松开按键或打开界面时清空，避免残留上一次的内容。 */
    public static void clear() {
        currentPos = null;
        currentItems = null;
        currentState = null;
        currentStats = ContainerStats.EMPTY;
        currentTint = -1;
    }

    public static List<ItemStack> currentItems() {
        return currentItems;
    }

    public static BlockState currentState() {
        return currentState;
    }

    public static ContainerStats currentStats() {
        return currentStats;
    }

    public static int currentTint() {
        return currentTint;
    }

    /** 当前容器对应的预览布局；没有内容时返回 null。 */
    public static ContainerPeekStyle.Layout currentLayout() {
        if (currentState == null || currentItems == null) return null;
        return ContainerPeekStyle.layoutOf(currentState, currentItems.size());
    }

    private static boolean isSupportedContainer(Minecraft mc, BlockPos pos) {
        if (mc.level == null || !mc.level.isLoaded(pos)) return false;
        BlockEntity entity = mc.level.getBlockEntity(pos);
        return entity instanceof BaseContainerBlockEntity || entity instanceof EnderChestBlockEntity;
    }

    /** 熔炉类与酿造台有按 tick 变化的原版动画，需要更高频率地刷新进度数据。 */
    private static boolean isAnimatedContainer(BlockState state) {
        return state.getBlock() instanceof AbstractFurnaceBlock
                || state.getBlock() instanceof BrewingStandBlock;
    }
}