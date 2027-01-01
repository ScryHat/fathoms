package com.scryhat.fathoms;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** How fast players swim, and how hungry it makes them. */
public final class Swimming {
	/** How much of their speed the cold takes from someone who is fully cold. */
	private static final float COLD = 0.4F;

	/** The game takes half a drumstick every this many blocks. */
	private static final float BLOCKS_PER_HUNGER = 400;

	private Swimming() {
	}

	/** For the mixin: what to multiply the hunger from moving with. */
	public static float hunger(Player player) {
		// In a metal suit nobody swims.
		if (!player.isInWater() || DivingSuit.isHeavy(player)) {
			return 1;
		}
		float hunger = DivingPiece.LEGGINGS.isWornBy(player) ? 1 - Setting.KELP_HUNGER.part() : 1;
		return Depths.isOcean(player.level()) ? hunger * BLOCKS_PER_HUNGER / (float) Setting.WATER_HUNGER.get() : hunger;
	}

	/** For the mixins: what to multiply the speed with. Players move themselves, so this runs on the client too. */
	public static float speed(LivingEntity entity) {
		if (!(entity instanceof Player)) {
			return 1;
		}
		float speed = DivingPiece.FLIPPERS.isWornBy(entity) ? 1 + Setting.KELP_SWIMMING.part() : 1;
		return speed * cold(entity);
	}

	/** What the cold leaves of someone's speed. */
	static float cold(LivingEntity entity) {
		return Depths.isOcean(entity.level()) ? 1 - COLD * entity.getPercentFrozen() : 1;
	}
}
