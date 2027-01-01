package com.scryhat.fathoms;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

/** The blocks and items of the mod. Each loader calls the register methods at its own time. */
public final class Content {
	public static PortalBlock portal;
	/** Over all of the ocean. The game must not take it for the sea floor, so it isn't a solid block by its rules. */
	public static Block ceiling;
	public static Item mask;
	public static Item suit;
	public static Item leggings;
	public static Item flippers;

	private Content() {
	}

	public static void registerBlocks(BiConsumer<Identifier, Block> registry) {
		Identifier id = Fathoms.id("portal");
		portal = new PortalBlock(Versioned.glassSounds(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id))
				.noCollision().strength(-1.0F).lightLevel(state -> 11).pushReaction(PushReaction.IMMOVEABLE)));
		registry.accept(id, portal);
		id = Fathoms.id("ice_ceiling");
		ceiling = new Block(Versioned.glassSounds(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id))
				.strength(-1.0F, 3600000.0F).noOcclusion().forceSolidOff().noLootTable().isValidSpawn((state, level, pos, type) -> false)
				.friction(0.98F).pushReaction(PushReaction.IMMOVEABLE)));
		registry.accept(id, ceiling);
	}

	public static void registerItems(BiConsumer<Identifier, Item> registry) {
		mask = register(registry, DivingPiece.MASK);
		suit = register(registry, DivingPiece.SUIT);
		leggings = register(registry, DivingPiece.LEGGINGS);
		flippers = register(registry, DivingPiece.FLIPPERS);
	}

	/** In the order to show them in. */
	public static List<Item> gear() {
		return List.of(mask, suit, leggings, flippers);
	}

	private static Item register(BiConsumer<Identifier, Item> registry, DivingPiece piece) {
		Identifier id = Fathoms.id("kelp_" + piece.id());
		Item item = new Item(piece.properties(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
		registry.accept(id, item);
		return item;
	}
}
