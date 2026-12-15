package com.example.inventory;

import com.example.MisakaMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AttachmentContainer extends SimpleContainer {
    private final Player player;
    private final AttachmentType<ItemStack> type;

    public AttachmentContainer(Player player, AttachmentType<ItemStack> type) {
        super(1);
        this.player = player;
        this.type = type;
    }

    @Override
    public ItemStack getItem(int index) {
        if (player.isCreative()) return ItemStack.EMPTY;
        ItemStack attached = player.getAttached(type);
        return attached != null ? attached : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        player.setAttached(type, stack);
    }

    @Override
    public ItemStack removeItem(int index, int amount) {
        ItemStack attached = player.getAttached(type);
        if (attached == null || attached.isEmpty()) return ItemStack.EMPTY;
        if (amount >= attached.getCount()) {
            player.setAttached(type, ItemStack.EMPTY);
            return attached;
        }
        ItemStack result = attached.split(amount);
        player.setAttached(type, attached);
        return result;
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean isEmpty() {
        ItemStack attached = player.getAttached(type);
        return attached == null || attached.isEmpty();
    }
}
