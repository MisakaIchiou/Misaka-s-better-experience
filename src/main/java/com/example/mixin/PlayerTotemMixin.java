package com.example.mixin;

import com.example.MisakaMod;
import com.example.config.ModConfigServerStore;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.core.component.DataComponents;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class PlayerTotemMixin {

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"), cancellable = true)
    private void onCheckTotem(DamageSource killingDamage, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player player)) return;
        if (cir.getReturnValue()) return;
        if (!ModConfigServerStore.get(player).totemSlotEnabled) return;

        ItemStack totem = player.getAttached(MisakaMod.TOTEM_SLOT);
        if (totem == null || totem.isEmpty()) return;

        DeathProtection protection = totem.get(DataComponents.DEATH_PROTECTION);
        if (protection == null) return;

        player.setAttached(MisakaMod.TOTEM_SLOT, ItemStack.EMPTY);

        player.setHealth(1.0F);
        protection.applyEffects(totem, player);
        player.level().broadcastEntityEvent(player, (byte) 35);

        LoggerFactory.getLogger("TotemDebug").info("Custom totem activated!");
        cir.setReturnValue(true);
    }
}
