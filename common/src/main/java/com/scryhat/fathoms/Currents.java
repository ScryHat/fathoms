package com.scryhat.fathoms;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Bubble columns in this ocean are warm currents. They carry players much faster than elsewhere, down over magma and up over soul sand. */
public final class Currents {
	/** How many blocks over the magma a current lets go, so that nobody lands on it. */
	private static final int LETS_GO = 4;

	private Currents() {
	}

	/** For the mixin: moves someone in a bubble column. Players move themselves, so this runs on the client too. False if the game should. */
	public static boolean carry(Player player, boolean down) {
		if (!Depths.isOcean(player.level())) {
			return false;
		}
		Vec3 movement = player.getDeltaMovement();
		double speed = Setting.WATER_CURRENT.perTick();
		double y;
		if (!down) {
			y = Math.max(movement.y, Math.min(speed, movement.y + speed / 4));
		} else if (endsBelow(player)) {
			y = movement.y * 0.6;
		} else {
			y = Math.min(movement.y, Math.max(-speed, movement.y - speed / 4));
		}
		player.setDeltaMovement(movement.x, y, movement.z);
		player.resetFallDistance();
		return true;
	}

	private static boolean endsBelow(Player player) {
		for (int i = 1; i <= LETS_GO; i++) {
			if (!player.level().getBlockState(player.blockPosition().below(i)).is(Blocks.BUBBLE_COLUMN)) {
				return true;
			}
		}
		return false;
	}

	/** Whether someone is in one, where it is warm. */
	static boolean isIn(Player player) {
		return player.level().getBlockState(player.blockPosition()).is(Blocks.BUBBLE_COLUMN)
				|| player.level().getBlockState(player.blockPosition().above()).is(Blocks.BUBBLE_COLUMN);
	}
}
