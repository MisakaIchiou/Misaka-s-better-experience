package com.example.mixin;

import com.example.config.ClientConfigHolder;
import com.example.config.ModConfig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 药水与不死图腾的堆叠上限。
 *
 * 上限值来自进程内统一配置：单机/局域网为房主设置，专用服务器为服务端配置，
 * 远程客户端进服后由服务端下发同一份配置覆盖本地值，因此两端始终一致。
 * 关闭开关时不改动原版行为。
 */
@Mixin(ItemInstance.class)
public interface ItemStackMixin {

    @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true, remap = false)
    private void modifyMaxStackSize(CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof ItemStack stack)) return;

        ModConfig config = ClientConfigHolder.get();
        Item item = stack.getItem();

        if (isPotion(item)) {
            if (!config.potionStackEnabled) return;
            if (config.potionStackSize <= 1) return;
            cir.setReturnValue(config.potionStackSize);
            return;
        }

        if (item == Items.TOTEM_OF_UNDYING) {
            if (!config.totemStackEnabled) return;
            if (config.totemStackSize <= 1) return;
            cir.setReturnValue(config.totemStackSize);
        }
    }

    private static boolean isPotion(Item item) {
        return item instanceof PotionItem
                || item instanceof SplashPotionItem
                || item instanceof LingeringPotionItem;
    }
}