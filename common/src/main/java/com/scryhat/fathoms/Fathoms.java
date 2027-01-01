package com.scryhat.fathoms;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Names that are used all over the mod. What is in the ocean is made by scripts/generate.py. */
public final class Fathoms {
	public static final String MOD_ID = "scryhatfathoms";
	/** The ocean. */
	public static final ResourceKey<Level> OCEAN = ResourceKey.create(Registries.DIMENSION, id("fathoms"));

	private Fathoms() {
	}

	public static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(MOD_ID, name);
	}
}
