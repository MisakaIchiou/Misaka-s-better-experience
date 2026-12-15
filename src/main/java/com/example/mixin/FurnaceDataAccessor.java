package com.example.mixin;

import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 读取熔炉/高炉/烟熏炉的同步数据（燃烧时间、烧制进度）。
 * 使用 Mixin Accessor 而不是字符串反射，保证生产环境下被正确重映射。
 */
@Mixin(AbstractFurnaceBlockEntity.class)
public interface FurnaceDataAccessor {

    @Accessor("dataAccess")
    ContainerData misakaGetDataAccess();
}
