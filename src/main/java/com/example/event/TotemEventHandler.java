package com.example.event;

import com.example.MisakaMod;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class TotemEventHandler {
    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((LivingEntity entity, DamageSource damageSource) -> {
            if (entity instanceof ServerPlayer player) {
                if (player.level().isClientSide()) return;

                ItemStack elytra = player.getAttached(MisakaMod.ELYTRA_SLOT);
                if (elytra != null && !elytra.isEmpty()) {
                    player.setAttached(MisakaMod.ELYTRA_SLOT, ItemStack.EMPTY);
                    ItemEntity itemEntity = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), elytra.copy());
                    player.level().addFreshEntity(itemEntity);
                }

                ItemStack totem = player.getAttached(MisakaMod.TOTEM_SLOT);
                if (totem != null && !totem.isEmpty()) {
                    player.setAttached(MisakaMod.TOTEM_SLOT, ItemStack.EMPTY);
                    ItemEntity itemEntity = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), totem.copy());
                    player.level().addFreshEntity(itemEntity);
                }
            }
        });
    }
}
