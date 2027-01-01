package com.scryhat.fathoms;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;

/** A first dive, played like a player would. Run it with {@code :fabric:runClientGametest}. */
public final class FathomsClientTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (System.getenv("FATHOMS_LOOK") != null) {
			return;
		}
		try (var world = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(settings -> settings.setSeed("fathoms")).create()) {
			TestServerContext server = world.getServer();
			context.waitFor(client -> client.level != null && client.player != null);
			context.runOnClient(client -> {
				client.options.renderDistance().set(10);
				client.options.fov().set(85);
			});
			server.runCommand("gamemode creative @a");
			server.runCommand("gamerule minecraft:spawn_mobs false");
			server.runCommand("gamerule minecraft:natural_health_regeneration false");
			server.runCommand("time set noon");
			server.runCommand("weather clear 1000000");

			// A broken portal that the world generated with.
			BoundingBox box = server.computeOnServer(s -> find(s.overworld(), "broken_portal"));
			Vec3 middle = Vec3.atCenterOf(box.getCenter());
			view(context, server, "minecraft:overworld", middle.add(3, 3, 8), middle);
			picture(context, "1-broken-portal");
			PortalRing ring = server.computeOnServer(s -> repair(s.overworld(), box));
			Direction out = ring.axis() == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
			Vec3 before = ring.standing().add(Vec3.atLowerCornerOf(out.getUnitVec3i()).scale(1.6));
			server.runCommand("gamemode survival @a");
			server.runCommand("item replace entity @a weapon.mainhand with minecraft:heart_of_the_sea");
			view(context, server, "minecraft:overworld", before, Vec3.atBottomCenterOf(ring.corner()));
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(10);
			check(server, "the heart didn't wake the portal", s -> ring.isLit(s.overworld()));
			check(server, "the heart wasn't used up", s -> player(s).getMainHandItem().isEmpty());
			server.runCommand("gamemode creative @a");
			view(context, server, "minecraft:overworld", middle.add(3, 2, 7), middle);
			picture(context, "2-lit-portal");

			// Through it.
			server.runCommand("gamemode survival @a");
			view(context, server, "minecraft:overworld", ring.standing(), ring.standing().add(1, 1, 1));
			context.waitFor(client -> Depths.isOcean(client.level), 400);
			context.waitTicks(100);
			BlockPos arrival = server.computeOnServer(s -> player(s).blockPosition());
			check(server, "arrives in the water", s -> !player(s).isInWater());
			check(server, "arrives hurt", s -> player(s).getHealth() == 20 && dive(s).cold() == 0);
			Vec3 portal = Vec3.atCenterOf(arrival);
			view(context, server, ocean(), portal.add(-2.4, 0, -4.6), portal.add(0.8, 0.5, 0));
			picture(context, "3-arrival");
			server.runCommand("gamemode creative @a");
			view(context, server, ocean(), portal.add(-13, 7, -14), portal);
			picture(context, "4-arrival-outside");

			// The deep without gear: a warning, then damage, and cold that stays.
			BlockPos deep = server.computeOnServer(s -> water(s.getLevel(Fathoms.OCEAN), 200, 280));
			double y = server.computeOnServer(s -> s.getLevel(Fathoms.OCEAN).getSeaLevel()) - 180 - 1.62;
			Vec3 dive = new Vec3(deep.getX() + 0.5, y, deep.getZ() + 0.5);
			server.runCommand("effect give @a minecraft:water_breathing infinite 0 true");
			view(context, server, ocean(), dive, dive.add(5, 1, 0));
			server.runCommand("gamemode survival @a");
			hold(context, server, dive, 80);
			check(server, "pressure hurts without a warning", s -> player(s).getHealth() == 20);
			context.takeScreenshot(TestScreenshotOptions.of("5-pressure"));
			hold(context, server, dive, 60);
			float health = server.computeOnServer(s -> player(s).getHealth());
			System.out.println("Health after 7 seconds too deep: " + health + ", cold " + server.computeOnServer(s -> dive(s).cold()));
			if (health >= 20 || health < 10) {
				throw new AssertionError("Health after 7 seconds too deep: " + health);
			}

			// With the gear, only the cold is left, and it is slower.
			server.runCommand("effect give @a minecraft:instant_health 1 10 true");
			server.runOnServer(s -> player(s).setAirSupply(300));
			check(server, "without a suit there is a tank", s -> player(s).getMaxAirSupply() == 300);
			int hungry = swimFar(context, server);
			for (String[] piece : List.of(new String[] {"head", "mask"}, new String[] {"chest", "suit"}, new String[] {"legs", "leggings"},
					new String[] {"feet", "flippers"})) {
				check(server, "a set with a gap holds", s -> Depths.limit(player(s)) == Depths.SHALLOWS);
				server.runCommand("item replace entity @a armor." + piece[0] + " with scryhatfathoms:kelp_" + piece[1]);
			}
			server.runCommand("effect give @a minecraft:instant_health 1 10 true");
			check(server, "the full set doesn't hold", s -> Depths.limit(player(s)) == Depths.DEEP);
			int fed = swimFar(context, server);
			System.out.println("Health of the stomach: 400 blocks cost " + hungry + ", with leggings " + fed);
			if (hungry != 8 || fed != 7) {
				throw new AssertionError("Swimming costs " + hungry + " food, and " + fed + " with leggings");
			}
			air(context, server, dive);
			riptide(context, server, dive.add(0, 80, 0));
			server.runOnServer(s -> dive(s).setCold(0));
			hold(context, server, dive, 200);
			float cold = server.computeOnServer(s -> dive(s).cold());
			System.out.println("With gear: health " + server.computeOnServer(s -> player(s).getHealth()) + ", cold " + cold);
			check(server, "pressure hurts although the gear holds", s -> player(s).getHealth() == 20);
			if (cold < 0.085 || cold > 0.13) {
				throw new AssertionError("Cold after 10 seconds with gear: " + cold);
			}
			context.takeScreenshot(TestScreenshotOptions.of("6-gear"));
			server.runOnServer(s -> dive(s).setCold(1));
			hold(context, server, dive, 60);
			context.takeScreenshot(TestScreenshotOptions.of("7-cold"));
			check(server, "full cold doesn't hurt", s -> player(s).getHealth() < 20);

			// A ruin in the Twilight, and its fire.
			server.runCommand("gamemode creative @a");
			BoundingBox ruin = server.computeOnServer(s -> dryRuin(s.getLevel(Fathoms.OCEAN)));
			Vec3 center = Vec3.atCenterOf(ruin.getCenter());
			view(context, server, ocean(), center.add(-12, 5, -12), center);
			picture(context, "8-twilight-ruin");
			BlockPos fire = server.computeOnServer(s -> fire(s.getLevel(Fathoms.OCEAN), ruin));
			Vec3 beside = server.computeOnServer(s -> beside(s.getLevel(Fathoms.OCEAN), fire));
			view(context, server, ocean(), beside, center);
			picture(context, "9-air-pocket");
			server.runCommand("gamemode survival @a");
			server.runOnServer(s -> dive(s).setCold(0.9F));
			context.waitTicks(130);
			check(server, "the fire doesn't warm", s -> dive(s).cold() == 0);

			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("10-gear-worn"));
		}
	}

	private static String ocean() {
		return Fathoms.OCEAN.identifier().toString();
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static Dive dive(MinecraftServer server) {
		return ((Dive.Diver) player(server)).scryhatfathoms$dive();
	}

	private static BoundingBox find(ServerLevel level, String structure) {
		BlockPos found = level.findNearestMapStructure(TagKey.<Structure>create(Registries.STRUCTURE, Fathoms.id(structure)), BlockPos.ZERO, 100, false);
		if (found == null) {
			throw new AssertionError("No " + structure);
		}
		System.out.println(structure + " at " + found);
		for (var start : level.getChunk(found).getAllStarts().values()) {
			if (start.getPieces().size() == 1) {
				return start.getBoundingBox();
			}
		}
		throw new AssertionError("No " + structure + " at " + found);
	}

	private static BoundingBox dryRuin(ServerLevel level) {
		var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(Fathoms.id("ruin_twilight"));
		for (int x = -40; x < 40; x++) {
			for (int z = -40; z < 40; z++) {
				var start = level.getChunk(x, z, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(structure);
				if (start != null) {
					BoundingBox box = start.getBoundingBox();
					all(box).forEach(level::getBlockState);
					if (all(box).anyMatch(pos -> level.getBlockState(pos).is(Blocks.CAMPFIRE))) {
						return box;
					}
				}
			}
		}
		throw new AssertionError("No ruin in the Twilight with air in it");
	}

	private static java.util.stream.Stream<BlockPos> all(BoundingBox box) {
		return BlockPos.betweenClosedStream(new BlockPos(box.minX(), box.minY(), box.minZ()), new BlockPos(box.maxX(), box.maxY(), box.maxZ()));
	}

	private static BlockPos fire(ServerLevel level, BoundingBox ruin) {
		return all(ruin).filter(pos -> level.getBlockState(pos).is(Blocks.CAMPFIRE)).findFirst().orElseThrow().immutable();
	}

	private static Vec3 beside(ServerLevel level, BlockPos fire) {
		return BlockPos.betweenClosedStream(fire.offset(-2, 0, -2), fire.offset(2, 0, 2)).map(BlockPos::immutable)
				.filter(pos -> pos.distManhattan(fire) >= 2 && level.getBlockState(pos).isAir() && !level.getBlockState(pos.below()).canBeReplaced())
				.findFirst().map(Vec3::atBottomCenterOf).orElseThrow();
	}

	/** Water over a sea floor that is this deep. */
	private static BlockPos water(ServerLevel level, int from, int to) {
		for (int i = 0; i < 4000; i++) {
			BlockPos pos = new BlockPos(i % 64 * 32 - 1024, 0, i / 64 * 32 - 1024);
			int depth = level.getSeaLevel() - level.getChunkSource().getGenerator().getFirstFreeHeight(pos.getX(), pos.getZ(),
					Heightmap.Types.OCEAN_FLOOR_WG, level, level.getChunkSource().randomState());
			if (depth >= from && depth <= to) {
				return pos;
			}
		}
		throw new AssertionError("No such water");
	}

	/** How much food 400 blocks of swimming cost. */
	private static int swimFar(ClientGameTestContext context, TestServerContext server) {
		server.runOnServer(s -> {
			player(s).getFoodData().setFoodLevel(20);
			player(s).getFoodData().setSaturation(0);
			for (int i = 0; i < 400; i++) {
				player(s).checkMovementStatistics(0, -1, 0);
			}
		});
		context.waitTicks(12);
		int food = server.computeOnServer(s -> player(s).getFoodData().getFoodLevel());
		server.runOnServer(s -> player(s).getFoodData().setFoodLevel(20));
		return 20 - food;
	}

	/** A full tank, air that lasts longer, and no air that stays when the suit comes off. */
	private static void air(ClientGameTestContext context, TestServerContext server, Vec3 dive) {
		server.runCommand("effect clear @a minecraft:water_breathing");
		server.runOnServer(s -> player(s).setAirSupply(player(s).getMaxAirSupply()));
		hold(context, server, dive, 200);
		int used = 1800 - server.computeOnServer(s -> player(s).getAirSupply());
		int shown = context.computeOnClient(client -> client.player.getMaxAirSupply());
		System.out.println("Health of the lungs: 10 seconds use " + used + " of " + shown + " ticks of air");
		if (used < 120 || used > 180 || shown != 1800) {
			throw new AssertionError("The tank doesn't work");
		}
		context.takeScreenshot(TestScreenshotOptions.of("6-air"));
		server.runCommand("fathoms diving kelp tank 30");
		context.waitTicks(3);
		check(server, "the command doesn't change the tank", s -> player(s).getMaxAirSupply() == 900 && player(s).getAirSupply() <= 900);
		server.runCommand("fathoms diving kelp tank reset");
		server.runCommand("item replace entity @a armor.chest with minecraft:air");
		context.waitTicks(5);
		check(server, "the air of the tank stays without it", s -> player(s).getAirSupply() <= 300);
		server.runCommand("item replace entity @a armor.chest with scryhatfathoms:kelp_suit");
		context.waitTicks(5);
		check(server, "a new suit fills the lungs", s -> player(s).getAirSupply() <= 300);
		server.runCommand("effect give @a minecraft:water_breathing infinite 0 true");
	}

	/** A trident with Riptide goes as far with flippers as without, and makes as hungry as swimming that far. */
	private static void riptide(ClientGameTestContext context, TestServerContext server, Vec3 from) {
		server.runCommand("item replace entity @a weapon.mainhand with minecraft:trident[enchantments={\"minecraft:riptide\":3}]");
		double bare = 0;
		for (String flippers : List.of("minecraft:air", "scryhatfathoms:kelp_flippers")) {
			server.runCommand("item replace entity @a armor.feet with " + flippers);
			server.runOnServer(s -> {
				player(s).getFoodData().setFoodLevel(20);
				player(s).getFoodData().setSaturation(0);
			});
			double far = 0;
			for (int i = 0; i < 3; i++) {
				view(context, server, ocean(), from, from.add(0, 20, 0.01));
				double start = server.computeOnServer(s -> player(s).getY());
				context.getInput().holdMouseFor(InputConstants.MOUSE_BUTTON_RIGHT, 14);
				context.waitTicks(30);
				far += server.computeOnServer(s -> player(s).getY()) - start;
			}
			int food = 20 - server.computeOnServer(s -> player(s).getFoodData().getFoodLevel());
			System.out.println("Health of the trident: three throws go " + far + " blocks and cost " + food + " food with " + flippers);
			if (far < 30 || food > far / 50 + 1 || bare > 0 && Math.abs(far / bare - 1) > 0.15) {
				throw new AssertionError("Riptide goes " + far + " blocks for " + food + " food, and " + bare + " without flippers");
			}
			bare = far;
		}
		server.runOnServer(s -> player(s).getFoodData().setFoodLevel(20));
		server.runCommand("item replace entity @a weapon.mainhand with minecraft:air");
	}

	/** Fills the gaps of the broken ring, like a player with the blocks from the chest. */
	private static PortalRing repair(ServerLevel level, BoundingBox box) {
		for (BlockPos corner : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			for (Direction right : new Direction[] {Direction.EAST, Direction.SOUTH}) {
				List<BlockPos> frame = new java.util.ArrayList<>();
				for (int x = 0; x < 2; x++) {
					frame.add(corner.relative(right, x).below());
					frame.add(corner.relative(right, x).above(3));
				}
				for (int y = 0; y < 3; y++) {
					frame.add(corner.relative(right, -1).above(y));
					frame.add(corner.relative(right, 2).above(y));
				}
				List<BlockPos> gaps = frame.stream().filter(pos -> !level.getBlockState(pos).is(PortalRing.FRAME)).toList();
				if (gaps.size() <= 4 && level.getBlockState(corner).is(Blocks.WATER)) {
					gaps.forEach(pos -> level.setBlockAndUpdate(pos, Blocks.PRISMARINE_BRICKS.defaultBlockState()));
					PortalRing ring = PortalRing.around(level, corner.immutable(), right.getAxis());
					if (ring != null) {
						// Plants in front of it would catch the click.
						for (BlockPos near : BlockPos.betweenClosed(corner.offset(-4, 0, -4), corner.offset(4, 4, 4))) {
							if (level.getBlockState(near).canBeReplaced() || level.getBlockState(near).is(Blocks.KELP_PLANT)
									|| level.getBlockState(near).is(Blocks.KELP)) {
								level.setBlock(near, Blocks.WATER.defaultBlockState(), 2);
							}
						}
						System.out.println("The ring had " + gaps.size() + " gaps");
						return ring;
					}
				}
			}
		}
		throw new AssertionError("No ring in " + box);
	}

	private static void view(ClientGameTestContext context, TestServerContext server, String dimension, Vec3 from, Vec3 to) {
		context.runOnClient(client -> client.player.getAbilities().flying = client.player.getAbilities().mayfly);
		server.runCommand("execute in " + dimension + " run tp @a " + from.x + " " + from.y + " " + from.z);
		context.waitTicks(20);
		context.runOnClient(client -> {
			client.player.setDeltaMovement(Vec3.ZERO);
			client.player.lookAt(EntityAnchorArgument.Anchor.EYES, to);
		});
		context.waitTicks(2);
	}

	/** Keeps the player at a depth, as they would sink or float otherwise. */
	private static void hold(ClientGameTestContext context, TestServerContext server, Vec3 at, int ticks) {
		for (int i = 0; i < ticks; i += 10) {
			server.runCommand("execute in " + ocean() + " run tp @a " + at.x + " " + at.y + " " + at.z);
			context.waitTicks(10);
		}
	}

	private static void picture(ClientGameTestContext context, String name) {
		context.getInput().pressKey(InputConstants.KEY_F1);
		context.waitTicks(100);
		context.takeScreenshot(TestScreenshotOptions.of(name).withSize(1280, 720));
		context.getInput().pressKey(InputConstants.KEY_F1);
		context.waitTicks(2);
	}

	private interface Check<T> {
		boolean holds(T game);
	}

	private static void check(TestServerContext server, String problem, Check<MinecraftServer> check) {
		if (!server.computeOnServer(check::holds)) {
			throw new AssertionError(problem);
		}
	}
}
