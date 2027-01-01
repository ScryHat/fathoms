package com.scryhat.fathoms.creature.client;

import com.scryhat.fathoms.Fathoms;
import com.scryhat.fathoms.creature.SeaHunter;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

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
		return Map.of("anglerfish", context -> new HunterRenderer(context, "anglerfish", new AnglerfishModel(), 0.5F, true),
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
	}
}
