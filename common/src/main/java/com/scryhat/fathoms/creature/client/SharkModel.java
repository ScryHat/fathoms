package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** The body bends in a wave that gets wider toward the tail. */
final class SharkModel extends EntityModel<HunterState> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart snout;
	private final ModelPart jaw;
	private final ModelPart tail;
	private final ModelPart tailEnd;
	private final ModelPart fluke;
	private final ModelPart leftFin;
	private final ModelPart rightFin;

	SharkModel(LayerDefinition shape) {
		super(shape.bakeRoot());
		body = root().getChild("body");
		head = body.getChild("head");
		snout = head.getChild("snout");
		jaw = head.getChild("jaw");
		tail = body.getChild("tail");
		tailEnd = tail.getChild("tail_end");
		fluke = tailEnd.getChild("fluke");
		leftFin = body.getChild("left_fin");
		rightFin = body.getChild("right_fin");
	}

	@Override
	public void setupAnim(HunterState state) {
		super.setupAnim(state);
		float wave = state.stroke;
		body.xRot = state.xRot * Mth.DEG_TO_RAD;
		body.yRot = Mth.sin(wave) * 0.05F;
		head.yRot = -Mth.sin(wave - 0.4F) * 0.07F;
		tail.yRot = Mth.sin(wave - 0.9F) * 0.16F;
		tailEnd.yRot = Mth.sin(wave - 1.7F) * 0.25F;
		fluke.yRot = Mth.sin(wave - 2.4F) * 0.3F;
		leftFin.zRot += Mth.sin(wave * 0.5F) * 0.06F;
		rightFin.zRot -= Mth.sin(wave * 0.5F) * 0.06F;
		jaw.xRot += state.strike * 0.7F;
		snout.xRot -= state.strike * 0.28F;
		head.xRot -= state.strike * 0.12F;
	}
}
