package com.example.client.mixin;

import com.example.ContainerPreviewData;
import com.example.client.ContainerPeekStyle;
import com.example.client.ContainerPreviewComponent;
import com.example.client.HoveredSlotHelper;
import com.example.client.network.ClientNetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * 潜影盒 / 末影箱的格子预览。
 *
 * 26.3 中容器界面走的是 8 参数重载（最后多一个 boolean），原来的 7 参数注入
 * 不会触发；两个重载都挂上，并用 set 覆盖列表引用（列表可能在其它分支是不可变的）。
 */
@Mixin(GuiGraphicsExtractor.class)
public class TooltipRenderMixin {

    @Inject(method = "setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ZZ)V", at = @At("HEAD"), require = 1, order = 1000)
    private void misaka$onTooltip8(
            Font font,
            List<ClientTooltipComponent> lines,
            int xo, int yo,
            ClientTooltipPositioner positioner,
            Identifier style,
            boolean replaceExisting,
            boolean deferred,
            CallbackInfo ci) {
        misaka$appendPreview(lines);
    }

    @Inject(method = "setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;Z)V", at = @At("HEAD"), require = 1, order = 900)
    private void misaka$onTooltip7(
            Font font,
            List<ClientTooltipComponent> lines,
            int xo, int yo,
            ClientTooltipPositioner positioner,
            Identifier style,
            boolean replaceExisting,
            CallbackInfo ci) {
        misaka$appendPreview(lines);
    }

    private void misaka$appendPreview(List<ClientTooltipComponent> lines) {
        if (lines == null) return;

        Minecraft mc = Minecraft.getInstance();
        Slot hovered = HoveredSlotHelper.get(mc);
        if (hovered == null || !hovered.hasItem()) return;

        List<ItemStack> items;
        try {
            items = getContainerItems(hovered.getItem());
        } catch (Exception e) {
            return;
        }
        if (items == null || items.isEmpty()) return;

        // 七参数重载会委托给八参数重载，两处都会触发，这里避免重复追加
        for (ClientTooltipComponent line : lines) {
            if (line instanceof ContainerPreviewComponent) return;
        }

        // 潜影盒按染料色、末影箱按墨绿色，其它容器物品沿用默认色
        lines.add(new ContainerPreviewComponent(
                new ContainerPreviewData(items),
                ContainerPeekStyle.tintOfItem(hovered.getItem())));
    }

    private static List<ItemStack> getContainerItems(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem blockItem) {
            if (blockItem.getBlock() instanceof ShulkerBoxBlock) {
                ItemContainerContents contents = stack.getComponents().get(DataComponents.CONTAINER);
                if (contents != null && contents != ItemContainerContents.EMPTY) {
                    return new ArrayList<>(contents.itemCopies().toList());
                }
            }
            if (blockItem.getBlock() instanceof EnderChestBlock) {
                List<ItemStack> cached = ClientNetworkHandler.getEnderChestItems();
                return cached == null ? null : new ArrayList<>(cached);
            }
        }
        return null;
    }
}