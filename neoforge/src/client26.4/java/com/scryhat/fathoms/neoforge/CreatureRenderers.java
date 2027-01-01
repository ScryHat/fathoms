package com.scryhat.fathoms.neoforge;

import com.scryhat.fathoms.Fathoms;
import com.scryhat.fathoms.creature.client.HunterRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

/** For Minecraft 26.4, where renderers are in a registry, under the name of what they draw. */
final class CreatureRenderers {
	private CreatureRenderers() {
	}

	static void register(IEventBus modBus) {
		modBus.addListener((RegisterEvent event) -> event.register(ClientRegistries.ENTITY_RENDERER, registry ->
				HunterRenderer.all().forEach((name, renderer) -> registry.register(Fathoms.id(name), renderer))));
	}
}
