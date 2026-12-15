package com.example.inventory;

import com.example.MisakaMod;
import com.example.config.ModConfigServerStore;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.Slot;

public class ElytraSlot extends Slot {
    private final Player player;

    public ElytraSlot(Player player, int index, int x, int y) {
        super(new AttachmentContainer(player, MisakaMod.ELYTRA_SLOT), index, x, y);
        this.player = player;
    }

    @Override
    public boolean isActive() {
        if (!ModConfigServerStore.get(player).elytraSlotEnabled) return false;
        return !player.isCreative();
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (!ModConfigServerStore.get(player).elytraSlotEnabled) return false;
        if (player.isCreative()) return false;
        if (!stack.is(Items.ELYTRA)) return false;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return !chest.is(Items.ELYTRA);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public Identifier getNoItemIcon() {
        return Identifier.fromNamespaceAndPath("misaka-mod", "container/slot/elytra");
    }
}
