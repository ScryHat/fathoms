package com.scryhat.fathoms;

import com.scryhat.fathoms.Setting.SetSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.ArmorType;
import org.jspecify.annotations.Nullable;

/** The pieces of each swimming set. A set lets its wearer go deeper, every piece keeps them warmer, and each does one thing of its own. */
public enum DivingPiece {
	MASK(ArmorType.HELMET),
	SUIT(ArmorType.CHESTPLATE),
	LEGGINGS(ArmorType.LEGGINGS),
	FLIPPERS(ArmorType.BOOTS);

	/** Gear only slows the cold. No set may ever stop it. */
	private static final float MOST_WARMTH = 0.8F;
	private static final double WALKING = -0.15;

	private final ArmorType type;

	DivingPiece(ArmorType type) {
		this.type = type;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** From which set someone wears this piece, if any. */
	public @Nullable DivingSet wornBy(LivingEntity entity) {
		ItemStack worn = entity.getItemBySlot(type.getSlot());
		if (!worn.isEmpty()) {
			for (DivingSet set : DivingSet.values()) {
				if (worn.is(set.item(this))) {
					return set;
				}
			}
		}
		return null;
	}

	/** What the piece that someone wears does, from 0 to 1, or 0 without one. */
	public float bonus(LivingEntity entity, Function<SetSettings, Setting> what) {
		DivingSet set = wornBy(entity);
		return set == null ? 0 : what.apply(set.settings).part();
	}

	/** How much deeper than without gear someone can go. Their weakest piece decides. */
	public static int depth(LivingEntity entity) {
		int depth = Integer.MAX_VALUE;
		for (DivingPiece piece : values()) {
			DivingSet set = piece.wornBy(entity);
			depth = Math.min(depth, set == null ? 0 : (int) set.settings.depth().get() - Depths.SHALLOWS);
		}
		return depth;
	}

	/** How many ticks of air someone carries besides the air in their lungs. */
	public static int tank(LivingEntity entity) {
		DivingSet set = SUIT.wornBy(entity);
		return set != null ? set.settings.tank().ticks() : DivingSuit.tank(entity);
	}

	/** What part of the cold someone's gear keeps out. */
	public static float warmth(LivingEntity entity) {
		float warmth = 0;
		for (DivingPiece piece : values()) {
			warmth += piece.bonus(entity, SetSettings::warmth);
		}
		return Math.min(warmth, MOST_WARMTH);
	}

	Item.Properties properties(DivingSet set, Item.Properties properties) {
		ItemAttributeModifiers stats = set.material.createAttributes(type);
		if (this == FLIPPERS) {
			stats = stats.withModifierAdded(Attributes.MOVEMENT_SPEED, new AttributeModifier(Fathoms.id(set.id() + "_" + id()), WALKING,
					AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.bySlot(type.getSlot()));
		}
		SetSettings settings = set.settings;
		List<Component> lore = new ArrayList<>();
		lore.add(line("depth", usual(settings.depth())));
		lore.add(line("weakest"));
		lore.add(line("warmth", usual(settings.warmth())));
		lore.add(switch (this) {
			case MASK -> line("air", usual(settings.air()));
			case SUIT -> line("tank", usual(settings.tank()));
			case LEGGINGS -> line("hunger", usual(settings.hunger()));
			case FLIPPERS -> line("swimming", usual(settings.swimming()));
		});
		return properties.humanoidArmor(set.material, type).attributes(stats).component(DataComponents.LORE, new ItemLore(lore));
	}

	/** Items are made before any settings are read, so they show what is usual. */
	private static int usual(Setting setting) {
		return (int) setting.usual;
	}

	static Component line(String what, Object... numbers) {
		return Component.translatable("item.scryhatfathoms.gear." + what, numbers)
				.withStyle(style -> style.withItalic(false).withColor(ChatFormatting.BLUE));
	}
}
