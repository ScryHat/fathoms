package com.scryhat.fathoms.mixin.client;

import com.scryhat.fathoms.Content;
import com.scryhat.fathoms.Depths;
import com.scryhat.fathoms.LanternLight;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The beam of a Bullseye Lantern shows more underwater, and right away. */
@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
	@Inject(method = "getWaterVision", at = @At("RETURN"), cancellable = true)
	private void scryhatfathoms$beam(CallbackInfoReturnable<Float> info) {
		LocalPlayer player = (LocalPlayer) (Object) this;
		float vision = info.getReturnValueF();
		if (vision > 0 && Depths.isOcean(player.level()) && LanternLight.isHolding(player, Content.bullseye)) {
			// Eyes don't have to get used to the dark where there is light.
			vision = Math.max(vision, 1) * LanternLight.BEAM_SIGHT;
		}
		info.setReturnValue(vision);
	}
}
