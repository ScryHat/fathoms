package com.scryhat.fathoms.creature.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** How to draw a model on top of another, which differs between versions of the game. */
final class LightsVersioned {
	private LightsVersioned() {
	}

	static void submit(SubmitNodeCollector collector, LeviathanModel lights, HunterState state, PoseStack pose, RenderType glow, int light) {
		collector.order(1).submitModel(lights, state, pose, glow, light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
	}
}
