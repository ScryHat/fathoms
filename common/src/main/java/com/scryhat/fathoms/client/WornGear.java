package com.scryhat.fathoms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.scryhat.fathoms.Fathoms;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import org.jspecify.annotations.Nullable;

/** The parts of the gear that stand out from the body. Their shapes and textures come from scripts/gear.py. */
public final class WornGear {
	/** The shape, its texture, and what of it glows in the dark. */
	private record Look(ModelPart shape, RenderType texture, @Nullable RenderType glow) {
	}

	/** By the name of the equipment asset. */
	private static final Map<String, Look> LOOKS = new HashMap<>();

	private WornGear() {
	}

	/** For the mixin: right after the game has drawn the flat armor, so the body already has its pose. */
	public static void submit(PoseStack pose, SubmitNodeCollector collector, int light, HumanoidRenderState state, HumanoidModel<?> body) {
		draw(pose, collector, light, state.headEquipment, Map.of("head", body.head));
		draw(pose, collector, light, state.chestEquipment, Map.of("body", body.body, "right_arm", body.rightArm, "left_arm", body.leftArm));
		draw(pose, collector, light, state.legsEquipment, Map.of("right_leg", body.rightLeg, "left_leg", body.leftLeg));
		draw(pose, collector, light, state.feetEquipment, Map.of("right_foot", body.rightLeg, "left_foot", body.leftLeg));
	}

	private static void draw(PoseStack pose, SubmitNodeCollector collector, int light, ItemStack worn, Map<String, ModelPart> places) {
		Equippable equippable = worn.get(DataComponents.EQUIPPABLE);
		if (equippable == null || equippable.assetId().isEmpty() || !equippable.assetId().get().identifier().getNamespace().equals(Fathoms.MOD_ID)) {
			return;
		}
		Look look = LOOKS.computeIfAbsent(equippable.assetId().get().identifier().getPath(), WornGear::look);
		ModelPart shape = look.shape;
		places.forEach((name, place) -> {
			if (shape.hasChild(name)) {
				pose.pushPose();
				place.translateAndRotate(pose);
				collector.submitModelPart(shape.getChild(name), pose, look.texture, light, OverlayTexture.NO_OVERLAY, null);
				if (look.glow != null) {
					collector.order(1).submitModelPart(shape.getChild(name), pose, look.glow, light, OverlayTexture.NO_OVERLAY, null);
				}
				pose.popPose();
			}
		});
	}

	private static Look look(String name) {
		LayerDefinition shape = switch (name) {
			case "kelp" -> KelpShape.create();
			case "sharkskin" -> SharkskinShape.create();
			case "deepglow" -> DeepglowShape.create();
			case "abyssal" -> AbyssalShape.create();
			default -> MetalSuitShape.create();
		};
		String texture = "textures/entity/gear/" + name;
		boolean glows = name.equals("deepglow") || name.equals("abyssal");
		return new Look(shape.bakeRoot().getChild("gear"), RenderTypes.entityCutout(Fathoms.id(texture + ".png")),
				glows ? RenderTypes.eyes(Fathoms.id(texture + "_glow.png")) : null);
	}
}
