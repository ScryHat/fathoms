package com.scryhat.fathoms;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** What differs between Minecraft versions. This is for 26.4. */
final class Versioned {
	private Versioned() {
	}

	static BlockBehaviour.Properties glassSounds(BlockBehaviour.Properties properties) {
		return properties.sound(BlockSoundSets.GLASS);
	}

	static StructureTemplate template(ServerLevel level, Identifier id) {
		return level.getStructureTemplateManager().getOrEmpty(id);
	}
}
