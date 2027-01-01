package com.scryhat.fathoms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.scryhat.fathoms.Content;
import com.scryhat.fathoms.DivingSuit;
import com.scryhat.fathoms.Fathoms;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** The parts of the gear that stand out from the body. Their shapes and textures come from scripts/gear.py. */
public final class WornGear {
	private static final Map<String, RenderType> LOOKS = new HashMap<>();
	private static @Nullable ModelPart metal;
	private static @Nullable ModelPart kelp;

	private WornGear() {
	}

	/** For the mixin: right after the game has drawn the flat armor, so the body already has its pose. */
	public static void submit(PoseStack pose, SubmitNodeCollector collector, int light, HumanoidRenderState state, HumanoidModel<?> body) {
		if (metal == null || kelp == null) {
			metal = MetalSuitShape.create().bakeRoot().getChild("gear");
			kelp = KelpShape.create().bakeRoot().getChild("gear");
		}
		draw(pose, collector, light, state.headEquipment, Map.of("head", body.head));
		draw(pose, collector, light, state.chestEquipment, Map.of("body", body.body, "right_arm", body.rightArm, "left_arm", body.leftArm));
		draw(pose, collector, light, state.legsEquipment, Map.of("right_leg", body.rightLeg, "left_leg", body.leftLeg));
		draw(pose, collector, light, state.feetEquipment, Map.of("right_foot", body.rightLeg, "left_foot", body.leftLeg));
	}

	private static void draw(PoseStack pose, SubmitNodeCollector collector, int light, ItemStack worn, Map<String, ModelPart> places) {
		if (worn.isEmpty()) {
			return;
		}
		String suit = DivingSuit.nameOf(worn);
		boolean isKelp = worn.is(Content.mask) || worn.is(Content.suit) || worn.is(Content.flippers);
		if (suit == null && !isKelp) {
			return;
		}
		ModelPart shape = suit != null ? metal : kelp;
		RenderType look = LOOKS.computeIfAbsent(suit != null ? suit : "kelp",
				name -> RenderTypes.armorCutoutNoCull(Fathoms.id("textures/entity/gear/" + name + ".png")));
		places.forEach((name, place) -> {
			if (shape.hasChild(name)) {
				pose.pushPose();
				place.translateAndRotate(pose);
				collector.submitModelPart(shape.getChild(name), pose, look, light, OverlayTexture.NO_OVERLAY, null);
				pose.popPose();
			}
		});
	}
}
