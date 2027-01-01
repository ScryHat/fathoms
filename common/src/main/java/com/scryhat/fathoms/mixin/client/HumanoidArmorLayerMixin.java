package com.scryhat.fathoms.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.scryhat.fathoms.client.WornGear;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws helmets, tanks and flippers on whoever wears them. */
@Mixin(HumanoidArmorLayer.class)
abstract class HumanoidArmorLayerMixin<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
	private HumanoidArmorLayerMixin(RenderLayerParent<S, M> parent) {
		super(parent);
	}

	@Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
			at = @At("TAIL"))
	private void scryhatfathoms$gear(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot, CallbackInfo info) {
		WornGear.submit(pose, collector, light, state, getParentModel());
	}
}
