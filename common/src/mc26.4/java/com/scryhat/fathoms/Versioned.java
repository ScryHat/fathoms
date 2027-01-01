package com.scryhat.fathoms;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.PushReaction;

/** What differs between Minecraft versions. This is for 26.4. */
final class Versioned {
	private Versioned() {
	}

	/** Its sounds, and pistons can't move it. */
	static BlockBehaviour.Properties likeGlass(BlockBehaviour.Properties properties) {
		return properties.sound(BlockSoundSets.GLASS).pushReaction(PushReaction.IMMOVEABLE);
	}

	static StructureTemplate template(ServerLevel level, Identifier id) {
		return level.getStructureTemplateManager().getOrEmpty(id);
	}
}
