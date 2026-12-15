package com.example.mixin;

import com.example.MisakaMod;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.world.inventory.ArmorSlot.class)
public class ArmorSlotMixin {

    @Inject(method = "mayPlace", at = @At("RETURN"), cancellable = true)
    private void onMayPlace(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && itemStack.is(Items.ELYTRA)) {
            net.minecraft.world.inventory.ArmorSlot self = (net.minecraft.world.inventory.ArmorSlot) (Object) this;
            Player player = findPlayer(self);
            if (player != null) {
                ItemStack customElytra = player.getAttached(MisakaMod.ELYTRA_SLOT);
                if (customElytra != null && !customElytra.isEmpty()) {
                    cir.setReturnValue(false);
                }
            }
        }
    }

    private static Player findPlayer(Object obj) {
        for (java.lang.reflect.Field f : obj.getClass().getDeclaredFields()) {
            try {
                f.setAccessible(true);
                Object val = f.get(obj);
                if (val instanceof Player player) {
                    return player;
                }
            } catch (Exception ignored) {}
        }
        return null;
    }
}
