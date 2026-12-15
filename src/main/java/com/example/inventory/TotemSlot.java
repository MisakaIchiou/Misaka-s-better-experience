package com.example.inventory;

import com.example.MisakaMod;
import com.example.config.ModConfigServerStore;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.Slot;

public class TotemSlot extends Slot {
    private final Player player;

    public TotemSlot(Player player, int index, int x, int y) {
        super(new AttachmentContainer(player, MisakaMod.TOTEM_SLOT), index, x, y);
        this.player = player;
    }

    @Override
    public boolean isActive() {
        if (!ModConfigServerStore.get(player).totemSlotEnabled) return false;
        return !player.isCreative();
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (!ModConfigServerStore.get(player).totemSlotEnabled) return false;
        if (player.isCreative()) return false;
        return stack.is(Items.TOTEM_OF_UNDYING);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public Identifier getNoItemIcon() {
        return Identifier.fromNamespaceAndPath("misaka-mod", "container/slot/totem");
    }
}
