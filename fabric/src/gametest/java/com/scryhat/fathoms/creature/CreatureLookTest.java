package com.scryhat.fathoms.creature;

import com.mojang.blaze3d.platform.InputConstants;
import com.scryhat.fathoms.Fathoms;
import com.scryhat.fathoms.Setting;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Pictures of the creatures. Runs alone with FATHOMS_LOOK=creatures, or creature-spawns to count how many spawn. */
public class CreatureLookTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		boolean spawns = "creature-spawns".equals(System.getenv("FATHOMS_LOOK"));
		if (!spawns && !"creatures".equals(System.getenv("FATHOMS_LOOK"))) {
			return;
		}
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(settings -> settings.setSeed("5")).create()) {
			TestServerContext server = world.getServer();
			server.runCommand("gamemode spectator @a");
			context.runOnClient(client -> client.options.gamma().set(1.0));
			server.runOnServer(s -> Setting.ALL.forEach(setting -> setting.set(setting.name.equals("spawning") ? 0 : setting.usual)));
			if (spawns) {
				for (int depth : new int[] {190, 330, 700}) {
					spawning(context, server, depth);
				}
				return;
			}
			if ("leviathan".equals(System.getenv("FATHOMS_CREATURE"))) {
				leviathan(context, server);
				return;
			}
			if ("giant_eel".equals(System.getenv("FATHOMS_CREATURE"))) {
				eel(context, server);
				return;
			}
			if ("anglerfish".equals(System.getenv("FATHOMS_CREATURE"))) {
				pictures(context, server, Creatures.anglerfish, "anglerfish", 330, 0.5);
				Vec3 at = openWater(server, 330);
				context.runOnClient(client -> client.options.gamma().set(0.0));
				server.runCommand("effect clear @a");
				pose(server, Creatures.anglerfish, at, -45, SeaHunter.CALM);
				picture(context, server, "anglerfish-10-blocks-away-in-the-dark", at.add(7, 0.5, 7), at);
				return;
			}
			together(context, server);
			pictures(context, server, Creatures.reefShark, "reef-shark", 60, 0.5);
			pictures(context, server, Creatures.tigerShark, "tiger-shark", 190, 1);
			pictures(context, server, Creatures.greatWhiteShark, "great-white-shark", 330, 1.8);
			pictures(context, server, Creatures.whaleShark, "whale-shark", 190, 2.3);
			pictures(context, server, Creatures.snatcher, "snatcher", 330, 1);
		}
	}

	/** Bright first, to see every detail, and then its lights in the dark. */
	private static void leviathan(ClientGameTestContext context, TestServerContext server) {
		Vec3 head = bend(context, server, 215);
		server.runCommand("effect give @a minecraft:night_vision infinite 0 true");
		picture(context, server, "leviathan-dark", head.add(-2, 4, -20), head.add(9, 1.5, 0));
		leviathan(server, head, 90, SeaHunter.NOTICING, 1);
		context.waitTicks(40);
		picture(context, server, "leviathan-lit", head.add(4, 4, -20), head.add(11, 1.5, 0));
		leviathan(server, head, 90, SeaHunter.STRIKING, 1);
		context.waitTicks(10);
		picture(context, server, "leviathan-fins", head.add(-6, 7.5, -10), head.add(6, 1, 0));
		picture(context, server, "leviathan-mouth", head.add(-9.5, 1, -2.5), head.add(0, 1.6, 0));
		server.runCommand("effect clear @a");
		context.runOnClient(client -> client.options.gamma().set(0.5));
		head = bend(context, server, 650);
		for (int i = 0; i <= 3; i++) {
			leviathan(server, head, 90, i == 0 ? SeaHunter.CALM : SeaHunter.NOTICING, i / 3F);
			context.waitTicks(20);
			picture(context, server, "leviathan-night-" + i, head.add(2, 2, -17), head.add(11, 0, 0));
		}
		picture(context, server, "leviathan-night-far", head.add(-10, 2, -26), head.add(5, 0, 0));
		picture(context, server, "leviathan-night-above", head.add(-7, 10, -9), head.add(6, 0, 0));
		leviathan(server, head, 90, SeaHunter.STRIKING, 1);
		context.waitTicks(10);
		picture(context, server, "leviathan-night-mouth", head.add(-10, -1, -3), head.add(0, 1, 0));
	}

	/** It swims a quarter of a circle and then straight on. Says where its head is. */
	private static Vec3 bend(ClientGameTestContext context, TestServerContext server, int depth) {
		Vec3 at = server.computeOnServer(s -> {
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			for (int i = 0; i < 6000; i++) {
				BlockPos pos = new BlockPos(i % 80 * 16 - 640, level.getSeaLevel() - depth, i / 80 * 16 - 640);
				boolean free = true;
				for (int k = 0; k < 45 && free; k++) {
					BlockPos part = pos.offset((k % 3 - 1) * 20, (k / 9 - 2) * 6, (k / 3 % 3 - 1) * 20);
					free = level.getBlockState(part).is(Blocks.WATER);
				}
				if (free) {
					return Vec3.atCenterOf(pos);
				}
			}
			throw new AssertionError("No room " + depth + " deep");
		});
		move(context, server, at.add(0, 3, -10));
		pose(server, Creatures.leviathan, at.add(18, 0, -18), 0, SeaHunter.CALM);
		context.waitTicks(5);
		Vec3 to = at;
		for (int i = 0; i < 70; i++) {
			double angle = Math.min(i, 30) * Math.PI / 60;
			double on = Math.max(0, i - 30) * 0.6;
			to = at.add(6 + 12 * Math.cos(angle) - on, 0, -12 + 12 * Math.sin(angle));
			leviathan(server, to, (float) Math.toDegrees(angle), SeaHunter.CALM, 0);
			context.waitTick();
		}
		context.waitTicks(5);
		return to;
	}

	private static void leviathan(TestServerContext server, Vec3 at, float yaw, int mood, float lit) {
		server.runOnServer(s -> {
			Leviathan leviathan = s.getLevel(Fathoms.OCEAN).getEntities(Creatures.leviathan, hunter -> true).getFirst();
			leviathan.setPos(at);
			leviathan.face(yaw, 0);
			leviathan.setMood(mood);
			leviathan.setLit(lit);
		});
	}

	/** It swims around a bend, to see its whole body. */
	private static void eel(ClientGameTestContext context, TestServerContext server) {
		Vec3 at = openWater(server, 190);
		move(context, server, at.add(5, 3, 5));
		server.runCommand("effect give @a minecraft:night_vision infinite 0 true");
		pose(server, Creatures.giantEel, at.add(5, 0, 0), 0, SeaHunter.CALM);
		for (int i = 0; i < 70; i++) {
			// Three quarters of a circle, and then straight on.
			double angle = Math.min(i, 40) * 0.07;
			double on = Math.max(0, i - 40) * 0.2;
			float yaw = (float) Math.toDegrees(angle);
			Vec3 to = at.add(3 * Math.cos(angle) - on * Math.sin(angle), i * 0.02, 3 * Math.sin(angle) + on * Math.cos(angle));
			int mood = i < 60 ? SeaHunter.CALM : SeaHunter.STRIKING;
			server.runOnServer(s -> {
				SeaHunter eel = s.getLevel(Fathoms.OCEAN).getEntities(Creatures.giantEel, hunter -> true).getFirst();
				eel.setPos(to);
				eel.face(yaw, 0);
				eel.setMood(mood);
			});
			context.waitTick();
		}
		picture(context, server, "giant-eel-whole", at.add(-4, 6, 6), at.add(-1.5, 0.8, 0.5));
		picture(context, server, "giant-eel-whole-2", at.add(-9, 3, -4), at.add(-2, 0.8, 0.5));
	}

	/** How many come by themselves in a minute. */
	private static void spawning(ClientGameTestContext context, TestServerContext server, int depth) {
		server.runOnServer(s -> Setting.ALL.stream().filter(setting -> setting.name.equals("spawning")).forEach(setting -> setting.set(setting.usual)));
		server.runCommand("gamemode creative @a");
		move(context, server, openWater(server, depth));
		context.waitTicks(1200);
		System.out.println("Spawned around " + depth + " deep: " + server.computeOnServer(s -> {
			StringBuilder counts = new StringBuilder();
			Creatures.ALL.forEach(creature -> counts.append(creature.name()).append(' ')
					.append(s.getLevel(Fathoms.OCEAN).getEntities(creature.type(), hunter -> true).size()).append("  "));
			return counts.toString();
		}));
		server.runOnServer(s -> s.getLevel(Fathoms.OCEAN).getEntities(EntityTypeTest.forClass(SeaHunter.class), hunter -> true).forEach(Entity::discard));
	}

	/** All side by side, with somebody of a player's size. */
	private static void together(ClientGameTestContext context, TestServerContext server) {
		Vec3 at = openWater(server, 190);
		move(context, server, at.add(5, 0, 5));
		server.runCommand("effect give @a minecraft:night_vision infinite 0 true");
		server.runOnServer(s -> {
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			add(level, Creatures.whaleShark, at.add(0, 2.6, 0), 90, SeaHunter.CALM);
			add(level, Creatures.greatWhiteShark, at.add(-1, -1.2, 0), 90, SeaHunter.CALM);
			add(level, Creatures.tigerShark, at.add(-2.5, -4, 0), 90, SeaHunter.CALM);
			add(level, Creatures.snatcher, at.add(4, -4, 0), 90, SeaHunter.CALM);
			add(level, Creatures.reefShark, at.add(-2, -5.7, 0), 90, SeaHunter.CALM);
		});
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run summon minecraft:armor_stand " + (at.x - 7.5) + " " + (at.y - 4.4) + " "
				+ at.z + " {NoGravity:1b,ShowArms:1b,equipment:{head:{id:\"scryhatfathoms:kelp_mask\"},chest:{id:\"scryhatfathoms:kelp_suit\"},"
				+ "legs:{id:\"scryhatfathoms:kelp_leggings\"},feet:{id:\"scryhatfathoms:kelp_flippers\"}}}");
		picture(context, server, "all-together", at.add(-0.5, -0.2, 13), at.add(-0.5, -0.4, 0));
		server.runOnServer(s -> s.getLevel(Fathoms.OCEAN).getEntities(EntityTypeTest.forClass(LivingEntity.class), entity -> !(entity instanceof Player))
				.forEach(Entity::discard));
	}

	private static void pictures(ClientGameTestContext context, TestServerContext server, EntityType<? extends SeaHunter> type, String name, int depth,
			double size) {
		Vec3 at = openWater(server, depth);
		move(context, server, at.add(5, 0, 5));
		// Bright first, to see every detail, and then as players meet them.
		server.runCommand("effect give @a minecraft:night_vision infinite 0 true");
		pose(server, type, at, 90, SeaHunter.CALM);
		picture(context, server, name + "-side", at.add(0.5 * size, 0.3, 4.6 * size), at.add(0, 0.5 * size, 0));
		pose(server, type, at, -35, SeaHunter.STRIKING);
		picture(context, server, name + "-attacking", at.add(3.4 * size, 0.9 * size, 2.4 * size), at.add(0.4 * size, 0.4 * size, 0.4 * size));
		pose(server, type, at, -60, SeaHunter.CALM);
		picture(context, server, name + "-from-above", at.add(2.4 * size, 3.2 * size, 2.8 * size), at);
		if (type == Creatures.snatcher) {
			pose(server, type, at, -35, SeaHunter.HOLDING);
			picture(context, server, name + "-holding", at.add(3.4, 0.9, 2.4), at.add(0.4, 0, 0.4));
		}
		server.runCommand("effect clear @a");
		server.runCommand("gamemode creative @a");
		context.runOnClient(client -> client.player.getAbilities().flying = true);
		server.runCommand("item replace entity @a weapon.offhand with scryhatfathoms:diving_lantern");
		pose(server, type, at, -40, SeaHunter.STRIKING);
		picture(context, server, name + "-with-lantern", at.add(4.2 * size, -size, 4.6 * size), at);
		server.runCommand("item replace entity @a weapon.offhand with minecraft:air");
		server.runCommand("gamemode spectator @a");
	}

	private static void pose(TestServerContext server, EntityType<? extends SeaHunter> type, Vec3 at, float yaw, int mood) {
		server.runOnServer(s -> {
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			level.getEntities(EntityTypeTest.forClass(SeaHunter.class), hunter -> true).forEach(Entity::discard);
			add(level, type, at, yaw, mood);
		});
	}

	private static void add(ServerLevel level, EntityType<? extends SeaHunter> type, Vec3 at, float yaw, int mood) {
		SeaHunter hunter = type.create(level, EntitySpawnReason.COMMAND);
		hunter.setNoAi(true);
		hunter.setPersistenceRequired();
		hunter.setNoGravity(true);
		hunter.setPos(at.x, at.y, at.z);
		hunter.face(yaw, 0);
		hunter.setMood(mood);
		level.addFreshEntity(hunter);
	}

	/** Water right beside a steep wall. */
	static Vec3 besideWall(TestServerContext server, int depth) {
		return server.computeOnServer(s -> {
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			int y = level.getSeaLevel() - depth;
			for (int i = 0; i < 40000; i++) {
				int x = i % 200 * 12 - 1200;
				int z = i / 200 * 12 - 1200;
				if (floor(level, x, z) < y - 8 && floor(level, x + 9, z) > y + 6 && floor(level, x + 16, z) > y + 8 && floor(level, x + 24, z) > y + 8
						&& floor(level, x - 10, z) < y - 8) {
					return Vec3.atCenterOf(new BlockPos(x, y, z));
				}
			}
			throw new AssertionError("No wall " + depth + " deep");
		});
	}

	private static int floor(ServerLevel level, int x, int z) {
		return level.getChunkSource().getGenerator().getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level, level.getChunkSource().randomState());
	}

	/** With nothing around. */
	static Vec3 openWater(TestServerContext server, int depth) {
		return server.computeOnServer(s -> {
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			for (int i = 0; i < 6000; i++) {
				int x = i % 80 * 16 - 640;
				int z = i / 80 * 16 - 640;
				int highest = level.getMinY();
				for (int dx = -14; dx <= 14; dx += 14) {
					for (int dz = -14; dz <= 14; dz += 14) {
						highest = Math.max(highest, level.getChunkSource().getGenerator().getFirstFreeHeight(x + dx, z + dz,
								Heightmap.Types.OCEAN_FLOOR_WG, level, level.getChunkSource().randomState()));
					}
				}
				int over = level.getSeaLevel() - depth - highest;
				if (over > 22 && over < (depth < 140 ? 400 : 60) && !hasCurrent(level, new BlockPos(x, level.getSeaLevel() - depth, z))) {
					return Vec3.atCenterOf(new BlockPos(x, level.getSeaLevel() - depth, z));
				}
			}
			throw new AssertionError("No open water " + depth + " deep");
		});
	}

	/** A current would carry the player away. */
	private static boolean hasCurrent(ServerLevel level, BlockPos at) {
		for (BlockPos near : BlockPos.betweenClosed(at.offset(-20, 0, -20), at.offset(20, 0, 20))) {
			if (level.getBlockState(near).is(Blocks.BUBBLE_COLUMN)) {
				return true;
			}
		}
		return false;
	}

	private static void move(ClientGameTestContext context, TestServerContext server, Vec3 to) {
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + to.x + " " + (to.y - 1.62) + " " + to.z);
		context.waitTicks(30);
	}

	private static void picture(ClientGameTestContext context, TestServerContext server, String name, Vec3 from, Vec3 to) {
		move(context, server, from);
		context.runOnClient(client -> client.player.lookAt(EntityAnchorArgument.Anchor.EYES, to));
		context.getInput().pressKey(InputConstants.KEY_F1);
		context.waitTicks(20);
		context.takeScreenshot(TestScreenshotOptions.of(name).withSize(System.getenv("FATHOMS_BIG") == null ? 1280 : 2560, System.getenv("FATHOMS_BIG") == null ? 720 : 1440));
		context.getInput().pressKey(InputConstants.KEY_F1);
	}
}
