package com.scryhat.fathoms.mixin.client;

import com.scryhat.fathoms.DivingPiece;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A mask shows more underwater, and right away. */
@Mixin(LocalPlayer.class)
abstract class LocalPlayerMixin {
	@Inject(method = "getWaterVision", at = @At("RETURN"), cancellable = true)
	private void scryhatfathoms$mask(CallbackInfoReturnable<Float> info) {
		if (info.getReturnValueF() > 0 && DivingPiece.MASK.isWornBy((LocalPlayer) (Object) this)) {
			info.setReturnValue(Math.max(info.getReturnValueF(), 0.7F) * DivingPiece.SIGHT);
		}
	}
}
