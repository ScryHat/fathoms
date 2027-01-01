package com.scryhat.fathoms;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** How fast players swim, and how hungry it makes them. */
public final class Swimming {
	/** How much of their speed the cold takes from someone who is fully cold. */
	private static final float COLD = 0.4F;

	/** How many times as much hunger swimming costs in this ocean. The game takes half a drumstick every 400 blocks. */
	private static final float HUNGRIER = 3;

	private Swimming() {
	}

	/** For the mixin: what to multiply the hunger from moving with. */
	public static float hunger(Player player) {
		if (!player.isInWater()) {
			return 1;
		}
		float hunger = DivingPiece.LEGGINGS.isWornBy(player) ? DivingPiece.HUNGER : 1;
		return Depths.isOcean(player.level()) ? hunger * HUNGRIER : hunger;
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
