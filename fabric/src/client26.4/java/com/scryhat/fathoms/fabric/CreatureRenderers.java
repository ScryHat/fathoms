package com.scryhat.fathoms.fabric;

import com.scryhat.fathoms.Fathoms;
import com.scryhat.fathoms.creature.client.HunterRenderer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;

/** For Minecraft 26.4, where renderers are in a registry, under the name of what they draw. */
final class CreatureRenderers {
	private CreatureRenderers() {
	}

	static void register() {
		HunterRenderer.all().forEach((name, renderer) -> Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, Fathoms.id(name), renderer));
	}
}
