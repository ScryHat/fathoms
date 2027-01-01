package com.scryhat.fathoms;

import com.scryhat.fathoms.Setting.SetSettings;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** The swimming gear. Each set is made from the one before it, and protects a step less than the armor that it stands next to. */
public enum DivingSet {
	KELP(Setting.KELP, 12, 1, 3, 2, 1, 0),
	SHARKSKIN(Setting.SHARKSKIN, 15, 2, 5, 4, 1, 0),
	DEEPGLOW(Setting.DEEPGLOW, 30, 3, 6, 5, 2, 0),
	ABYSSAL(Setting.ABYSSAL, 35, 3, 7, 6, 3, 2);

	public final SetSettings settings;
	final ArmorMaterial material;
	private final Map<DivingPiece, Item> items = new EnumMap<>(DivingPiece.class);

	DivingSet(SetSettings settings, int durability, int mask, int suit, int leggings, int flippers, float toughness) {
		this.settings = settings;
		material = new ArmorMaterial(durability, Map.of(ArmorType.HELMET, mask, ArmorType.CHESTPLATE, suit, ArmorType.LEGGINGS, leggings,
				ArmorType.BOOTS, flippers), 12, SoundEvents.ARMOR_EQUIP_LEATHER, toughness, 0,
				TagKey.create(Registries.ITEM, Fathoms.id("repairs_" + id() + "_gear")),
				ResourceKey.create(EquipmentAssets.ROOT_ID, Fathoms.id(id())));
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	public Item item(DivingPiece piece) {
		return items.get(piece);
	}

	static void registerItems(BiConsumer<Identifier, Item> registry) {
		for (DivingSet set : values()) {
			for (DivingPiece piece : DivingPiece.values()) {
				Identifier id = Fathoms.id(set.id() + "_" + piece.id());
				Item item = new Item(piece.properties(set, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
				registry.accept(id, item);
				set.items.put(piece, item);
			}
		}
	}

	/** In the order to show them in. */
	static List<Item> gear() {
		List<Item> gear = new ArrayList<>();
		for (DivingSet set : values()) {
			gear.addAll(set.items.values());
		}
		return gear;
	}
}
