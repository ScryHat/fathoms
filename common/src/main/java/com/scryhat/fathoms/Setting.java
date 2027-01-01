package com.scryhat.fathoms;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A number that can be changed while playing, with /fathoms. Each kind has a file of its own, config/scryhatfathoms-(kind).json.
 * They are only changed on the server. In singleplayer the client has the same ones.
 */
public final class Setting {
	private static final Logger LOGGER = LoggerFactory.getLogger("Fathoms");

	/** What the settings are about. The name is for the command, and the other one for the file. */
	public enum Kind {
		CREATURE("creature", "creatures"), DIVING("diving", "diving");

		public final String command;
		private final String file;

		Kind(String command, String file) {
			this.command = command;
			this.file = file;
		}
	}

	/** What every shark has. */
	public record SharkSettings(Setting health, Setting damage, Setting speed, Setting range, Setting circling, Setting spawning) {
	}

	private static final List<Setting> EVERY = new ArrayList<>();

	public static final SharkSettings REEF_SHARK = shark("reef_shark", 10, 3, 7, 16, 1);
	public static final SharkSettings TIGER_SHARK = shark("tiger_shark", 30, 7, 9, 24, 7);
	public static final SharkSettings GREAT_WHITE_SHARK = shark("great_white_shark", 90, 14, 8, 32, 12);
	/** Never bites, so the other settings would do nothing. */
	public static final Setting WHALE_SHARK_HEALTH = new Setting("whale_shark", "health", 120, 1, 1000);
	public static final Setting WHALE_SHARK_SPEED = new Setting("whale_shark", "speed", 4, 1, 30);
	public static final Setting WHALE_SHARK_SPAWNING = new Setting("whale_shark", "spawning", 50, 0, 100);

	/**
	 * The speed is in blocks per second, when it attacks: a player who sprints swims about 5.6. The range is how far away it notices
	 * players, in blocks, and it smells the wounded from twice as far. It circles for this many seconds before it bites. Spawning is
	 * 0 for none and 100 for the most.
	 */
	private static SharkSettings shark(String name, double health, double damage, double speed, double range, double circling) {
		return new SharkSettings(new Setting(name, "health", health, 1, 1000), new Setting(name, "damage", damage, 0, 100),
				new Setting(name, "speed", speed, 1, 30), new Setting(name, "range", range, 0, 64), new Setting(name, "circling", circling, 0, 60),
				new Setting(name, "spawning", 50, 0, 100));
	}

	private static final String SNATCHER = "snatcher";
	public static final Setting SNATCHER_HEALTH = new Setting(SNATCHER, "health", 24, 1, 1000);
	/** With each bite, one per second while it holds on. */
	public static final Setting SNATCHER_DAMAGE = new Setting(SNATCHER, "damage", 3, 0, 100);
	public static final Setting SNATCHER_SPEED = new Setting(SNATCHER, "speed", 10, 1, 30);
	public static final Setting SNATCHER_RANGE = new Setting(SNATCHER, "range", 20, 0, 64);
	/** For how many seconds it holds on, at most. */
	public static final Setting SNATCHER_GRIP = new Setting(SNATCHER, "grip", 6, 0, 60);
	/** How much damage makes it let go. */
	public static final Setting SNATCHER_RELEASE = new Setting(SNATCHER, "release", 8, 0, 1000);
	/** How fast it drags down who it holds, in blocks per second. */
	public static final Setting SNATCHER_DRAG = new Setting(SNATCHER, "drag", 2, 0, 10);
	public static final Setting SNATCHER_SPAWNING = new Setting(SNATCHER, "spawning", 50, 0, 100);

	private static final String GIANT_EEL = "giant_eel";
	public static final Setting GIANT_EEL_HEALTH = new Setting(GIANT_EEL, "health", 50, 1, 1000);
	public static final Setting GIANT_EEL_DAMAGE = new Setting(GIANT_EEL, "damage", 10, 0, 100);
	public static final Setting GIANT_EEL_SPEED = new Setting(GIANT_EEL, "speed", 14, 1, 30);
	/** How far away it notices players, in blocks. */
	public static final Setting GIANT_EEL_RANGE = new Setting(GIANT_EEL, "range", 18, 0, 64);
	/** How far it comes out of its wall, in blocks. */
	public static final Setting GIANT_EEL_REACH = new Setting(GIANT_EEL, "reach", 12, 0, 64);
	public static final Setting GIANT_EEL_SPAWNING = new Setting(GIANT_EEL, "spawning", 50, 0, 100);

	private static final String LEVIATHAN = "leviathan";
	public static final Setting LEVIATHAN_HEALTH = new Setting(LEVIATHAN, "health", 200, 1, 1000);
	public static final Setting LEVIATHAN_DAMAGE = new Setting(LEVIATHAN, "damage", 16, 0, 100);
	/** When it charges. Flippers make players about 6.7 blocks per second fast. */
	public static final Setting LEVIATHAN_SPEED = new Setting(LEVIATHAN, "speed", 18, 1, 30);
	/** How far away it notices players, in blocks, and players who hold a lantern. */
	public static final Setting LEVIATHAN_RANGE = new Setting(LEVIATHAN, "range", 28, 0, 64);
	public static final Setting LEVIATHAN_LANTERN = new Setting(LEVIATHAN, "lantern", 56, 0, 128);
	/** How many seconds its lights take to come on, before it charges. */
	public static final Setting LEVIATHAN_WARNING = new Setting(LEVIATHAN, "warning", 3, 0, 60);
	public static final Setting LEVIATHAN_SPAWNING = new Setting(LEVIATHAN, "spawning", 50, 0, 100);

	/** What every swimming set has. */
	public record SetSettings(Setting depth, Setting tank, Setting air, Setting hunger, Setting swimming, Setting warmth) {
	}

	public static final SetSettings KELP = set("kelp", 300, 75, 25, 10, 20, 5);
	public static final SetSettings SHARKSKIN = set("sharkskin", 500, 140, 35, 20, 30, 13);
	public static final SetSettings DEEPGLOW = set("deepglow", 800, 185, 45, 30, 40, 16);
	public static final SetSettings ABYSSAL = set("abyssal", 1000, 225, 50, 40, 50, 19);

	/**
	 * A full set holds this many blocks down, and its tank has air for this many seconds on top of the 15 that everyone has. The rest is in
	 * percent: what the mask saves of the air and the leggings of the hunger from swimming, how much faster the flippers are, and
	 * how much of the cold each piece keeps out.
	 */
	private static SetSettings set(String name, double depth, double tank, double air, double hunger, double swimming, double warmth) {
		return new SetSettings(new Setting(Kind.DIVING, name, "depth", depth, 140, 1100), new Setting(Kind.DIVING, name, "tank", tank, 0, 1500),
				new Setting(Kind.DIVING, name, "air_saved", air, 0, 100), new Setting(Kind.DIVING, name, "hunger_saved", hunger, 0, 100),
				new Setting(Kind.DIVING, name, "swim_speed", swimming, 0, 300), new Setting(Kind.DIVING, name, "warmth", warmth, 0, 20));
	}

	/** What every metal suit has. */
	public record SuitSettings(Setting lasts, Setting air, Setting bite, Setting coal, Setting sink, Setting rise, Setting land) {
	}

	public static final SuitSettings COPPER_SUIT = suit("copper_suit", 5, 10);
	public static final SuitSettings IRON_SUIT = suit("iron_suit", 10, 12);
	public static final SuitSettings DIAMOND_SUIT = suit("diamond_suit", 20, 15);
	public static final SuitSettings NETHERITE_SUIT = suit("netherite_suit", 40, 20);

	/**
	 * It lasts this many minutes at the bottom without bites, has air for this many, and each heart of damage that it takes costs as much
	 * as this many seconds at the bottom. A piece of coal burns for this many seconds. The speeds are in blocks per second,
	 * and the one on land in percent of the usual.
	 */
	private static SuitSettings suit(String name, double lasts, double air) {
		return new SuitSettings(new Setting(Kind.DIVING, name, "lasts", lasts, 0.1, 1000), new Setting(Kind.DIVING, name, "air", air, 0.25, 100),
				new Setting(Kind.DIVING, name, "bite", 10, 0, 1000), new Setting(Kind.DIVING, name, "coal", 60, 1, 10000),
				new Setting(Kind.DIVING, name, "sink_speed", 5.5, 0.5, 30), new Setting(Kind.DIVING, name, "rise_speed", 5.5, 0.5, 30),
				new Setting(Kind.DIVING, name, "land_speed", 60, 10, 100));
	}

	private static final String WATER = "water";
	/** After how many blocks of swimming in this ocean half a drumstick is gone. In other water it is 400. */
	public static final Setting WATER_HUNGER = new Setting(Kind.DIVING, WATER, "blocks_per_hunger", 50, 1, 10000);
	/** How many seconds it takes to be fully cold without gear, right where the cold starts. */
	public static final Setting WATER_COLD = new Setting(Kind.DIVING, WATER, "cold_after", 120, 1, 10000);
	/** How fast bubble columns carry players in this ocean, in blocks per second. */
	public static final Setting WATER_CURRENT = new Setting(Kind.DIVING, WATER, "current_speed", 20, 1, 60);

	private static final String ANGLERFISH = "anglerfish";
	public static final Setting ANGLERFISH_HEALTH = new Setting(ANGLERFISH, "health", 16, 1, 1000);
	/** About 7 hearts through full Kelp gear: one snap leaves a healthy player alive, and a second one does not. */
	public static final Setting ANGLERFISH_DAMAGE = new Setting(ANGLERFISH, "damage", 15, 0, 100);
	public static final Setting ANGLERFISH_SPEED = new Setting(ANGLERFISH, "speed", 12, 1, 30);
	/** How far away it turns to players, in blocks. */
	public static final Setting ANGLERFISH_RANGE = new Setting(ANGLERFISH, "range", 16, 0, 64);
	/** How close they have to come before it snaps, in blocks. */
	public static final Setting ANGLERFISH_SNAP = new Setting(ANGLERFISH, "snap", 5, 0, 32);
	public static final Setting ANGLERFISH_SPAWNING = new Setting(ANGLERFISH, "spawning", 50, 0, 100);

	public static final List<Setting> ALL = List.copyOf(EVERY);

	private static Path folder;
	private static int version;

	public final Kind kind;
	/** The creature or the gear. */
	public final String owner;
	public final String name;
	public final double usual;
	public final double lowest;
	public final double highest;
	private volatile double value;

	private Setting(String creature, String name, double usual, double lowest, double highest) {
		this(Kind.CREATURE, creature, name, usual, lowest, highest);
	}

	private Setting(Kind kind, String owner, String name, double usual, double lowest, double highest) {
		this.kind = kind;
		this.owner = owner;
		this.name = name;
		this.usual = usual;
		this.lowest = lowest;
		this.highest = highest;
		value = usual;
		EVERY.add(this);
	}

	public double get() {
		return value;
	}

	/** In blocks per tick, for a speed per second. */
	public double perTick() {
		return value / 20;
	}

	/** For a number of seconds. */
	public int ticks() {
		return (int) Math.round(value * 20);
	}

	public void set(double value) {
		this.value = Math.clamp(value, lowest, highest);
		version++;
		save(kind);
	}

	/** For a percentage, from 0 to 1. */
	public float part() {
		return (float) (value / 100);
	}

	/** Another number after each change, for creatures to notice. */
	public static int version() {
		return version;
	}

	/** When a world or server starts. */
	public static void load(Path gameFolder) {
		folder = gameFolder.resolve("config");
		ALL.forEach(setting -> setting.value = setting.usual);
		version++;
		for (Kind kind : Kind.values()) {
			if (Files.exists(file(kind))) {
				load(kind);
			}
		}
	}

	private static void load(Kind kind) {
		try {
			JsonObject all = JsonParser.parseString(Files.readString(file(kind))).getAsJsonObject();
			for (Setting setting : of(kind)) {
				if (all.has(setting.owner) && all.getAsJsonObject(setting.owner).has(setting.name)) {
					setting.value = Math.clamp(all.getAsJsonObject(setting.owner).get(setting.name).getAsDouble(), setting.lowest, setting.highest);
				}
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.error("Can't read {}, so everything in it is as usual", file(kind), e);
		}
	}

	private static void save(Kind kind) {
		if (folder == null) {
			return;
		}
		JsonObject all = new JsonObject();
		for (Setting setting : of(kind)) {
			if (setting.value == setting.usual) {
				// Left out, so that it follows when a new version changes what is usual.
				continue;
			}
			if (!all.has(setting.owner)) {
				all.add(setting.owner, new JsonObject());
			}
			all.getAsJsonObject(setting.owner).addProperty(setting.name, setting.value);
		}
		try {
			Files.createDirectories(folder);
			Files.writeString(file(kind), new GsonBuilder().setPrettyPrinting().create().toJson(all) + "\n");
		} catch (IOException e) {
			LOGGER.error("Can't save {}", file(kind), e);
		}
	}

	private static Path file(Kind kind) {
		return folder.resolve("scryhatfathoms-" + kind.file + ".json");
	}

	public static List<Setting> of(Kind kind) {
		return ALL.stream().filter(setting -> setting.kind == kind).toList();
	}
}
