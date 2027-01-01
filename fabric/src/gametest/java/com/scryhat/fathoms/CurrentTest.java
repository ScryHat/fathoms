package com.scryhat.fathoms;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** The swimming sets, and rides in the warm currents. Runs alone with FATHOMS_LOOK=current. */
public final class CurrentTest implements FabricClientGameTest {
	private static final String[][] PIECES = {{"head", "mask"}, {"chest", "suit"}, {"legs", "leggings"}, {"feet", "flippers"}};

	private record Current(BlockPos floor, int depth, boolean down, int width) {
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!"current".equals(System.getenv("FATHOMS_LOOK"))) {
			return;
		}
		try (var world = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(settings -> settings.setSeed("fathoms")).create()) {
			TestServerContext server = world.getServer();
			context.runOnClient(client -> client.options.renderDistance().set(8));
			for (String rule : new String[] {"spawn_mobs false", "natural_health_regeneration false", "keep_inventory true", "immediate_respawn true"}) {
				server.runCommand("gamerule minecraft:" + rule);
			}
			server.runCommand("gamemode survival @a");
			sets(server);

			List<Current> currents = server.computeOnServer(CurrentTest::currents);
			for (Current current : currents) {
				say((current.down ? "down" : "up") + " at " + current.floor.toShortString() + ", " + current.depth + " deep, " + current.width + " blocks");
			}
			check(server, "no two currents", s -> currents.size() > 1);
			Current down = currents.stream().filter(Current::down).max((a, b) -> a.depth - b.depth).orElseThrow();
			Current up = currents.stream().filter(current -> !current.down && current.floor.closerThan(down.floor, 40)).findFirst().orElseThrow();
			wear(server, "abyssal");
			ride(context, server, down, 150, "abyssal");
			context.takeScreenshot(TestScreenshotOptions.of("current-bottom"));
			ride(context, server, up, up.depth - 3, "abyssal");
			for (String[] piece : new String[][] {{"head", "helmet"}, {"chest", "suit"}, {"legs", "leggings"}, {"feet", "boots"}}) {
				server.runCommand("item replace entity @a armor." + piece[0] + " with scryhatfathoms:copper_diving_" + piece[1]);
			}
			ride(context, server, down, 150, "copper suit");
			ride(context, server, up, up.depth - 3, "copper suit");

			drops(context, server, down.floor);

			// Pictures from beside one, where there is light.
			server.runCommand("gamemode spectator @a");
			double top = server.computeOnServer(s -> s.getLevel(Fathoms.OCEAN).getSeaLevel());
			BlockPos beside = down.floor.offset(4, 0, 12);
			server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + beside.getX() + " " + (top - 30) + " " + beside.getZ() + " 180 10");
			context.waitTicks(200);
			context.takeScreenshot(TestScreenshotOptions.of("current-beside").withSize(1280, 720));
		}
	}

	/** Kills ten of each creature that leaves something for the gear. */
	private static void drops(ClientGameTestContext context, TestServerContext server, BlockPos at) {
		String[][] kinds = {{"tiger_shark", "shark_skin"}, {"great_white_shark", "shark_skin"}, {"snatcher", "snatcher_hide"}, {"anglerfish", "anglerfish_lure"}, {"leviathan", "leviathan_scale"}};
		int[] least = {10, 40, 10, 10, 40};
		int[] most = {20, 60, 10, 10, 60};
		server.runCommand("gamemode creative @a");
		to(server, at.offset(20, 0, 0), 60);
		context.waitTicks(20);
		for (int i = 0; i < kinds.length; i++) {
			String kind = "scryhatfathoms:" + kinds[i][0];
			for (int j = 0; j < 10; j++) {
				server.runCommand("execute at @p run summon " + kind + " ~ ~ ~8");
			}
			server.runCommand("execute as @e[type=" + kind + "] run damage @s 10000 minecraft:player_attack by @p");
			context.waitTicks(30);
			String part = kinds[i][1];
			int dropped = server.computeOnServer(s -> player(s).level().getEntitiesOfClass(ItemEntity.class, player(s).getBoundingBox().inflate(64),
					item -> item.getItem().getItem().getDescriptionId().endsWith("." + part)).stream().mapToInt(item -> item.getItem().getCount()).sum());
			say("ten " + kind + " leave " + dropped + " " + part);
			int kindOf = i;
			check(server, "wrong drops", s -> dropped >= least[kindOf] && dropped <= most[kindOf]);
			server.runCommand("kill @e[type=minecraft:item]");
		}
	}

	private static void sets(TestServerContext server) {
		int[] depths = {300, 500, 800, 1000};
		int[] tanks = {75, 140, 185, 225};
		float[] warmth = {0.2F, 0.52F, 0.64F, 0.76F};
		for (DivingSet set : DivingSet.values()) {
			int i = set.ordinal();
			wear(server, set.id());
			say(set.id() + ": " + server.computeOnServer(s -> Depths.limit(player(s)) + " deep, " + player(s).getMaxAirSupply() + " air, warmth "
					+ DivingPiece.warmth(player(s)) + ", speed " + Swimming.speed(player(s)) + ", armor " + player(s).getArmorValue()));
			check(server, "wrong numbers", s -> Depths.limit(player(s)) == depths[i] && player(s).getMaxAirSupply() == 300 + tanks[i] * 20
					&& Math.abs(DivingPiece.warmth(player(s)) - warmth[i]) < 0.001);
			if (i > 0) {
				server.runCommand("item replace entity @a armor.head with scryhatfathoms:" + DivingSet.values()[i - 1].id() + "_mask");
				check(server, "the weakest piece doesn't count", s -> Depths.limit(player(s)) == depths[i - 1]);
				check(server, "no recipe", s -> List.of(DivingPiece.values()).stream().allMatch(piece -> upgrades(s, set, piece)));
			}
		}
	}

	/** Whether a smithing table makes this from the same piece of the set before, and keeps what it was enchanted or named. */
	private static boolean upgrades(MinecraftServer server, DivingSet set, DivingPiece piece) {
		ItemStack before = new ItemStack(DivingSet.values()[set.ordinal() - 1].item(piece));
		before.setDamageValue(5);
		List<String> parts = switch (set) {
			case DEEPGLOW -> List.of("anglerfish_lure", "snatcher_hide");
			case ABYSSAL -> List.of("leviathan_scale", "leviathan_scale");
			default -> List.of("shark_skin", "shark_skin");
		};
		List<ItemStack> stacks = parts.stream().map(name -> new ItemStack(Content.gear().stream()
				.filter(item -> item.getDescriptionId().endsWith("." + name)).findFirst().orElseThrow())).toList();
		SmithingRecipeInput input = new SmithingRecipeInput(stacks.get(0), before, stacks.get(1));
		return server.getRecipeManager().getRecipeFor(RecipeType.SMITHING, input, server.overworld()).map(recipe -> recipe.value().assemble(input))
				.filter(made -> made.is(set.item(piece)) && made.getDamageValue() == 5).isPresent();
	}

	private static void ride(ClientGameTestContext context, TestServerContext server, Current current, int depth, String wearing) {
		server.runCommand("effect give @a minecraft:instant_health 1 10 true");
		server.runOnServer(s -> dive(s).setCold(0.3F));
		double top = server.computeOnServer(s -> s.getLevel(Fathoms.OCEAN).getSeaLevel());
		to(server, current.floor, top - depth);
		context.waitTicks(10);
		double last = y(server);
		double fastest = 0;
		int ticks = 10;
		for (; ticks < 1600; ticks += 10) {
			context.waitTicks(10);
			double now = y(server);
			fastest = Math.max(fastest, Math.abs(now - last) * 2);
			if (Math.abs(now - last) < 0.5 && ticks > 40) {
				break;
			}
			last = now;
		}
		double end = y(server);
		float cold = server.computeOnServer(s -> dive(s).cold());
		float health = server.computeOnServer(s -> player(s).getHealth());
		say(wearing + (current.down ? " down" : " up") + " from " + depth + " to " + (top - end) + " in " + ticks / 20.0 + " s, at most " + fastest
				+ " blocks per second, cold " + cold + ", health " + health);
		double speed = fastest;
		check(server, "wrong speed", s -> speed > 17 && speed < 23);
		check(server, "gets cold, warm or hurt", s -> (current.down ? Math.abs(cold - 0.3F) < 0.02F : cold > 0.15F && cold < 0.25F) && health == 20);
		check(server, "doesn't get to the end", s -> current.down ? end - current.floor.getY() < 8 : top - end < 6);
	}

	private static List<Current> currents(MinecraftServer server) {
		ServerLevel level = server.getLevel(Fathoms.OCEAN);
		List<Current> found = new ArrayList<>();
		for (int x = -8; x < 8; x++) {
			for (int z = -8; z < 8; z++) {
				level.getChunk(x, z);
			}
		}
		for (int x = -124; x < 124; x++) {
			for (int z = -124; z < 124; z++) {
				BlockPos floor = new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - 1, z);
				BlockState state = level.getBlockState(floor);
				boolean down = state.is(Blocks.MAGMA_BLOCK);
				if (!down && !state.is(Blocks.SOUL_SAND)) {
					continue;
				}
				BlockState over = level.getBlockState(floor.above());
				if (!over.is(Blocks.BUBBLE_COLUMN) || over.getValue(BubbleColumnBlock.DRAG_DOWN) != down) {
					throw new AssertionError("No bubbles at " + floor);
				}
				int width = 0;
				for (BlockPos near : BlockPos.betweenClosed(x - 1, 100, z - 1, x + 1, 100, z + 1)) {
					width += level.getBlockState(near).is(Blocks.BUBBLE_COLUMN) ? 1 : 0;
				}
				if (width > 6) {
					found.add(new Current(floor, level.getSeaLevel() - floor.getY(), down, width));
				}
			}
		}
		// Only the middles.
		found.removeIf(current -> found.stream().anyMatch(other -> other.width > current.width && Math.abs(other.floor.getX() - current.floor.getX()) < 3
				&& Math.abs(other.floor.getZ() - current.floor.getZ()) < 3));
		return found;
	}

	private static void wear(TestServerContext server, String set) {
		for (String[] piece : PIECES) {
			server.runCommand("item replace entity @a armor." + piece[0] + " with scryhatfathoms:" + set + "_" + piece[1]);
		}
	}

	private static void to(TestServerContext server, BlockPos at, double y) {
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + (at.getX() + 0.5) + " " + y + " " + (at.getZ() + 0.5));
	}

	private static double y(TestServerContext server) {
		return server.computeOnServer(s -> player(s).getY());
	}

	private static void say(String what) {
		System.out.println("Health of the current: " + what);
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static Dive dive(MinecraftServer server) {
		return ((Dive.Diver) player(server)).scryhatfathoms$dive();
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
