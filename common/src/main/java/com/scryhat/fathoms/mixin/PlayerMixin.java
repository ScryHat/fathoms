package com.scryhat.fathoms.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.scryhat.fathoms.Currents;
import com.scryhat.fathoms.Dive;
import com.scryhat.fathoms.DivingSuit;
import com.scryhat.fathoms.Swimming;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Flippers and cold, for swimming up and down, which the game does apart from swimming forward. And metal suits. */
@Mixin(Player.class)
abstract class PlayerMixin {
	@ModifyConstant(method = "travel", constant = {@Constant(doubleValue = 0.085), @Constant(doubleValue = 0.06)})
	private double scryhatfathoms$swim(double speed) {
		return speed * Swimming.speed((Player) (Object) this);
	}

	@Inject(method = {"onInsideBubbleColumn", "onAboveBubbleColumn"}, at = @At("HEAD"), cancellable = true)
	private void scryhatfathoms$carry(CallbackInfo info, @Local(argsOnly = true) boolean down) {
		Player player = (Player) (Object) this;
		if (!player.getAbilities().flying && Currents.carry(player, down)) {
			info.cancel();
		}
	}

	@Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
	private void scryhatfathoms$stand(CallbackInfo info) {
		Player player = (Player) (Object) this;
		if (DivingSuit.isHeavy(player)) {
			player.setSwimming(false);
			info.cancel();
		}
	}

	/** In the deep, bites hit the metal suit first. */
	@ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true)
	private float scryhatfathoms$hitSuit(float damage, @Local(argsOnly = true) DamageSource source) {
		return (Object) this instanceof ServerPlayer player ? ((Dive.Diver) player).scryhatfathoms$dive().suit().takeHit(player, source, damage) : damage;
	}
}
