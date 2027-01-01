package com.scryhat.fathoms.creature.client;

import com.scryhat.fathoms.Fathoms;
import com.scryhat.fathoms.creature.SeaHunter;
import com.scryhat.fathoms.creature.Snatcher;
import com.scryhat.fathoms.creature.Trail;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public final class HunterRenderer extends MobRenderer<SeaHunter, HunterState, EntityModel<HunterState>> {
	private final Identifier texture;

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
		return Map.of("giant_eel", context -> new HunterRenderer(context, "giant_eel", new GiantEelModel(), 0.5F, true),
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
