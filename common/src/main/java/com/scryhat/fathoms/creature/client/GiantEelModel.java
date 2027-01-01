package com.scryhat.fathoms.creature.client;

import com.scryhat.fathoms.creature.GiantEel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The head leads, and every part behind it takes the same way. */
final class GiantEelModel extends EntityModel<HunterState> {
	private final ModelPart head;
	private final ModelPart snout;
	private final ModelPart jaw;
	private final ModelPart throat;
	private final ModelPart[] parts = new ModelPart[GiantEel.PARTS];

	GiantEelModel() {
		super(GiantEelShape.create().bakeRoot());
		head = root().getChild("body");
		snout = head.getChild("snout");
		jaw = head.getChild("jaw");
		throat = head.getChild("throat");
		ModelPart before = head;
		for (int i = 0; i < parts.length; i++) {
			parts[i] = before.getChild(i < parts.length - 1 ? "part" + i : "tail");
			before = parts[i];
		}
	}

	@Override
	public void setupAnim(HunterState state) {
		super.setupAnim(state);
		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		for (int i = 0; i < parts.length; i++) {
			parts[i].yRot = state.bendYaw[i] + Mth.sin(state.stroke - i * 0.8F) * 0.09F;
			parts[i].xRot = state.bendPitch[i];
		}
		// It breathes with its mouth, like morays do.
		jaw.xRot += 0.05F + Mth.sin(state.ageInTicks * 0.1F) * 0.05F + state.strike * 0.6F;
		snout.xRot -= state.strike * 0.35F;
		throat.z -= state.strike * 9;
	}
}
