package com.scryhat.fathoms.creature;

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

/** A number that can be changed while playing, with /fathoms creature. They are kept in config/scryhatfathoms-creatures.json. */
public final class Setting {
	private static final Logger LOGGER = LoggerFactory.getLogger("Fathoms");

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

	public static final List<Setting> ALL = List.copyOf(EVERY);

	private static Path file;
	private static int version;

	public final String creature;
	public final String name;
	public final double usual;
	public final double lowest;
	public final double highest;
	private volatile double value;

	private Setting(String creature, String name, double usual, double lowest, double highest) {
		this.creature = creature;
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
	double perTick() {
		return value / 20;
	}

	int ticks() {
		return (int) Math.round(value * 20);
	}

	public void set(double value) {
		this.value = Math.clamp(value, lowest, highest);
		version++;
		save();
	}

	/** Another number after each change, for creatures to notice. */
	static int version() {
		return version;
	}

	/** When a world or server starts. */
	public static void load(Path gameFolder) {
		file = gameFolder.resolve("config/scryhatfathoms-creatures.json");
		ALL.forEach(setting -> setting.value = setting.usual);
		version++;
		if (!Files.exists(file)) {
			return;
		}
		try {
			JsonObject all = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			for (Setting setting : ALL) {
				if (all.has(setting.creature) && all.getAsJsonObject(setting.creature).has(setting.name)) {
					setting.value = Math.clamp(all.getAsJsonObject(setting.creature).get(setting.name).getAsDouble(), setting.lowest, setting.highest);
				}
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.error("Can't read {}, so the creatures are as usual", file, e);
		}
	}

	private static void save() {
		if (file == null) {
			return;
		}
		JsonObject all = new JsonObject();
		for (Setting setting : ALL) {
			if (!all.has(setting.creature)) {
				all.add(setting.creature, new JsonObject());
			}
			all.getAsJsonObject(setting.creature).addProperty(setting.name, setting.value);
		}
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(all) + "\n");
		} catch (IOException e) {
			LOGGER.error("Can't save {}", file, e);
		}
	}
}
