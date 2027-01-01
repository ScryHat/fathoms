package com.scryhat.fathoms;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** How fast players swim. */
public final class Swimming {
	/** How much of their speed the cold takes from someone who is fully cold. */
	private static final float COLD = 0.4F;

	private Swimming() {
	}

	/** For the mixins: what to multiply the speed with. Players move themselves, so this runs on the client too. */
	public static float speed(LivingEntity entity) {
		if (!(entity instanceof Player)) {
			return 1;
		}
		float speed = DivingPiece.FLIPPERS.isWornBy(entity) ? DivingPiece.SWIMMING : 1;
		return Depths.isOcean(entity.level()) ? speed * (1 - COLD * entity.getPercentFrozen()) : speed;
	}
}
