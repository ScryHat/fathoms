package com.scryhat.fathoms.creature.client;

import com.scryhat.fathoms.Fathoms;
import com.mojang.blaze3d.vertex.PoseStack;
import com.scryhat.fathoms.creature.Leviathan;
import com.scryhat.fathoms.creature.SeaHunter;
import com.scryhat.fathoms.creature.Snatcher;
import com.scryhat.fathoms.creature.Trail;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class HunterRenderer extends MobRenderer<SeaHunter, HunterState, EntityModel<HunterState>> {
	private final Identifier texture;

	/** With lights that come on one after another. */
	private static HunterRenderer leviathan(EntityRendererProvider.Context context) {
		HunterRenderer renderer = new HunterRenderer(context, "leviathan", new LeviathanModel(false), 2.5F, false);
		RenderType glow = RenderTypes.eyes(Fathoms.id("textures/entity/leviathan_glow.png"));
		LeviathanModel lights = new LeviathanModel(true);
		renderer.addLayer(new RenderLayer<>(renderer) {
			@Override
			public void submit(PoseStack pose, SubmitNodeCollector collector, int light, HunterState state, float yaw, float pitch) {
				if (state.lit > 0) {
					pose.pushPose();
					// Smaller and closer by as much looks the same, but with less fog, so its lights are seen from further away than itself.
					// Not when it is close, or the lights behind its head would shine through that.
					float far = Math.clamp((Mth.sqrt((float) state.distanceToCameraSq) - 12) / 10, 0, 1);
					pose.last().pose().scaleLocal(1 - 0.6F * state.inSight * far);
					collector.order(1).submitModel(lights, state, pose, glow, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
					pose.popPose();
				}
			}
		});
		return renderer;
	}

	private HunterRenderer(EntityRendererProvider.Context context, String name, EntityModel<HunterState> model, float shadow, boolean glows) {
		super(context, model, shadow);
		texture = Fathoms.id("textures/entity/" + name + ".png");
		if (glows) {
			RenderType glow = RenderTypes.eyes(Fathoms.id("textures/entity/" + name + "_glow.png"));
			addLayer(new EyesLayer<>(this) {
				@Override
				public RenderType renderType() {
					return glow;
				}
			});
		}
	}

	/** By the name of the creature. */
	public static Map<String, EntityRendererProvider<SeaHunter>> all() {
		return Map.of("leviathan", HunterRenderer::leviathan,
				"giant_eel", context -> new HunterRenderer(context, "giant_eel", new GiantEelModel(), 0.5F, true),
				"anglerfish", context -> new HunterRenderer(context, "anglerfish", new AnglerfishModel(), 0.5F, true),
				"reef_shark", context -> shark(context, "reef_shark", ReefSharkShape.create(), 0.4F),
				"tiger_shark", context -> shark(context, "tiger_shark", TigerSharkShape.create(), 0.8F),
				"great_white_shark", context -> shark(context, "great_white_shark", GreatWhiteSharkShape.create(), 1.5F),
				"whale_shark", context -> shark(context, "whale_shark", WhaleSharkShape.create(), 2),
				"snatcher", context -> new HunterRenderer(context, "snatcher", new SnatcherModel(), 0.8F, true));
	}

	private static HunterRenderer shark(EntityRendererProvider.Context context, String name, LayerDefinition shape, float shadow) {
		return new HunterRenderer(context, name, new SharkModel(shape), shadow, false);
	}

	private static boolean isAllInSight(Leviathan leviathan, float partialTick) {
		Entity viewer = Minecraft.getInstance().getCameraEntity();
		if (viewer == null) {
			return false;
		}
		Vec3 eyes = viewer.getEyePosition(partialTick);
		Vec3 part = leviathan.center();
		for (int i = 0; i < Leviathan.PARTS; i++) {
			if (leviathan.level().clip(new ClipContext(eyes, part, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, leviathan)).getType()
					!= HitResult.Type.MISS) {
				return false;
			}
			part = part.subtract(Vec3.directionFromRotation(leviathan.trail().pitch(i, partialTick), leviathan.trail().yaw(i, partialTick)).scale(3));
		}
		return true;
	}

	@Override
	public Identifier getTextureLocation(HunterState state) {
		return texture;
	}

	/** The body of a long one can be in sight when its head isn't. */
	@Override
	protected boolean affectedByCulling(SeaHunter entity) {
		return entity.trail() == null;
	}

	@Override
	public HunterState createRenderState() {
		return new HunterState();
	}

	@Override
	public void extractRenderState(SeaHunter entity, HunterState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.stroke = entity.stroke(partialTick);
		state.strike = entity.strike(partialTick);
		state.hold = entity.hold(partialTick);
		if (entity instanceof Snatcher snatcher) {
			state.bodyRot = snatcher.armsYaw(partialTick);
			state.xRot = snatcher.armsPitch(partialTick);
		}
		if (entity instanceof Leviathan leviathan) {
			state.lit = leviathan.lit(partialTick);
			if (state.lit > 0) {
				// Not behind a rock, or its lights would be drawn in front of that.
				leviathan.inSight = SeaHunter.approach(leviathan.inSight, isAllInSight(leviathan, partialTick) ? 1 : 0, 0.05F);
			}
			state.inSight = leviathan.inSight;
		}
		Trail trail = entity.trail();
		if (trail != null) {
			if (state.bendYaw.length != trail.parts()) {
				state.bendYaw = new float[trail.parts()];
				state.bendPitch = new float[trail.parts()];
			}
			float yaw = state.bodyRot;
			float pitch = state.xRot;
			for (int i = 0; i < trail.parts(); i++) {
				float nextYaw = trail.yaw(i, partialTick);
				float nextPitch = trail.pitch(i, partialTick);
				state.bendYaw[i] = Mth.wrapDegrees(nextYaw - yaw) * Mth.DEG_TO_RAD;
				state.bendPitch[i] = (nextPitch - pitch) * Mth.DEG_TO_RAD;
				yaw = nextYaw;
				pitch = nextPitch;
			}
		}
	}
}
