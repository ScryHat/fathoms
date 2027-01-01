package com.scryhat.fathoms;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** A dive in a copper suit. Runs alone with FATHOMS_LOOK=suit. */
public final class SuitTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!"suit".equals(System.getenv("FATHOMS_LOOK"))) {
			return;
		}
		try (var world = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(settings -> settings.setSeed("fathoms")).create()) {
			TestServerContext server = world.getServer();
			context.runOnClient(client -> client.options.renderDistance().set(6));
			for (String rule : new String[] {"spawn_mobs false", "natural_health_regeneration false", "keep_inventory true", "immediate_respawn true"}) {
				server.runCommand("gamerule minecraft:" + rule);
			}
			server.runCommand("gamemode survival @a");
			for (String[] piece : new String[][] {{"head", "helmet"}, {"chest", "suit"}, {"legs", "leggings"}, {"feet", "boots"}}) {
				check(server, "part of a suit works", s -> DivingSuit.wornBy(player(s)) == null);
				server.runCommand("item replace entity @a armor." + piece[0] + " with scryhatfathoms:copper_diving_" + piece[1]);
			}
			context.waitTicks(3);

			// On land: slow, and the tank fills up.
			double speed = server.computeOnServer(s -> player(s).getAttributeValue(Attributes.MOVEMENT_SPEED));
			say("speed on land " + speed);
			check(server, "not slow on land", s -> Math.abs(speed - 0.06) < 0.001);
			context.waitTicks(330);
			check(server, "the tank isn't full", s -> player(s).getAirSupply() == 12000);

			// Sinking, and rising with jump.
			BlockPos water = server.computeOnServer(s -> water(s.getLevel(Fathoms.OCEAN), 250, 290));
			double top = server.computeOnServer(s -> s.getLevel(Fathoms.OCEAN).getSeaLevel());
			to(server, water, top - 60);
			context.waitTicks(40);
			double sinking = speed(context, server, 40);
			context.getInput().holdKey(options -> options.keyJump);
			context.waitTicks(30);
			double rising = speed(context, server, 40);
			context.getInput().releaseKey(options -> options.keyJump);
			say("sinks at " + sinking + " and rises at " + rising + " blocks per second");
			check(server, "wrong speed up or down", s -> Math.abs(sinking + 5.5) < 0.4 && Math.abs(rising - 5.5) < 0.4);
			check(server, "swims", s -> !player(s).isSwimming());

			// Along the bottom, over what is in the way.
			server.runCommand("give @a minecraft:coal 5");
			to(server, water, top - 240);
			context.waitTicks(200);
			check(server, "doesn't reach the bottom", s -> player(s).onGround());
			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("suit-on-the-bottom"));
			context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
			Vec3 from = server.computeOnServer(s -> player(s).position());
			context.getInput().holdKey(options -> options.keyUp);
			context.getInput().holdKey(options -> options.keySprint);
			context.waitTicks(40);
			check(server, "swims along the bottom", s -> !player(s).isSwimming());
			context.getInput().releaseKey(options -> options.keyUp);
			context.getInput().releaseKey(options -> options.keySprint);
			say("two seconds of walking: " + server.computeOnServer(s -> player(s).position().subtract(from).horizontalDistance()) + " blocks");

			// Riptide does nothing.
			server.runCommand("item replace entity @a weapon.mainhand with minecraft:trident[enchantments={\"minecraft:riptide\":3}]");
			context.runOnClient(client -> client.player.setXRot(-90));
			context.getInput().holdMouseFor(InputConstants.MOUSE_BUTTON_RIGHT, 14);
			context.waitTicks(3);
			check(server, "Riptide works", s -> !player(s).isAutoSpinAttack() && player(s).getDeltaMovement().y < 0.3);
			server.runCommand("item replace entity @a weapon.mainhand with minecraft:air");

			// The bottom: the suit wears down, and with coal it only gets chilly.
			BlockPos trench = server.computeOnServer(s -> water(s.getLevel(Fathoms.OCEAN), 930, 1010));
			server.runCommand("effect give @a minecraft:instant_health 1 10 true");
			server.runOnServer(s -> dive(s).setCold(0.49F));
			int before = damage(server);
			int coal = coal(server);
			hold(context, server, trench, top - 900, 200);
			int worn = damage(server) - before;
			float cold = server.computeOnServer(s -> dive(s).cold());
			say("10 seconds at 900 blocks cost " + worn + " of 1000, cold " + cold + ", coal " + coal + " to " + coal(server) + ", burning "
					+ server.computeOnServer(s -> dive(s).suit().burning()));
			check(server, "wears down too fast or too slowly", s -> worn >= 26 && worn <= 33);
			check(server, "too cold with coal", s -> cold == 0.5F);
			check(server, "burns no coal", s -> dive(s).suit().burning() > 0);
			check(server, "the deep hurts", s -> player(s).getHealth() == 20);
			server.runCommand("clear @a minecraft:coal");
			server.runOnServer(s -> dive(s).suit().setBurning(0));
			hold(context, server, trench, top - 900, 100);
			say("5 seconds later without coal: cold " + server.computeOnServer(s -> dive(s).cold()));
			check(server, "warm without coal", s -> dive(s).cold() > 0.55F);
			server.runOnServer(s -> dive(s).setCold(0));

			// A bite hits the suit. One that is too much for it goes through.
			int whole = damage(server);
			server.runCommand("damage @p 14 minecraft:mob_attack");
			context.waitTicks(2);
			int bite = damage(server) - whole;
			say("a bite of 14 costs " + bite);
			check(server, "a bite doesn't hit the suit", s -> player(s).getHealth() == 20 && bite > 225 && bite < 245);
			server.runOnServer(s -> DivingSuit.COPPER.setDamage(player(s), 800));
			hold(context, server, trench, top - 900, 30);
			context.takeScreenshot(TestScreenshotOptions.of("suit-cracked"));
			server.runOnServer(s -> DivingSuit.COPPER.setDamage(player(s), 990));
			to(server, trench, top - 130);
			context.waitTicks(1);
			server.runCommand("damage @p 10 minecraft:mob_attack");
			context.waitTicks(2);
			float health = server.computeOnServer(s -> player(s).getHealth());
			say("health after the suit gave way: " + health);
			check(server, "the rest of the bite is lost", s -> health < 20 && health > 10 && damage(s) == 1000);
			check(server, "a flooded suit has air", s -> player(s).getAirSupply() <= 300 && Depths.limit(player(s)) == Depths.SHALLOWS);

			// Repairs, in air.
			server.runCommand("execute in minecraft:overworld run tp @a 0 200 0");
			server.runCommand("execute in minecraft:overworld run setblock 0 199 0 minecraft:stone");
			server.runCommand("item replace entity @a weapon.mainhand with minecraft:copper_ingot 16");
			context.waitTicks(40);
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(5);
			int repaired = damage(server);
			say("one ingot leaves " + repaired + " damage");
			check(server, "an ingot doesn't repair", s -> repaired == 937 && player(s).getMainHandItem().getCount() == 15);
			server.runOnServer(s -> DivingSuit.COPPER.setDamage(player(s), 1000));
			server.runCommand("damage @p 8 minecraft:mob_attack");
			context.waitTicks(2);
			check(server, "a worn out suit is gone", s -> DivingSuit.wornBy(player(s)) != null);

			// A flooded suit at the bottom kills right away, and stays.
			server.runCommand("effect give @a minecraft:instant_health 1 10 true");
			int deaths = server.computeOnServer(s -> deaths(s));
			to(server, trench, top - 900);
			context.waitTicks(25);
			check(server, "the deep doesn't kill", s -> deaths(s) == deaths + 1);
			context.waitTicks(20);
			check(server, "the suit is gone", s -> DivingSuit.wornBy(player(s)) != null && damage(s) == 1000);
		}
	}

	private static int deaths(MinecraftServer server) {
		return player(server).getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.DEATHS));
	}

	private static void say(String what) {
		System.out.println("Health of the suit: " + what);
	}

	private static double speed(ClientGameTestContext context, TestServerContext server, int ticks) {
		double from = server.computeOnServer(s -> player(s).getY());
		context.waitTicks(ticks);
		return (server.computeOnServer(s -> player(s).getY()) - from) / ticks * 20;
	}

	private static int damage(MinecraftServer server) {
		return DivingSuit.COPPER.damage(player(server));
	}

	private static int damage(TestServerContext server) {
		return server.computeOnServer(SuitTest::damage);
	}

	private static int coal(TestServerContext server) {
		return server.computeOnServer(s -> player(s).getInventory().countItem(net.minecraft.world.item.Items.COAL));
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static Dive dive(MinecraftServer server) {
		return ((Dive.Diver) player(server)).scryhatfathoms$dive();
	}

	private static void to(TestServerContext server, BlockPos at, double y) {
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + (at.getX() + 0.5) + " " + y + " " + (at.getZ() + 0.5));
	}

	private static void hold(ClientGameTestContext context, TestServerContext server, BlockPos at, double y, int ticks) {
		for (int i = 0; i < ticks; i += 5) {
			to(server, at, y);
			context.waitTicks(5);
		}
	}

	/** Water over a sea floor that is this deep. */
	private static BlockPos water(ServerLevel level, int from, int to) {
		for (int i = 0; i < 16000; i++) {
			BlockPos pos = new BlockPos(i % 128 * 24 - 1536, 0, i / 128 * 24 - 1536);
			int depth = level.getSeaLevel() - level.getChunkSource().getGenerator().getFirstFreeHeight(pos.getX(), pos.getZ(),
					Heightmap.Types.OCEAN_FLOOR_WG, level, level.getChunkSource().randomState());
			if (depth >= from && depth <= to) {
				return pos;
			}
		}
		throw new AssertionError("No such water");
	}

	private interface Check {
		boolean holds(MinecraftServer server);
	}

	private static void check(TestServerContext server, String problem, Check check) {
		if (!server.computeOnServer(check::holds)) {
			throw new AssertionError(problem);
		}
	}
}
