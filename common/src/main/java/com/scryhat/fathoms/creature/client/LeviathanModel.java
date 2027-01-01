package com.scryhat.fathoms.creature.client;

import com.scryhat.fathoms.creature.Leviathan;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** The head leads, like with the eel. A second one of these draws only the lights, and only the ones that are on. */
final class LeviathanModel extends EntityModel<HunterState> {
	/** Which parts have fins. */
	private static final int[] FIN_PARTS = {1, 4};

	private final boolean lights;
	private final ModelPart head;
	private final ModelPart snout;
	private final ModelPart jaw;
	private final ModelPart leftFrill;
	private final ModelPart rightFrill;
	private final ModelPart[] fins;
	private final ModelPart[] parts = new ModelPart[Leviathan.PARTS];

	LeviathanModel(boolean lights) {
		super(LeviathanShape.create().bakeRoot());
		this.lights = lights;
		head = root().getChild("body");
		snout = head.getChild("snout");
		jaw = head.getChild("jaw");
		leftFrill = head.getChild("left_frill");
		rightFrill = head.getChild("right_frill");
		ModelPart before = head;
		for (int i = 0; i < parts.length; i++) {
			parts[i] = before.getChild(i < parts.length - 1 ? "part" + i : "tail");
			before = parts[i];
		}
		fins = new ModelPart[] {parts[FIN_PARTS[0]].getChild("left_fin"), parts[FIN_PARTS[0]].getChild("right_fin"),
				parts[FIN_PARTS[1]].getChild("left_back_fin"), parts[FIN_PARTS[1]].getChild("right_back_fin")};
	}

	@Override
	public void setupAnim(HunterState state) {
		super.setupAnim(state);
		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		for (int i = 0; i < parts.length; i++) {
			parts[i].yRot = state.bendYaw[i] + Mth.sin(state.stroke - i * 0.7F) * 0.07F;
			parts[i].xRot = state.bendPitch[i];
		}
		for (int i = 0; i < fins.length; i++) {
			float side = i % 2 == 0 ? 1 : -1;
			fins[i].zRot += side * Mth.sin(state.stroke * 0.7F - i / 2) * 0.2F;
			// Folded back while it cruises, and spread when it has noticed somebody.
			fins[i].yRot -= side * (1 - Math.clamp((state.lit - FIN_PARTS[i / 2]) / 2, 0, 1)) * 0.45F;
		}
		float awake = Math.clamp(state.lit / 3, 0, 1);
		float breath = Mth.sin(state.ageInTicks * 0.05F);
		jaw.xRot += 0.02F + breath * 0.02F + awake * 0.12F + state.strike * 0.6F;
		snout.xRot -= awake * 0.06F + state.strike * 0.35F;
		leftFrill.yRot += awake * (0.85F + breath * 0.06F);
		rightFrill.yRot -= awake * (0.85F + breath * 0.06F);
		if (lights) {
			for (ModelPart part : new ModelPart[] {head, snout, jaw, leftFrill, rightFrill}) {
				part.skipDraw = !isLit(state, 0);
			}
			for (int i = 0; i < parts.length; i++) {
				parts[i].skipDraw = !isLit(state, i + 1);
			}
			for (int i = 0; i < fins.length; i++) {
				fins[i].skipDraw = !isLit(state, FIN_PARTS[i / 2] + 1);
			}
		}
	}

	/** They flicker when they come on. */
	private static boolean isLit(HunterState state, int part) {
		float since = state.lit - part;
		return since > 0.9F || since > 0.1F && (int) state.ageInTicks % 4 < 2;
	}
}
