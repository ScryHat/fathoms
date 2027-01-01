package com.scryhat.fathoms.mixin;

import com.scryhat.fathoms.Swimming;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Flippers and cold, for swimming up and down, which the game does apart from swimming forward. */
@Mixin(Player.class)
abstract class PlayerMixin {
	@ModifyConstant(method = "travel", constant = {@Constant(doubleValue = 0.085), @Constant(doubleValue = 0.06)})
	private double scryhatfathoms$swim(double speed) {
		return speed * Swimming.speed((Player) (Object) this);
	}
}
