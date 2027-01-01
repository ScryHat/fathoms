package com.scryhat.fathoms.fabric;

import com.scryhat.fathoms.Content;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;

/** Fabric entrypoint. */
public final class FathomsFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		Content.registerBlocks((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
		Content.registerItems((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> Content.gear().forEach(tab::accept));
	}
}
