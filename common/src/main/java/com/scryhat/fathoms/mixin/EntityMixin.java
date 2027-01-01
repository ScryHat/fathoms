package com.scryhat.fathoms.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.scryhat.fathoms.DivingPiece;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The tank of a suit. The bubbles on the screen show all of it, and it refills like breath. */
@Mixin(Entity.class)
abstract class EntityMixin {
	@ModifyReturnValue(method = "getMaxAirSupply", at = @At("RETURN"))
	private int scryhatfathoms$tank(int air) {
		// The game already asks while it is still making the player, before they have anything on.
		return (Object) this instanceof Player player && player.getInventory() != null ? air + DivingPiece.tank(player) : air;
	}
}
