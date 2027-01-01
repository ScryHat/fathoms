package com.scryhat.fathoms.fabric;

import net.fabricmc.api.ClientModInitializer;

/** Fabric entrypoint for what only players see. */
public final class FathomsFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CreatureRenderers.register();
	}
}
