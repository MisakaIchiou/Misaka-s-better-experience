package com.example.mixin;

import com.example.inventory.ElytraSlot;
import com.example.inventory.TotemSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryMenu.class)
public class InventoryMenuMixin {

    @Inject(method = "<init>(Lnet/minecraft/world/entity/player/Inventory;ZLnet/minecraft/world/entity/player/Player;)V", at = @At("RETURN"))
    private void addCustomSlots(Inventory playerInventory, boolean active, Player owner, CallbackInfo ci) {
        try {
            var addSlotMethod = net.minecraft.world.inventory.AbstractContainerMenu.class.getDeclaredMethod("addSlot", Slot.class);
            addSlotMethod.setAccessible(true);

            addSlotMethod.invoke(this, new TotemSlot(owner, 0, 77, 44));
            addSlotMethod.invoke(this, new ElytraSlot(owner, 0, 77, 26));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
