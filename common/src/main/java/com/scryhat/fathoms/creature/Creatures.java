package com.scryhat.fathoms.creature;

import com.scryhat.fathoms.Fathoms;
import com.scryhat.fathoms.Setting;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** The creatures and their spawn eggs. Each loader calls the register methods at its own time, and then goes through ALL. */
public final class Creatures {
	/** It spawns where fewer than group of its kind are within this many blocks around. */
	public record Creature<T extends SeaHunter>(String name, EntityType<T> type, Setting spawning, int group, double around) {
		public SpawnPlacements.SpawnPredicate<T> spawnRule() {
			return (type, level, reason, pos, random) -> SeaHunter.canSpawn(type, level, pos, group, around, spawning.get(), random.nextDouble())
					&& (type != giantEel || GiantEel.canLive(level, pos)) && (type != leviathan || Leviathan.canCome(level, pos));
		}
	}

	public static final List<Creature<?>> ALL = new ArrayList<>();
	public static EntityType<Shark> reefShark;
	public static EntityType<Shark> tigerShark;
	public static EntityType<Shark> greatWhiteShark;
	public static EntityType<WhaleShark> whaleShark;
	public static EntityType<Snatcher> snatcher;
	public static EntityType<Anglerfish> anglerfish;
	public static EntityType<GiantEel> giantEel;
	public static EntityType<Leviathan> leviathan;
	private static final List<Item> EGGS = new ArrayList<>();

	private Creatures() {
	}

	public static void registerTypes(BiConsumer<Identifier, EntityType<?>> registry) {
		reefShark = register(registry, "reef_shark", Setting.REEF_SHARK.spawning(), 4, 40,
				EntityType.Builder.of(Shark::reef, MobCategory.WATER_CREATURE).sized(0.9F, 0.6F).eyeHeight(0.35F));
		tigerShark = register(registry, "tiger_shark", Setting.TIGER_SHARK.spawning(), 1, 80,
				EntityType.Builder.of(Shark::tiger, MobCategory.MONSTER).sized(1.5F, 1.1F).eyeHeight(0.7F).notInPeaceful());
		greatWhiteShark = register(registry, "great_white_shark", Setting.GREAT_WHITE_SHARK.spawning(), 1, 128,
				EntityType.Builder.of(Shark::greatWhite, MobCategory.MONSTER).sized(2.8F, 2).eyeHeight(1.3F).notInPeaceful());
		whaleShark = register(registry, "whale_shark", Setting.WHALE_SHARK_SPAWNING, 1, 128,
				EntityType.Builder.of(WhaleShark::new, MobCategory.WATER_CREATURE).sized(3.6F, 2.4F).eyeHeight(1.2F));
		snatcher = register(registry, "snatcher", Setting.SNATCHER_SPAWNING, 1, 80,
				EntityType.Builder.of(Snatcher::new, MobCategory.MONSTER).sized(1.3F, 1.1F).eyeHeight(0.6F).notInPeaceful());
		anglerfish = register(registry, "anglerfish", Setting.ANGLERFISH_SPAWNING, 2, 48,
				EntityType.Builder.of(Anglerfish::new, MobCategory.MONSTER).sized(0.9F, 0.9F).eyeHeight(0.55F).notInPeaceful());
		giantEel = register(registry, "giant_eel", Setting.GIANT_EEL_SPAWNING, 1, 48,
				EntityType.Builder.of(GiantEel::new, MobCategory.MONSTER).sized(1.1F, 1.1F).eyeHeight(0.7F).notInPeaceful());
		leviathan = register(registry, "leviathan", Setting.LEVIATHAN_SPAWNING, 1, 256,
				EntityType.Builder.of(Leviathan::new, MobCategory.MONSTER).sized(2.6F, 2.6F).eyeHeight(1.6F).notInPeaceful());
	}

	private static <T extends SeaHunter> EntityType<T> register(BiConsumer<Identifier, EntityType<?>> registry, String name, Setting spawning,
			int group, double around, EntityType.Builder<T> builder) {
		Identifier id = Fathoms.id(name);
		EntityType<T> type = builder.clientTrackingRange(8).updateInterval(1).build(ResourceKey.create(Registries.ENTITY_TYPE, id));
		registry.accept(id, type);
		ALL.add(new Creature<>(name, type, spawning, group, around));
		return type;
	}

	/** After the creatures themselves. */
	public static void registerItems(BiConsumer<Identifier, Item> registry) {
		for (Creature<?> creature : ALL) {
			Identifier id = Fathoms.id(creature.name + "_spawn_egg");
			Item egg = new SpawnEggItem(CreatureVersioned.egg(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), creature.type));
			registry.accept(id, egg);
			EGGS.add(egg);
		}
	}

	public static List<Item> eggs() {
		return EGGS;
	}
}
