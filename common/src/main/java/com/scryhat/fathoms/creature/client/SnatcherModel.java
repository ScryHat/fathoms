package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Its arms trail together, spread wide to strike, and close around what it holds. */
final class SnatcherModel extends EntityModel<HunterState> {
	private final ModelPart body;
	private final ModelPart mantle;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart upperBeak;
	private final ModelPart lowerBeak;
	private final ModelPart[] arms = new ModelPart[8];
	private final ModelPart[] tentacles = new ModelPart[2];

	SnatcherModel() {
		super(SnatcherShape.create().bakeRoot());
		body = root().getChild("body");
		mantle = body.getChild("mantle_middle");
		leftWing = mantle.getChild("mantle_end").getChild("left_wing");
		rightWing = mantle.getChild("mantle_end").getChild("right_wing");
		ModelPart head = body.getChild("head");
		upperBeak = head.getChild("upper_beak");
		lowerBeak = head.getChild("lower_beak");
		for (int i = 0; i < arms.length; i++) {
			arms[i] = head.getChild("arm" + i);
		}
		tentacles[0] = head.getChild("left_tentacle");
		tentacles[1] = head.getChild("right_tentacle");
	}

	@Override
	public void setupAnim(HunterState state) {
		super.setupAnim(state);
		float wave = state.stroke;
		body.xRot = state.xRot * Mth.DEG_TO_RAD;
		float flap = Mth.sin(wave) * 0.3F;
		leftWing.zRot += flap;
		rightWing.zRot -= flap;
		mantle.xRot = Mth.sin(wave - 1) * 0.05F;
		float bite = state.hold * (0.5F + 0.5F * Mth.sin(state.ageInTicks * 0.63F));
		upperBeak.xRot -= state.strike * 0.3F + bite * 0.4F;
		lowerBeak.xRot += state.strike * 0.3F + bite * 0.4F;
		for (int i = 0; i < arms.length; i++) {
			float own = Mth.sin(wave * 0.8F + i * 1.9F);
			ModelPart middle = arms[i].getChild("middle");
			ModelPart end = middle.getChild("end");
			arms[i].xRot += own * 0.06F - state.strike * 0.75F - state.hold * 0.55F;
			middle.xRot += Mth.sin(wave * 0.8F + i * 1.9F - 0.8F) * 0.1F - state.strike * 0.1F + state.hold * 0.75F;
			end.xRot += Mth.sin(wave * 0.8F + i * 1.9F - 1.6F) * 0.16F - state.strike * 0.25F + state.hold * 0.9F;
		}
		for (int i = 0; i < tentacles.length; i++) {
			float side = i == 0 ? 1 : -1;
			ModelPart middle = tentacles[i].getChild("middle");
			tentacles[i].yRot += side * (Mth.sin(wave * 0.6F) * 0.05F - state.hold * 0.5F - state.strike * 0.35F);
			middle.yRot += side * (Mth.sin(wave * 0.6F - 1) * 0.08F + state.hold * 1.3F);
			middle.getChild("club").yRot += side * state.hold * 0.9F;
			middle.xRot += Mth.sin(wave * 0.6F + i - 1) * 0.08F;
		}
	}
}
