package com.scryhat.fathoms;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Heavy suits of metal. They hold at any depth, until pressure and bites have worn them down. All four pieces wear down together, and
 * only a full set does anything. {@link SuitWear} has what happens to a suit during a dive.
 */
public enum DivingSuit {
	COPPER(ArmorMaterials.COPPER, Setting.COPPER_SUIT, 16),
	IRON(ArmorMaterials.IRON, Setting.IRON_SUIT, 16),
	/** An iron suit with plates of diamond. */
	DIAMOND(ArmorMaterials.DIAMOND, Setting.DIAMOND_SUIT, 6),
	NETHERITE(ArmorMaterials.NETHERITE, Setting.NETHERITE_SUIT, 3);

	/** The same for every piece and every metal, so that their bars agree. How long that lasts is a setting. */
	static final int DURABILITY = 1001;
	/** A suit never breaks for good. This is how much damage a flooded one has. */
	static final int WORN_OUT = DURABILITY - 1;
	private static final Map<ArmorType, String> PIECES = new EnumMap<>(Map.of(ArmorType.HELMET, "helmet", ArmorType.CHESTPLATE, "suit",
			ArmorType.LEGGINGS, "leggings", ArmorType.BOOTS, "boots"));
	/** What part of the cold a suit keeps out by itself. */
	static final float WARMTH = 0.5F;
	/** How much control there is off the ground. On it, a suit walks like on land. */
	private static final float DRIFTING = 0.01F;
	private static final float LAND_DRAG = 0.546F;
	private static final float WATER_DRAG = 0.8F;
	/** An empty tank fills up in this many ticks. */
	private static final int REFILLS_IN = 300;

	final Setting.SuitSettings settings;
	private final ArmorMaterial material;
	/** How many pieces of its metal a worn out suit needs. */
	private final int repairs;
	private final Map<ArmorType, Item> items = new EnumMap<>(ArmorType.class);

	DivingSuit(ArmorMaterial metal, Setting.SuitSettings settings, int repairs) {
		this.repairs = repairs;
		this.settings = settings;
		String id = id();
		material = new ArmorMaterial(metal.durability(), metal.defense(), metal.enchantmentValue(), metal.equipSound(), metal.toughness(),
				metal.knockbackResistance(), TagKey.create(Registries.ITEM, Fathoms.id("repairs_" + id)),
				ResourceKey.create(EquipmentAssets.ROOT_ID, Fathoms.id(id)));
	}

	private String id() {
		return name().toLowerCase(Locale.ROOT) + "_diving_suit";
	}

	/** What the suit is called that this is a piece of. Null for anything else. */
	public static @Nullable String nameOf(ItemStack stack) {
		for (DivingSuit suit : values()) {
			if (suit.items.containsValue(stack.getItem())) {
				return suit.id();
			}
		}
		return null;
	}

	static void registerItems(BiConsumer<Identifier, Item> registry) {
		for (DivingSuit suit : values()) {
			for (ArmorType type : PIECES.keySet()) {
				Identifier id = Fathoms.id(suit.name().toLowerCase(Locale.ROOT) + "_diving_" + PIECES.get(type));
				Item item = new Item(suit.properties(type, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
				registry.accept(id, item);
				suit.items.put(type, item);
			}
		}
	}

	private Item.Properties properties(ArmorType type, Item.Properties properties) {
		List<Component> lore = new ArrayList<>();
		lore.add(DivingPiece.line("suit.depth"));
		lore.add(DivingPiece.line("suit.set"));
		switch (type) {
			case CHESTPLATE -> lore.add(DivingPiece.line("suit.tank", (int) settings.air().usual));
			case LEGGINGS -> lore.add(DivingPiece.line("suit.coal"));
			case BOOTS -> lore.add(DivingPiece.line("suit.heavy"));
			default -> {
			}
		}
		properties.humanoidArmor(material, type).durability(DURABILITY).component(DataComponents.LORE, new ItemLore(lore));
		return properties;
	}

	/** In the order to show them in. */
	static List<Item> gear() {
		List<Item> gear = new ArrayList<>();
		for (DivingSuit suit : values()) {
			gear.addAll(suit.items.values());
		}
		return gear;
	}

	/** The suit that someone has all of on, also when it is flooded. */
	public static @Nullable DivingSuit wornBy(LivingEntity entity) {
		for (DivingSuit suit : values()) {
			if (suit.items.entrySet().stream().allMatch(piece -> entity.getItemBySlot(piece.getKey().getSlot()).is(piece.getValue()))) {
				return suit;
			}
		}
		return null;
	}

	/** The suit that still keeps the water out. */
	public static @Nullable DivingSuit holding(LivingEntity entity) {
		DivingSuit suit = wornBy(entity);
		return suit != null && suit.damage(entity) < WORN_OUT ? suit : null;
	}

	/** Whether a suit pulls someone down. A flooded one still does. */
	public static boolean isHeavy(LivingEntity entity) {
		return entity instanceof Player && wornBy(entity) != null;
	}

	/** How much of a suit is left, from 1 to 0. Without a suit it is 1. */
	public static float left(LivingEntity entity) {
		DivingSuit suit = wornBy(entity);
		return suit == null ? 1 : 1 - (float) suit.damage(entity) / WORN_OUT;
	}

	List<ItemStack> pieces(LivingEntity entity) {
		return items.keySet().stream().map(type -> entity.getItemBySlot(type.getSlot())).toList();
	}

	/** They all have the same, apart from the tick after something happened to one of them. */
	int damage(LivingEntity entity) {
		return Math.round((float) pieces(entity).stream().mapToInt(ItemStack::getDamageValue).sum() / items.size());
	}

	void setDamage(LivingEntity entity, int damage) {
		for (ItemStack piece : pieces(entity)) {
			if (piece.getDamageValue() != damage) {
				piece.setDamageValue(damage);
			}
		}
	}

	/** Whether this is a piece of a suit that would be gone after this much more damage. */
	public static boolean wouldBreak(ItemStack stack, int damage) {
		return nameOf(stack) != null && stack.getDamageValue() + damage >= DURABILITY;
	}

	/** How many ticks of air someone's suit has besides the air in their lungs. */
	static int tank(LivingEntity entity) {
		DivingSuit suit = holding(entity);
		return suit == null ? 0 : Math.max((int) (suit.settings.air().get() * 1200) - 300, 0);
	}

	/** For the mixin: how much more air someone gets each tick while they can breathe. */
	public static int refill(LivingEntity entity) {
		return tank(entity) / REFILLS_IN;
	}

	/** For the mixin: moves someone in a suit through water, in place of swimming. */
	public void walk(LivingEntity entity, Vec3 input) {
		boolean walking = entity.onGround();
		float cold = Swimming.cold(entity);
		entity.moveRelative((walking ? entity.getSpeed() : DRIFTING) * cold, input);
		entity.move(MoverType.SELF, entity.getDeltaMovement());
		Vec3 movement = entity.getDeltaMovement();
		double drag = walking ? LAND_DRAG : WATER_DRAG;
		double upward = entity.isJumping() ? settings.rise().perTick() : -settings.sink().perTick();
		entity.setDeltaMovement(movement.x * drag, movement.y + (upward - movement.y) * 0.15, movement.z * drag);
	}

	/** With its own metal in hand, in air. Null when that isn't what someone is doing. */
	public static @Nullable InteractionResult repair(Player player, ItemStack metal) {
		DivingSuit suit = wornBy(player);
		if (suit == null || !metal.is(suit.material.repairIngredient()) || suit.damage(player) == 0) {
			return null;
		}
		if (player.isEyeInFluid(FluidTags.WATER)) {
			if (!player.level().isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.scryhatfathoms.suit.repair"));
			}
			return InteractionResult.FAIL;
		}
		if (!player.level().isClientSide()) {
			suit.setDamage(player, Math.max(suit.damage(player) - (WORN_OUT + suit.repairs - 1) / suit.repairs, 0));
			metal.consume(1, player);
			player.level().playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.8F, 1);
		}
		return InteractionResult.SUCCESS;
	}
}
