package com.scryhat.fathoms;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** The Kelp set. It lets its wearer go deeper, every piece keeps them warmer, and each does one thing of its own. */
public enum DivingPiece {
	MASK(ArmorType.HELMET),
	SUIT(ArmorType.CHESTPLATE),
	LEGGINGS(ArmorType.LEGGINGS),
	FLIPPERS(ArmorType.BOOTS);

	/** Gear only slows the cold. No set may ever stop it. */
	private static final float MOST_WARMTH = 0.8F;
	private static final double WALKING = -0.15;
	private static final ArmorMaterial KELP = new ArmorMaterial(12, Map.of(ArmorType.HELMET, 1, ArmorType.CHESTPLATE, 3,
			ArmorType.LEGGINGS, 2, ArmorType.BOOTS, 1), 12, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0,
			TagKey.create(Registries.ITEM, Fathoms.id("repairs_kelp_gear")), ResourceKey.create(EquipmentAssets.ROOT_ID, Fathoms.id("kelp")));

	private final ArmorType type;

	DivingPiece(ArmorType type) {
		this.type = type;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	private Item item() {
		return switch (this) {
			case MASK -> Content.mask;
			case SUIT -> Content.suit;
			case LEGGINGS -> Content.leggings;
			case FLIPPERS -> Content.flippers;
		};
	}

	public boolean isWornBy(LivingEntity entity) {
		return entity.getItemBySlot(type.getSlot()).is(item());
	}

	/** How much deeper than without gear someone can go. */
	public static int depth(LivingEntity entity) {
		int depth = Integer.MAX_VALUE;
		for (DivingPiece piece : values()) {
			depth = Math.min(depth, piece.isWornBy(entity) ? (int) Setting.KELP_DEPTH.get() - Depths.SHALLOWS : 0);
		}
		return depth;
	}

	/** How many ticks of air someone carries besides the air in their lungs. */
	public static int tank(LivingEntity entity) {
		return SUIT.isWornBy(entity) ? Setting.KELP_TANK.ticks() : DivingSuit.tank(entity);
	}

	private static int worn(LivingEntity entity) {
		int worn = 0;
		for (DivingPiece piece : values()) {
			if (piece.isWornBy(entity)) {
				worn++;
			}
		}
		return worn;
	}

	/** What part of the cold someone's gear keeps out. */
	public static float warmth(LivingEntity entity) {
		return Math.min(worn(entity) * Setting.KELP_WARMTH.part(), MOST_WARMTH);
	}

	Item.Properties properties(Item.Properties properties) {
		ItemAttributeModifiers stats = KELP.createAttributes(type);
		AttributeModifier.Operation times = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
		stats = switch (this) {
			case MASK, SUIT, LEGGINGS -> stats;
			case FLIPPERS -> with(stats, Attributes.MOVEMENT_SPEED, WALKING, times);
		};
		List<Component> lore = new ArrayList<>();
		lore.add(line("depth", usual(Setting.KELP_DEPTH)));
		lore.add(line("weakest"));
		lore.add(line("warmth", usual(Setting.KELP_WARMTH)));
		lore.add(switch (this) {
			case MASK -> line("air", usual(Setting.KELP_AIR));
			case SUIT -> line("tank", usual(Setting.KELP_TANK));
			case LEGGINGS -> line("hunger", usual(Setting.KELP_HUNGER));
			case FLIPPERS -> line("swimming", usual(Setting.KELP_SWIMMING));
		});
		return properties.humanoidArmor(KELP, type).attributes(stats).component(DataComponents.LORE, new ItemLore(lore));
	}

	/** Items are made before any settings are read, so they show what is usual. */
	private static int usual(Setting setting) {
		return (int) setting.usual;
	}

	private ItemAttributeModifiers with(ItemAttributeModifiers stats,
			net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double amount,
			AttributeModifier.Operation operation) {
		return stats.withModifierAdded(attribute, new AttributeModifier(Fathoms.id("kelp_" + id()), amount, operation),
				EquipmentSlotGroup.bySlot(type.getSlot()));
	}

	static Component line(String what, Object... numbers) {
		return Component.translatable("item.scryhatfathoms.gear." + what, numbers)
				.withStyle(style -> style.withItalic(false).withColor(ChatFormatting.BLUE));
	}
}
