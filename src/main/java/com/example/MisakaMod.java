package com.example;

import com.example.config.ClientConfigHolder;
import com.example.config.ModConfig;
import com.example.config.ModConfigServerStore;
import com.example.event.SlotReclaimHandler;
import com.example.event.TotemEventHandler;
import com.example.network.ServerNetworkHandler;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MisakaMod implements ModInitializer {
    public static final String MOD_ID = "misaka-mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final AttachmentType<ItemStack> ELYTRA_SLOT = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(MOD_ID, "elytra_slot"),
            builder -> builder
                    .persistent(ItemStack.OPTIONAL_CODEC)
                    .initializer(() -> ItemStack.EMPTY)
                    .copyOnDeath()
    );

    public static final AttachmentType<ItemStack> TOTEM_SLOT = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(MOD_ID, "totem_slot"),
            builder -> builder
                    .persistent(ItemStack.OPTIONAL_CODEC)
                    .initializer(() -> ItemStack.EMPTY)
                    .copyOnDeath()
    );

    @Override
    public void onInitialize() {
        LOGGER.info("Hello Fabric world!");
        // 进程内统一配置：客户端读取本地文件（房主/单机用）；
        // 专用服务器读取服务端目录下的 config/misaka-mod.json，随后下发给所有玩家
        ClientConfigHolder.set(ModConfig.loadFromDisk());
        TotemEventHandler.register();
        ServerNetworkHandler.register();
        SlotReclaimHandler.register();
        ModConfigServerStore.register();

        EntityElytraEvents.CUSTOM.register((entity, tickElytra) -> {
            if (!(entity instanceof Player player)) return false;
            // 关掉额外鞘翅栏时，不再拦截原版滑翔判定
            if (!ModConfigServerStore.get(player).elytraSlotEnabled) return false;
            ItemStack elytra = player.getAttached(ELYTRA_SLOT);
            if (elytra == null || elytra.isEmpty() || !elytra.is(Items.ELYTRA)) return false;

            if (tickElytra) {
                int newDamage = elytra.getDamageValue() + 1;
                if (newDamage >= elytra.getMaxDamage()) {
                    player.setAttached(ELYTRA_SLOT, ItemStack.EMPTY);
                } else {
                    elytra.setDamageValue(newDamage);
                }
            }
            return true;
        });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
