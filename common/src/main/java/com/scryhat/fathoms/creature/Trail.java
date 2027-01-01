package com.scryhat.fathoms.creature;

import net.minecraft.util.Mth;

/**
 * Where a long creature came from, so that its body follows its head around every bend. Only on the client. It remembers which way the
 * head faced every quarter of a block. While the head stays in place the body doesn't move, also when the head looks around.
 */
public final class Trail {
	private static final double STEP = 0.25;

	/** How many blocks each part is long. */
	private final double partLength;
	private final float[] yaws;
	private final float[] pitches;
	private int newest = -1;
	private double left;
	/** Which way each part faces. The first ones are of the tick before. */
	private final float[] oldYaw;
	private final float[] oldPitch;
	private final float[] yaw;
	private final float[] pitch;

	Trail(int parts, double partLength) {
		this.partLength = partLength;
		yaws = new float[(int) Math.ceil(parts * partLength / STEP) + 2];
		pitches = new float[yaws.length];
		oldYaw = new float[parts];
		oldPitch = new float[parts];
		yaw = new float[parts];
		pitch = new float[parts];
	}

	/** When it just appeared, or was moved far away, its body is straight and faces this way. */
	void tick(boolean appeared, double moved, float headYaw, float headPitch, float bodyYaw) {
		boolean first = appeared || newest < 0 || moved > 8;
		if (first) {
			headYaw = bodyYaw;
			headPitch = 0;
		}
		for (left = first ? yaws.length * STEP : left + moved; left >= STEP; left -= STEP) {
			newest = (newest + 1) % yaws.length;
			yaws[newest] = headYaw;
			pitches[newest] = headPitch;
		}
		for (int part = 0; part < yaw.length; part++) {
			int at = Math.floorMod(newest - (int) Math.round((part + 0.5) * partLength / STEP), yaws.length);
			oldYaw[part] = first ? yaws[at] : yaw[part];
			oldPitch[part] = first ? pitches[at] : pitch[part];
			yaw[part] = Mth.rotLerp(0.6F, oldYaw[part], yaws[at]);
			pitch[part] = Mth.lerp(0.6F, oldPitch[part], pitches[at]);
		}
	}

	public int parts() {
		return yaw.length;
	}

	public float yaw(int part, float partialTick) {
		return Mth.rotLerp(partialTick, oldYaw[part], yaw[part]);
	}

	public float pitch(int part, float partialTick) {
		return Mth.lerp(partialTick, oldPitch[part], pitch[part]);
	}
}
