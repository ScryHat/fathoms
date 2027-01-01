package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Its light sways and bobs, and the rest hardly moves until it snaps. */
final class AnglerfishModel extends EntityModel<HunterState> {
	private final ModelPart body;
	private final ModelPart snout;
	private final ModelPart jaw;
	private final ModelPart stalk;
	private final ModelPart stalkEnd;
	private final ModelPart leftFin;
	private final ModelPart rightFin;
	private final ModelPart tail;
	private final ModelPart tailFin;

	AnglerfishModel() {
		super(AnglerfishShape.create().bakeRoot());
		body = root().getChild("body");
		snout = body.getChild("snout");
		jaw = body.getChild("jaw");
		stalk = body.getChild("stalk");
		stalkEnd = stalk.getChild("stalk_end");
		leftFin = body.getChild("left_fin");
		rightFin = body.getChild("right_fin");
		tail = body.getChild("tail");
		tailFin = tail.getChild("tail_fin");
	}

	@Override
	public void setupAnim(HunterState state) {
		super.setupAnim(state);
		float wave = state.stroke;
		body.xRot = state.xRot * Mth.DEG_TO_RAD;
		tail.yRot = Mth.sin(wave) * 0.18F;
		tailFin.yRot = Mth.sin(wave - 0.8F) * 0.3F;
		leftFin.zRot += Mth.sin(wave * 0.7F) * 0.2F;
		rightFin.zRot -= Mth.sin(wave * 0.7F) * 0.2F;
		stalk.zRot = Mth.sin(wave * 0.45F) * 0.18F;
		stalk.xRot += Mth.sin(wave * 0.3F) * 0.1F - state.strike * 0.5F;
		stalkEnd.xRot += Mth.sin(wave * 0.3F - 0.6F) * 0.12F;
		jaw.xRot += state.strike * 0.75F;
		snout.xRot -= state.strike * 0.4F;
	}
}
