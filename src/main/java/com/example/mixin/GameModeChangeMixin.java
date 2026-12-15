package com.example.mixin;

import com.example.MisakaMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerGameMode.class)
public class GameModeChangeMixin {

    @Unique
    private boolean misaka_mod_wasCreative = false;

    @Inject(method = "setGameModeForPlayer", at = @At("RETURN"))
    private void onGameModeChanged(CallbackInfo ci) {
        ServerPlayerGameMode self = (ServerPlayerGameMode) (Object) this;
        ServerPlayer player;
        try {
            var playerField = ServerPlayerGameMode.class.getDeclaredField("player");
            playerField.setAccessible(true);
            player = (ServerPlayer) playerField.get(self);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        boolean isCreative = player.gameMode.getGameModeForPlayer().isCreative();
        if (isCreative == misaka_mod_wasCreative) return;
        misaka_mod_wasCreative = isCreative;

        if (isCreative) {
            ItemStack elytra = player.getAttached(MisakaMod.ELYTRA_SLOT);
            if (elytra != null && !elytra.isEmpty()) {
                player.getInventory().add(elytra.copy());
                player.setAttached(MisakaMod.ELYTRA_SLOT, ItemStack.EMPTY);
            }
            ItemStack totem = player.getAttached(MisakaMod.TOTEM_SLOT);
            if (totem != null && !totem.isEmpty()) {
                player.getInventory().add(totem.copy());
                player.setAttached(MisakaMod.TOTEM_SLOT, ItemStack.EMPTY);
            }
        }
    }
}
