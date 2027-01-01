package com.scryhat.fathoms.neoforge;

import com.scryhat.fathoms.Content;
import com.scryhat.fathoms.Fathoms;
import com.scryhat.fathoms.creature.CreatureCommand;
import com.scryhat.fathoms.creature.Creatures;
import com.scryhat.fathoms.creature.SeaHunter;
import com.scryhat.fathoms.creature.Setting;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge entrypoint. */
@Mod(Fathoms.MOD_ID)
public final class FathomsNeoForge {
	public FathomsNeoForge(IEventBus modBus, Dist dist) {
		modBus.addListener((RegisterEvent event) -> {
			event.register(Registries.BLOCK, registry -> Content.registerBlocks(registry::register));
			event.register(Registries.ITEM, registry -> Content.registerItems(registry::register));
			event.register(Registries.ENTITY_TYPE, registry -> Creatures.registerTypes(registry::register));
			event.register(Registries.ITEM, registry -> Creatures.registerItems(registry::register));
		});
		modBus.addListener((EntityAttributeCreationEvent event) ->
				Creatures.ALL.forEach(creature -> event.put(creature.type(), SeaHunter.attributes().build())));
		modBus.addListener((RegisterSpawnPlacementsEvent event) -> Creatures.ALL.forEach(creature -> register(event, creature)));
		NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> CreatureCommand.register(event.getDispatcher()));
		NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> Setting.load(event.getServer().getServerDirectory()));
		if (dist.isClient()) {
			CreatureRenderers.register(modBus);
		}
		modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
			if (event.getTabKey() == CreativeModeTabs.COMBAT) {
				Content.gear().forEach(event::accept);
			} else if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
				Creatures.eggs().forEach(event::accept);
			}
		});
	}

	private static <T extends SeaHunter> void register(RegisterSpawnPlacementsEvent event, Creatures.Creature<T> creature) {
		event.register(creature.type(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, creature.spawnRule(),
				RegisterSpawnPlacementsEvent.Operation.REPLACE);
	}
}
