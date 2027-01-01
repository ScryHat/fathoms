package com.scryhat.fathoms.mixin.client;

import com.scryhat.fathoms.LanternLight;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
	@Unique
	private final LanternLight scryhatfathoms$lanterns = new LanternLight();

	@Inject(method = "tickEntities", at = @At("TAIL"))
	private void scryhatfathoms$moveLight(CallbackInfo info) {
		scryhatfathoms$lanterns.tick((ClientLevel) (Object) this);
	}
}
