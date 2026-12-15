package com.example.mixin;

import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 读取酿造台的同步数据（酿造进度、燃料值）。
 */
@Mixin(BrewingStandBlockEntity.class)
public interface BrewingStandDataAccessor {

    @Accessor("dataAccess")
    ContainerData misakaGetDataAccess();
}
