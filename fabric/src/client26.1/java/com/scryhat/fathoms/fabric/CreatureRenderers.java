package com.scryhat.fathoms.fabric;

import com.scryhat.fathoms.creature.Creatures;
import com.scryhat.fathoms.creature.client.HunterRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/** For Minecraft 26.1 to 26.3. */
final class CreatureRenderers {
	private CreatureRenderers() {
	}

	static void register() {
		Creatures.ALL.forEach(creature -> EntityRendererRegistry.register(creature.type(), HunterRenderer.all().get(creature.name())));
	}
}
