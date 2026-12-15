package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * 中键整理按键注册。
 *
 * 26.3 中界面打开后，按键点击不会再走到全局按键处理，consumeClick 拿不到
 * 界面内的点击，因此实际触发放到 ContainerInputMixin 里按鼠标中键判断；
 * 这里保留按键映射，用于显示与改键设置。
 *
 * 界面外不再触发整理：关闭背包后按中键不会再去整理玩家自己的背包。
 */
public class SortKeyHandler {

    public static final String KEY_NAME = "key.misaka-mod.sort_inventory";
    private static KeyMapping sortKey;

    /** 两个功能共用同一个按键分类，只能注册一次。 */
    static KeyMapping.Category category() {
        return KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("minecraft", "misaka-mod"));
    }

    public static void register(KeyMapping.Category category) {
        sortKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                KEY_NAME,
                InputConstants.Type.MOUSE,
                InputConstants.MOUSE_BUTTON_MIDDLE,
                category
        ));

        // 容器界面内的点击由 ContainerInputMixin 处理。
        // 界面外只清掉残留的点击缓存，绝不触发整理——
        // 关闭背包后 mc.player.containerMenu 仍是 InventoryMenu，
        // 若在这里调用 sortContainer() 就会误整理玩家背包。
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (sortKey.consumeClick()) {
                // 丢弃界面外/残留的点击
            }
        });
    }

    /** 中键是否为当前绑定的整理键。 */
    public static boolean isSortButton(int button) {
        if (sortKey == null) return button == InputConstants.MOUSE_BUTTON_MIDDLE;
        try {
            var f = KeyMapping.class.getDeclaredField("key");
            f.setAccessible(true);
            InputConstants.Key bound = (InputConstants.Key) f.get(sortKey);
            return bound.getType() == InputConstants.Type.MOUSE && bound.getValue() == button;
        } catch (Exception e) {
            return button == InputConstants.MOUSE_BUTTON_MIDDLE;
        }
    }

    public static KeyMapping mapping() {
        return sortKey;
    }
}