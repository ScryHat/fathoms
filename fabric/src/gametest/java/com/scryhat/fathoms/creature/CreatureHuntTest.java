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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;

/** The creatures hunt a real player in a real world. Runs alone with FATHOMS_LOOK=creature-hunt-sharks or creature-hunt-others. */
public class CreatureHuntTest implements FabricClientGameTest {
	/** What one look at the hunt shows. */
	private record Look(int mood, double distance, float health, double y, double speed) {
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		boolean sharks = "creature-hunt-sharks".equals(System.getenv("FATHOMS_LOOK"));
		if (!sharks && !"creature-hunt-others".equals(System.getenv("FATHOMS_LOOK"))) {
			return;
		}
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(settings -> settings.setSeed("5")).create()) {
			TestServerContext server = world.getServer();
			context.runOnClient(client -> client.options.gamma().set(1.0));
			server.runOnServer(s -> {
				Setting.ALL.forEach(setting -> setting.set(setting.usual));
				Setting.ALL.stream().filter(setting -> setting.name.equals("spawning")).forEach(setting -> setting.set(0));
			});
			for (String piece : new String[] {"head kelp_mask", "chest kelp_suit", "legs kelp_leggings", "feet kelp_flippers"}) {
				server.runCommand("item replace entity @a armor." + piece.replace(" ", " with scryhatfathoms:"));
			}
			server.runCommand("gamerule minecraft:spawn_mobs false");
			server.runCommand("effect give @a minecraft:water_breathing infinite 0 true");
			server.runCommand("effect give @a minecraft:night_vision infinite 0 true");
			server.runCommand("attribute @p minecraft:max_health base set 200");
			server.runCommand("effect give @a minecraft:instant_health 1 10 true");
			if (sharks) {
				shark(context, server, Creatures.tigerShark, 2);
				command(context, server);
				shark(context, server, Creatures.greatWhiteShark, 1);
			} else if ("giant_eel".equals(System.getenv("FATHOMS_CREATURE"))) {
				eel(context, server);
			} else if ("anglerfish".equals(System.getenv("FATHOMS_CREATURE"))) {
				anglerfish(context, server);
			} else if ("leviathan".equals(System.getenv("FATHOMS_CREATURE"))) {
				leviathan(context, server);
			} else if ("snatcher".equals(System.getenv("FATHOMS_CREATURE"))) {
				snatcher(context, server);
			} else {
				eel(context, server);
				anglerfish(context, server);
				gentle(context, server);
				snatcher(context, server);
				leviathan(context, server);
			}
			// The game's own math crashes on these.
			check(SeaHunter.turn(-0F, 0, 5) == 0 && SeaHunter.turn(0, -0F, 5) == 0 && SeaHunter.approach(-0F, 0, 5) == 0
					&& SeaHunter.approach(0, -0F, 5) == 0, "It can't turn from 0 to 0");
			System.out.println("Hunt: all good");
		}
	}

	/** The reef shark bites only after it was hurt, and the whale shark never. */
	private static void gentle(ClientGameTestContext context, TestServerContext server) {
		for (EntityType<? extends SeaHunter> type : java.util.List.of(Creatures.reefShark, Creatures.whaleShark)) {
			start(context, server, type, new Vec3(type == Creatures.reefShark ? 4 : 9, 1, 3), 220);
			context.waitTicks(100);
			Look before = look(server, type);
			log(-3, before);
			check(before.mood == SeaHunter.CALM && before.speed > 0.02, type + " isn't calm: " + before);
			server.runOnServer(s -> {
				ServerLevel level = s.getLevel(Fathoms.OCEAN);
				ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
				level.getEntities(type, hunter -> true).getFirst().hurtServer(level, level.damageSources().playerAttack(player), 1);
			});
			boolean struck = false;
			for (int i = 0; i < 60; i++) {
				context.waitTicks(4);
				struck |= look(server, type).mood == SeaHunter.STRIKING;
			}
			check(struck == (type == Creatures.reefShark), type + " fights back: " + struck);
		}
	}

	private static void command(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fathoms creature tiger_shark health 50");
		context.waitTicks(3);
		float most = server.computeOnServer(s -> s.getLevel(Fathoms.OCEAN).getEntities(Creatures.tigerShark, hunter -> true).getFirst().getMaxHealth());
		check(most == 50, "The command leaves its health at " + most);
		server.runCommand("fathoms creature tiger_shark reset");
		check(server.computeOnServer(s -> Setting.TIGER_SHARK.health().get()) == 30, "The command doesn't reset");
	}

	private static void shark(ClientGameTestContext context, TestServerContext server, EntityType<Shark> type, int enough) {
		start(context, server, type, new Vec3(14, 2, 6), 220);
		int circling = 0;
		int bites = 0;
		int still = 0;
		float health = look(server, type).health;
		for (int i = 0; i < 180; i++) {
			context.waitTicks(4);
			Look look = look(server, type);
			log(i, look);
			circling += look.mood == SeaHunter.HUNTING && look.distance > 4 && look.distance < 18 ? 1 : 0;
			still = look.speed < 0.03 ? still + 1 : 0;
			check(still < 10, "The shark is stuck");
			// The cold does about 2 at a time.
			if (look.health < health - 4) {
				bites++;
				System.out.println("Hunt: bitten, " + health + " to " + look.health);
				picture(context, server, type, type.toShortString() + "-bite-" + bites);
			} else if (i % 30 == 20) {
				picture(context, server, type, type.toShortString() + "-hunts-" + i);
			}
			health = look.health;
		}
		check(circling > 30, "The shark circles only for " + circling);
		check(bites >= enough, "The shark bites only " + bites + " times");
	}

	private static void eel(ClientGameTestContext context, TestServerContext server) {
		Vec3 at = CreatureLookTest.besideWall(server, 640);
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + at.x + " " + at.y + " " + at.z);
		server.runCommand("gamemode creative @a");
		context.runOnClient(client -> client.player.getAbilities().flying = true);
		context.waitTicks(80);
		server.runOnServer(s -> {
			// Or the pressure would hide the bites.
			Setting.KELP.depth().set(1100);
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			level.getEntities(EntityTypeTest.forClass(Mob.class), mob -> true).forEach(Entity::discard);
			GiantEel eel = Creatures.giantEel.create(level, EntitySpawnReason.COMMAND);
			eel.setPos(at);
			eel.setPersistenceRequired();
			level.addFreshEntity(eel);
		});
		context.waitTicks(10);
		Vec3[] places = server.computeOnServer(s -> {
			GiantEel eel = s.getLevel(Fathoms.OCEAN).getEntities(Creatures.giantEel, entity -> true).getFirst();
			check(eel.home() != null, "The eel finds no wall at " + at);
			Vec3 out = Vec3.atLowerCornerOf(eel.out().getUnitVec3i());
			return new Vec3[] {eel.home(), eel.home().add(out.scale(7)).add(0, -1, 0), eel.home().add(out.scale(4.5)).add(out.z * 2.5, -0.6, out.x * 2.5)};
		});
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + places[2].x + " " + places[2].y + " " + places[2].z);
		context.waitTicks(20);
		picture(context, server, Creatures.giantEel, "giant-eel-looks-out");
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + places[1].x + " " + places[1].y + " " + places[1].z);
		server.runCommand("gamemode survival @a");
		server.runCommand("effect give @a minecraft:instant_health 1 10 true");
		int bites = 0;
		boolean back = false;
		float health = look(server, Creatures.giantEel).health;
		for (int i = 0; i < 110 && bites < 2; i++) {
			context.waitTicks(3);
			// The player stays there.
			server.runOnServer(s -> {
				ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
				player.teleportTo(places[1].x, places[1].y, places[1].z);
			});
			Look look = look(server, Creatures.giantEel);
			Vec3 head = server.computeOnServer(s -> s.getLevel(Fathoms.OCEAN).getEntities(Creatures.giantEel, entity -> true).getFirst().position());
			System.out.printf("Hunt: %d eel mood %d from home %.1f distance %.1f health %.1f%n", i, look.mood, head.distanceTo(places[0]), look.distance,
					look.health);
			back |= bites == 1 && head.distanceTo(places[0]) > 9 && look.distance > 14;
			if (look.health < health - 7) {
				bites++;
				System.out.println("Hunt: eel bites, " + health + " to " + look.health);
			}
			if (look.mood == SeaHunter.STRIKING || bites == 1 && i % 2 == 0 && !back) {
				picture(context, server, Creatures.giantEel, "giant-eel-" + i);
			}
			health = look.health;
		}
		check(bites >= 2, "The eel bites only " + bites + " times");
		check(back, "The eel doesn't go back into its wall");
	}

	private static void anglerfish(ClientGameTestContext context, TestServerContext server) {
		start(context, server, Creatures.anglerfish, new Vec3(7, -1, 6), 320);
		context.waitTicks(60);
		Look waiting = look(server, Creatures.anglerfish);
		log(-4, waiting);
		check(waiting.mood == SeaHunter.HUNTING && waiting.distance > 6, "The anglerfish doesn't wait: " + waiting);
		// Somebody comes closer.
		server.runOnServer(s -> {
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			SeaHunter hunter = s.getLevel(Fathoms.OCEAN).getEntities(Creatures.anglerfish, entity -> true).getFirst();
			player.teleportTo(hunter.getX() - 3, hunter.getY(), hunter.getZ() - 2.5);
		});
		int bites = 0;
		float health = look(server, Creatures.anglerfish).health;
		for (int i = 0; i < 60; i++) {
			context.waitTicks(4);
			Look look = look(server, Creatures.anglerfish);
			log(i, look);
			if (look.health < health - 4) {
				System.out.println("Hunt: snapped, " + health + " to " + look.health);
				check(look.health < health - 12, "The snap is too weak");
				picture(context, server, Creatures.anglerfish, "anglerfish-bite-" + ++bites);
			}
			health = look.health;
		}
		check(bites >= 1, "The anglerfish doesn't bite");
	}

	private static void snatcher(ClientGameTestContext context, TestServerContext server) {
		start(context, server, Creatures.snatcher, new Vec3(12, 1, 6), 220);
		boolean held = false;
		boolean aimed = false;
		for (int i = 0; i < 100 && !held; i++) {
			context.waitTicks(4);
			Look look = look(server, Creatures.snatcher);
			log(i, look);
			held = look.mood == SeaHunter.HOLDING;
			if (i == 3) {
				picture(context, server, Creatures.snatcher, "snatcher-comes");
			}
			if (look.mood == SeaHunter.AIMING && !aimed) {
				aimed = true;
				context.waitTicks(8);
				picture(context, server, Creatures.snatcher, "snatcher-aims");
			}
		}
		check(aimed, "The snatcher doesn't turn around first");
		check(held, "The snatcher doesn't grab");
		Look before = look(server, Creatures.snatcher);
		for (int i = 0; i < 10; i++) {
			context.waitTicks(5);
			System.out.println("Hunt: holding " + server.computeOnServer(s -> {
				ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
				SeaHunter hunter = s.getLevel(Fathoms.OCEAN).getEntities(Creatures.snatcher, entity -> true).getFirst();
				return player.position() + " ground " + player.onGround() + " below " + player.level().getBlockState(player.blockPosition().below())
						+ " mood " + hunter.mood() + " squid " + hunter.position() + " collides " + hunter.horizontalCollision + hunter.verticalCollision;
			}));
		}
		picture(context, server, Creatures.snatcher, "snatcher-holds");
		Look after = look(server, Creatures.snatcher);
		log(-1, after);
		check(after.mood == SeaHunter.HOLDING && after.distance < 3.5, "It doesn't hold on: " + after);
		check(after.y < before.y - 3, "It doesn't drag down: " + before.y + " to " + after.y);
		check(after.health < before.health - 2, "It doesn't bite while it holds");
		// Hitting it hard enough makes it let go.
		server.runOnServer(s -> {
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			level.getEntities(Creatures.snatcher, hunter -> true).getFirst().hurtServer(level, level.damageSources().playerAttack(player), 9);
		});
		context.waitTicks(3);
		check(look(server, Creatures.snatcher).mood != SeaHunter.HOLDING, "It doesn't let go");
		context.waitTicks(40);
		Look fled = look(server, Creatures.snatcher);
		log(-2, fled);
		picture(context, server, Creatures.snatcher, "snatcher-flees");
		check(fled.distance > 6, "It doesn't swim away: " + fled);
	}

	/** It shows its lights before it charges, and can't get at somebody in a small room. */
	private static void leviathan(ClientGameTestContext context, TestServerContext server) {
		server.runOnServer(s -> Setting.LEVIATHAN_HEALTH.set(200));
		start(context, server, Creatures.leviathan, new Vec3(18, 2, 15), 260);
		server.runCommand("effect give @a minecraft:instant_health 1 10 true");
		int warning = 0;
		int bites = 0;
		float health = 200;
		Vec3 spot = server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().position());
		for (int i = 0; i < 250 && bites < 2; i++) {
			context.waitTicks(2);
			Look look = look(server, Creatures.leviathan);
			log(i, look);
			warning += look.mood == SeaHunter.NOTICING ? 2 : 0;
			check(look.mood != SeaHunter.STRIKING || server.computeOnServer(s ->
					s.getLevel(Fathoms.OCEAN).getEntities(Creatures.leviathan, entity -> true).getFirst().isLit()), "It charges without its lights");
			if (look.mood == SeaHunter.NOTICING && warning % 30 == 10 || look.mood == SeaHunter.STRIKING && bites == 0) {
				picture(context, server, Creatures.leviathan, "leviathan-" + i);
			}
			if (i > 0 && look.health < health - 10) {
				bites++;
				System.out.println("Hunt: leviathan bites, " + health + " to " + look.health);
				server.runOnServer(s -> s.getPlayerList().getPlayers().getFirst().teleportTo(spot.x, spot.y, spot.z));
			}
			health = look.health;
		}
		check(warning >= 50, "The leviathan doesn't warn: " + warning);
		check(bites >= 2, "The leviathan bites only " + bites + " times");
		// A room with a door.
		server.runOnServer(s -> {
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			BlockPos at = BlockPos.containing(spot);
			BlockPos.betweenClosed(at.offset(-4, -1, -4), at.offset(4, 4, 4)).forEach(pos -> {
				BlockPos in = pos.subtract(at);
				boolean wall = Math.abs(in.getX()) == 4 || Math.abs(in.getZ()) == 4 || in.getY() == -1 || in.getY() == 4;
				boolean door = in.getX() == 4 && in.getZ() == 0 && (in.getY() == 0 || in.getY() == 1);
				level.setBlockAndUpdate(pos, (wall && !door ? Blocks.PRISMARINE : Blocks.WATER).defaultBlockState());
			});
			s.getPlayerList().getPlayers().getFirst().teleportTo(at.getX() - 2, at.getY(), at.getZ() - 2);
		});
		context.waitTicks(20);
		health = look(server, Creatures.leviathan).health;
		boolean gone = false;
		for (int i = 0; i < 70 && !gone; i++) {
			context.waitTicks(10);
			Look look = look(server, Creatures.leviathan);
			log(1000 + i, look);
			check(look.health > health - 8, "The leviathan bites into a room");
			health = look.health;
			gone = look.mood == SeaHunter.CALM;
		}
		check(gone, "The leviathan doesn't give up");
	}

	private static void start(ClientGameTestContext context, TestServerContext server, EntityType<? extends SeaHunter> type, Vec3 from, int depth) {
		Vec3 at = CreatureLookTest.openWater(server, depth);
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + at.x + " " + at.y + " " + at.z);
		server.runCommand("gamemode survival @a");
		context.waitTicks(60);
		server.runOnServer(s -> {
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			// Drowned would take part in the hunt.
			level.getEntities(EntityTypeTest.forClass(Mob.class), mob -> true).forEach(Entity::discard);
			Vec3 player = s.getPlayerList().getPlayers().getFirst().position();
			SeaHunter hunter = type.create(level, EntitySpawnReason.COMMAND);
			hunter.setPos(player.add(from));
			hunter.setPersistenceRequired();
			level.addFreshEntity(hunter);
		});
	}

	private static Look look(TestServerContext server, EntityType<? extends SeaHunter> type) {
		return server.computeOnServer(s -> {
			ServerPlayer player = s.getPlayerList().getPlayers().getFirst();
			SeaHunter hunter = s.getLevel(Fathoms.OCEAN).getEntities(type, entity -> true).getFirst();
			return new Look(hunter.mood(), hunter.center().distanceTo(player.getBoundingBox().getCenter()), player.getHealth(), player.getY(),
					hunter.getDeltaMovement().length());
		});
	}

	private static void log(int i, Look look) {
		System.out.printf("Hunt: %d mood %d distance %.1f health %.1f y %.1f speed %.2f%n", i, look.mood, look.distance, look.health, look.y, look.speed);
	}

	private static void check(boolean good, String otherwise) {
		if (!good) {
			throw new AssertionError("Hunt: " + otherwise);
		}
	}

	private static void picture(ClientGameTestContext context, TestServerContext server, EntityType<? extends SeaHunter> type, String name) {
		Vec3 at = server.computeOnServer(s -> s.getLevel(Fathoms.OCEAN).getEntities(type, entity -> true).getFirst().center());
		context.runOnClient(client -> client.player.lookAt(EntityAnchorArgument.Anchor.EYES, at));
		context.getInput().pressKey(InputConstants.KEY_F1);
		context.waitTick();
		context.takeScreenshot(TestScreenshotOptions.of(name).withSize(1280, 720));
		context.getInput().pressKey(InputConstants.KEY_F1);
	}
}
