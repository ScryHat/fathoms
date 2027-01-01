package com.scryhat.fathoms.neoforge;

import com.scryhat.fathoms.Content;
import com.scryhat.fathoms.Fathoms;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge entrypoint. */
@Mod(Fathoms.MOD_ID)
public final class FathomsNeoForge {
	public FathomsNeoForge(IEventBus modBus) {
		modBus.addListener((RegisterEvent event) -> {
			event.register(Registries.BLOCK, registry -> Content.registerBlocks(registry::register));
			event.register(Registries.ITEM, registry -> Content.registerItems(registry::register));
		});
		modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
			if (event.getTabKey() == CreativeModeTabs.COMBAT) {
				Content.gear().forEach(event::accept);
			}
		});
	}
}
