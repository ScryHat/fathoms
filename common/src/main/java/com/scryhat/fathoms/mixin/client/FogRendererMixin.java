package com.scryhat.fathoms.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.scryhat.fathoms.Depths;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The game brightens any water once eyes are used to it, however deep. Here the light runs out on the way down. */
@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
	@ModifyExpressionValue(method = "computeFogColor", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/player/LocalPlayer;getWaterVision()F"))
	private float scryhatfathoms$darkDepths(float vision, @Local(argsOnly = true) Camera camera) {
		return camera.entity() instanceof LivingEntity diver && Depths.isOcean(diver.level()) && !diver.hasEffect(MobEffects.NIGHT_VISION)
				? Math.min(vision, 1) * Depths.light(Depths.depth(diver)) : Math.min(vision, 1);
	}
}
