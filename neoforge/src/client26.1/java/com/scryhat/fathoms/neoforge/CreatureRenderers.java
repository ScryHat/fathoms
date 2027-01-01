package com.scryhat.fathoms.neoforge;

import com.scryhat.fathoms.creature.Creatures;
import com.scryhat.fathoms.creature.client.HunterRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** For Minecraft 26.1 to 26.3. */
final class CreatureRenderers {
	private CreatureRenderers() {
	}

	static void register(IEventBus modBus) {
		modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
				Creatures.ALL.forEach(creature -> event.registerEntityRenderer(creature.type(), HunterRenderer.all().get(creature.name()))));
	}
}
