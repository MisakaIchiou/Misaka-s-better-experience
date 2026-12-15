package com.example.client.mixin;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(WingsLayer.class)
public class WingsLayerMixin<S extends HumanoidRenderState, M extends EntityModel<S>> {
}
