package com.scryhat.fathoms.mixin.client;

import com.scryhat.fathoms.PressureOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class HudMixin {
	@Inject(method = "extractCameraOverlays", at = @At("TAIL"))
	private void scryhatfathoms$pressure(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo info) {
		PressureOverlay.draw(graphics);
	}
}
