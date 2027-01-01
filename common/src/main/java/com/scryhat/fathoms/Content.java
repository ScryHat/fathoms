package com.scryhat.fathoms;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** The blocks and items of the mod. Each loader calls the register methods at its own time. */
public final class Content {
	public static PortalBlock portal;
	/** Over all of the ocean. The game must not take it for the sea floor, so it isn't a solid block by its rules. */
	public static Block ceiling;
	public static Item mask;
	public static Item suit;
	public static Item leggings;
	public static Item flippers;
	/** From Tiger Sharks. It keeps water out. */
	public static Item sharkSkin;
	/** Lights the area around whoever holds it. */
	public static Item lantern;
	/** Lights what its holder looks at. */
	public static Item bullseye;

	private Content() {
	}

	public static void registerBlocks(BiConsumer<Identifier, Block> registry) {
		Identifier id = Fathoms.id("portal");
		portal = new PortalBlock(Versioned.likeGlass(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id))
				.noCollision().strength(-1.0F).lightLevel(state -> 11)));
		registry.accept(id, portal);
		id = Fathoms.id("ice_ceiling");
		ceiling = new Block(Versioned.likeGlass(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id))
				.strength(-1.0F, 3600000.0F).noOcclusion().forceSolidOff().noLootTable().isValidSpawn((state, level, pos, type) -> false)
				.friction(0.98F)));
		registry.accept(id, ceiling);
	}

	public static void registerItems(BiConsumer<Identifier, Item> registry) {
		mask = register(registry, DivingPiece.MASK);
		suit = register(registry, DivingPiece.SUIT);
		leggings = register(registry, DivingPiece.LEGGINGS);
		flippers = register(registry, DivingPiece.FLIPPERS);
		DivingSuit.registerItems(registry);
		sharkSkin = new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Fathoms.id("shark_skin"))));
		registry.accept(Fathoms.id("shark_skin"), sharkSkin);
		lantern = lantern(registry, "diving_lantern", "light");
		bullseye = lantern(registry, "bullseye_lantern", "beam", LanternLight.BEAM);
	}

	/** Like a shield: using it puts it in the other hand. */
	private static Item lantern(BiConsumer<Identifier, Item> registry, String name, String lore, Object... numbers) {
		Identifier id = Fathoms.id(name);
		Item item = new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1)
				.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.OFFHAND).build())
				.component(DataComponents.LORE, new ItemLore(List.of(DivingPiece.line(lore, numbers), DivingPiece.line("fades")))));
		registry.accept(id, item);
		return item;
	}

	/** In the order to show them in. */
	public static List<Item> gear() {
		List<Item> gear = new ArrayList<>(List.of(mask, suit, leggings, flippers));
		gear.addAll(DivingSuit.gear());
		gear.addAll(List.of(lantern, bullseye, sharkSkin));
		return gear;
	}

	private static Item register(BiConsumer<Identifier, Item> registry, DivingPiece piece) {
		Identifier id = Fathoms.id("kelp_" + piece.id());
		Item item = new Item(piece.properties(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
		registry.accept(id, item);
		return item;
	}
}
