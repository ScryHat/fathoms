package com.scryhat.fathoms.fabric;

import com.scryhat.fathoms.Content;
import com.scryhat.fathoms.creature.CreatureCommand;
import com.scryhat.fathoms.creature.Creatures;
import com.scryhat.fathoms.creature.SeaHunter;
import com.scryhat.fathoms.creature.Setting;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;

/** Fabric entrypoint. */
public final class FathomsFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		Content.registerBlocks((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
		Content.registerItems((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
		Creatures.registerTypes((id, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type));
		Creatures.registerItems((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
		Creatures.ALL.forEach(FathomsFabric::register);
		CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> CreatureCommand.register(dispatcher));
		ServerLifecycleEvents.SERVER_STARTING.register(server -> Setting.load(server.getServerDirectory()));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(tab -> Creatures.eggs().forEach(tab::accept));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> Content.gear().forEach(tab::accept));
	}

	private static <T extends SeaHunter> void register(Creatures.Creature<T> creature) {
		FabricDefaultAttributeRegistry.register(creature.type(), SeaHunter.attributes());
		SpawnPlacements.register(creature.type(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, creature.spawnRule());
	}
}
