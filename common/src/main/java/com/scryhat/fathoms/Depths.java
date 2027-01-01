package com.scryhat.fathoms;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** How deep someone is and how deep they can go. The client works this out as well, for what it shows. */
public final class Depths {
	/** The same numbers as in scripts/generate.py. They tell our terrain from the game's. */
	public static final int SEA_LEVEL = 160;
	public static final int MIN_Y = -896;
	/** How deep anyone can go without gear, and where the cold starts. The terrain in scripts/generate.py fits it. */
	public static final int SHALLOWS = 140;

	/** Where the Deep starts, which is as far as Kelp gear goes. */
	public static final int DEEP = 300;

	private static final double BRIGHT = 60;
	public static final int TRENCH = 600;
	/** About where the deepest trenches end. The wear of a metal suit counts from it. */
	public static final int BOTTOM = 1000;

	private Depths() {
	}

	public static boolean isOcean(Level level) {
		return level.dimension() == Fathoms.OCEAN;
	}

	/** Blocks from the surface to the eyes. */
	public static double depth(LivingEntity entity) {
		return entity.level().getSeaLevel() - entity.getEyeY();
	}

	/** How much of the light from above is left, from 1 down to where it starts to fade, to 0 where the Trench starts. */
	public static float light(double depth) {
		double left = Math.clamp((TRENCH - depth) / (TRENCH - BRIGHT), 0, 1);
		return (float) (left * left);
	}

	/** How well a lantern works in water, from 1 in the Shallows to 0 at the bottom. */
	public static float lanternLight(double depth) {
		return (float) Math.clamp((SEA_LEVEL - MIN_Y - depth) / (SEA_LEVEL - MIN_Y - SHALLOWS), 0, 1);
	}

	public static int limit(LivingEntity entity) {
		return DivingSuit.holding(entity) != null ? SEA_LEVEL - MIN_Y : SHALLOWS + DivingPiece.depth(entity);
	}

	/** Whether someone has their head in water. Air keeps both pressure and more cold away. */
	public static boolean isDiving(LivingEntity entity) {
		return isOcean(entity.level()) && entity.isEyeInFluid(FluidTags.WATER);
	}

	/** How many blocks too deep someone is. 0 or less is fine. */
	public static double tooDeep(Player player) {
		return !isDiving(player) || isImmune(player) ? 0 : depth(player) - limit(player);
	}

	static boolean isImmune(Player player) {
		return player.getAbilities().invulnerable || player.isSpectator();
	}
}
