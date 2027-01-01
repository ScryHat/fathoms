package com.scryhat.fathoms.mixin;

import com.scryhat.fathoms.Dive;
import com.scryhat.fathoms.Swimming;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pressure, cold and the hunger from swimming. How cold a player is stays when they leave the game, so that leaving doesn't warm them up. */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin implements Dive.Diver {
	@Unique
	private static final String COLD = "scryhatfathoms:cold";
	@Unique
	private static final String COAL = "scryhatfathoms:coal";
	@Unique
	private final Dive scryhatfathoms$dive = new Dive();

	@Override
	public Dive scryhatfathoms$dive() {
		return scryhatfathoms$dive;
	}

	@Inject(method = "doTick", at = @At("TAIL"))
	private void scryhatfathoms$tick(CallbackInfo info) {
		scryhatfathoms$dive.tick((ServerPlayer) (Object) this);
	}

	@ModifyArg(method = "checkMovementStatistics", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V"))
	private float scryhatfathoms$swimHungrily(float exhaustion) {
		return exhaustion * Swimming.hunger((ServerPlayer) (Object) this);
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void scryhatfathoms$read(ValueInput input, CallbackInfo info) {
		scryhatfathoms$dive.setCold(input.getFloatOr(COLD, 0));
		scryhatfathoms$dive.suit().setBurning(input.getIntOr(COAL, 0));
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void scryhatfathoms$write(ValueOutput output, CallbackInfo info) {
		if (scryhatfathoms$dive.cold() > 0) {
			output.putFloat(COLD, scryhatfathoms$dive.cold());
		}
		if (scryhatfathoms$dive.suit().burning() > 0) {
			output.putInt(COAL, scryhatfathoms$dive.suit().burning());
		}
	}
}
