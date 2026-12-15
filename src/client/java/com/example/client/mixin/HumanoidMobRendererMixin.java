package com.example.client.mixin;

import com.example.MisakaMod;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.renderer.entity.HumanoidMobRenderer.class)
public class HumanoidMobRendererMixin {

    @Inject(method = "getEquipmentIfRenderable", at = @At("RETURN"), cancellable = true)
    private static void onGetEquipmentIfRenderable(LivingEntity entity, EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
        if (slot == EquipmentSlot.CHEST && entity instanceof Player player) {
            ItemStack customElytra = player.getAttached(MisakaMod.ELYTRA_SLOT);
            if (customElytra != null && !customElytra.isEmpty()) {
                cir.setReturnValue(customElytra.copy());
            }
        }
    }
}
