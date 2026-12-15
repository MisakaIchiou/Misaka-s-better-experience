
package com.example;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public class ContainerPreviewData implements TooltipComponent {
    private final List<ItemStack> items;

    public ContainerPreviewData(List<ItemStack> items) {
        this.items = items;
    }

    public List<ItemStack> getItems() {
        return items;
    }
}
