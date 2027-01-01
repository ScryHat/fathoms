package com.scryhat.fathoms;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Only pictures of the ocean, from the ice to the trenches. Runs alone with the environment variable FATHOMS_LOOK. */
public class FathomsLookTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (System.getenv("FATHOMS_LOOK") == null || System.getenv("FATHOMS_LOOK").matches("creature.*|gear|suit|current")) {
			return;
		}
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(settings -> settings.setSeed("5")).create()) {
			TestServerContext server = world.getServer();
			server.runCommand("gamemode spectator @a");
			if (System.getenv("FATHOMS_LOOK").equals("trench")) {
				trench(context, server);
				return;
			}
			BlockPos top = server.computeOnServer(s -> Arrival.ruin(s.getLevel(Fathoms.OCEAN), BlockPos.ZERO, false).corner());
			BlockPos bottom = server.computeOnServer(s -> Arrival.ruin(s.getLevel(Fathoms.OCEAN), new BlockPos(500, 0, 500), true).corner());
			Vec3 a = Vec3.atCenterOf(top);
			Vec3 b = Vec3.atCenterOf(bottom);
			lantern(context, server, b.add(-9, 2, -10), b.add(0, 1, 0));
			if (System.getenv("FATHOMS_LOOK").equals("lantern")) {
				return;
			}
			picture(context, server, "a-mountain", a.add(-30, 10, -30), a.add(0, -4, 0));
			picture(context, server, "b-ice-from-30-below", new Vec3(a.x - 14, 130, a.z - 14), new Vec3(a.x, 162, a.z));
			picture(context, server, "c-slope", slope(server, 200), null);
			picture(context, server, "d-open-water", slope(server, 420), null);
			picture(context, server, "e-plain", slope(server, 620), null);
			picture(context, server, "f-deep-ruin", b.add(-14, 6, -15), b);
			picture(context, server, "g-deep-room", b.add(-2.4, 0, -4.6), b.add(0.8, 0.5, 0));
		}
	}

	/** How bright the darkest place is, with each lantern and at the game's default and highest brightness. */
	private static void trench(ClientGameTestContext context, TestServerContext server) {
		Vec3 at = slope(server, 960).add(0, -7, 0);
		Vec3 wide = at.add(0, 12, 0);
		server.runCommand("item replace entity @a armor.head with scryhatfathoms:kelp_mask");
		server.runCommand("gamemode creative @a");
		context.runOnClient(client -> client.player.getAbilities().flying = true);
		for (double brightness : new double[] {0.5, 1}) {
			context.runOnClient(client -> client.options.gamma().set(brightness));
			for (String light : new String[] {"minecraft:air", "scryhatfathoms:diving_lantern", "scryhatfathoms:bullseye_lantern"}) {
				server.runCommand("item replace entity @a weapon.offhand with " + light);
				picture(context, server, "trench-" + light.substring(light.indexOf(':') + 1) + "-" + (int) (brightness * 100), at, null);
				picture(context, server, "wide-trench-" + light.substring(light.indexOf(':') + 1) + "-" + (int) (brightness * 100), wide, wide.add(-10, -8, -4));
			}
		}
		server.runCommand("item replace entity @a armor.head with minecraft:air");
		picture(context, server, "trench-bullseye_lantern-100-no-mask", at, null);
		context.runOnClient(client -> client.options.gamma().set(0.5));
	}

	/** Its light moves along and leaves nothing behind, and the one of somebody else shines as well. */
	private static void lantern(ClientGameTestContext context, TestServerContext server, Vec3 at, Vec3 to) {
		server.runCommand("gamemode creative @a");
		server.runCommand("effect give @a minecraft:water_breathing infinite 0 true");
		context.runOnClient(client -> client.player.getAbilities().flying = true);
		picture(context, server, "h-without-lantern", at, to);
		expect(context, 0, at);
		server.runCommand("item replace entity @a weapon.mainhand with scryhatfathoms:diving_lantern");
		context.waitTicks(5);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(10);
		if (!server.computeOnServer(s -> s.getPlayerList().getPlayers().getFirst().getOffhandItem().is(Content.lantern))) {
			throw new AssertionError("Using the lantern doesn't put it in the offhand");
		}
		picture(context, server, "i-lantern", at, to);
		expect(context, 7, at);
		if (context.computeOnClient(client -> client.level.getBrightness(LightLayer.BLOCK, client.player.blockPosition())) < 10) {
			throw new AssertionError("It is dark around the lantern");
		}
		// In the server's world there is only water.
		int real = server.computeOnServer(s -> count(s.getLevel(Fathoms.OCEAN), BlockPos.containing(at)));
		if (real != 0) {
			throw new AssertionError("The light is in the real world");
		}
		spin(context, "a lantern");
		for (int i = 1; i <= 12; i++) {
			server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + at.x + " " + (at.y + i) + " " + at.z);
			context.waitTicks(3);
		}
		server.runCommand("item replace entity @a weapon.mainhand with minecraft:air");
		Vec3 far = openView(server, to);
		picture(context, server, "j-lantern-from-far", far, to);
		server.runCommand("item replace entity @a weapon.offhand with scryhatfathoms:bullseye_lantern");
		picture(context, server, "k-bullseye-from-far", far, to);
		context.runOnClient(client -> {
			BlockHitResult hit = look(client.level, client.player, far, to);
			int there = client.level.getBrightness(LightLayer.BLOCK, hit.getBlockPos().relative(hit.getDirection()));
			int here = client.level.getBrightness(LightLayer.BLOCK, client.player.blockPosition());
			System.out.println("Health of the beam: " + there + " at " + Math.sqrt(hit.getLocation().distanceToSqr(far)) + ", here " + here);
			if (there < 10 || here > 6) {
				throw new AssertionError("The beam isn't where its holder looks");
			}
		});
		spin(context, "bullseye");
		server.runCommand("item replace entity @a weapon.offhand with minecraft:air");
		context.waitTicks(10);
		spin(context, "nothing");
		int left = context.computeOnClient(client -> (int) BlockPos.betweenClosedStream(client.player.blockPosition().offset(-66, -66, -66),
				client.player.blockPosition().offset(66, 66, 66)).filter(pos -> client.level.getBlockState(pos).is(Blocks.LIGHT)).count());
		if (left != 0) {
			throw new AssertionError(left + " lights left behind");
		}
		picture(context, server, "l-nothing-in-hand", at, to);
		expect(context, 0, at);
		context.runOnClient(client -> {
			var other = new RemotePlayer(client.level, new GameProfile(UUID.randomUUID(), "Other"));
			other.setId(1000000);
			other.setPos(at.x, at.y, at.z);
			other.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Content.lantern));
			client.level.addEntity(other);
		});
		context.waitTicks(10);
		expect(context, 7, at);
		context.runOnClient(client -> client.level.removeEntity(1000000, Entity.RemovalReason.DISCARDED));
		context.waitTicks(10);
		expect(context, 0, at);
		server.runCommand("item replace entity @a weapon.offhand with scryhatfathoms:diving_lantern");
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + at.x + " 90 " + at.z);
		context.waitTicks(60);
		if (context.computeOnClient(client -> BlockPos.betweenClosedStream(client.player.blockPosition().offset(-2, -2, -2),
				client.player.blockPosition().offset(2, 3, 2)).map(client.level::getBlockState)
				.noneMatch(state -> state.is(Blocks.LIGHT) && state.getValue(LightBlock.LEVEL) == 15))) {
			throw new AssertionError("A lantern is weak in the Shallows");
		}
		server.runCommand("item replace entity @a weapon.offhand with minecraft:air");
		server.runCommand("gamemode spectator @a");
		System.out.println("Health of the lantern: all good");
	}

	/** The slowest thing for the light: a beam that sweeps around all the time. */
	private static void spin(ClientGameTestContext context, String what) {
		long[] times = new long[80];
		for (int i = 0; i < times.length; i++) {
			int tick = i;
			context.runOnClient(client -> {
				client.player.setYRot(client.player.getYRot() + 9);
				client.player.setPos(client.player.position().add(0.3, 0, 0));
				long start = System.nanoTime();
				client.level.tickEntities();
				client.level.getLightEngine().runLightUpdates();
				times[tick] = System.nanoTime() - start;
			});
			context.waitTick();
		}
		java.util.Arrays.sort(times);
		System.out.println("Health of spinning with " + what + ": " + times[40] / 1e6 + " ms per tick, at worst " + times[79] / 1e6);
	}

	private static BlockHitResult look(Level level, Entity entity, Vec3 from, Vec3 to) {
		Vec3 eyes = from.add(0, 1.62, 0);
		return level.clip(new ClipContext(eyes, eyes.add(to.subtract(eyes).normalize().scale(64)), ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE, entity));
	}

	/** About 30 blocks away, with nothing in between. */
	private static Vec3 openView(TestServerContext server, Vec3 to) {
		return server.computeOnServer(s -> {
			for (int i = 0; i < 64; i++) {
				Vec3 from = to.add(Math.cos(i / 2.5) * 30, 5 + i / 4, Math.sin(i / 2.5) * 30);
				BlockHitResult hit = look(s.getLevel(Fathoms.OCEAN), s.getPlayerList().getPlayers().getFirst(), from, to);
				if (hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceToSqr(to) < 60) {
					return from;
				}
			}
			throw new AssertionError("The ruin can't be seen from anywhere");
		});
	}

	private static void expect(ClientGameTestContext context, int lights, Vec3 around) {
		int found = context.computeOnClient(client -> count(client.level, BlockPos.containing(around)));
		if (lights == 0 ? found != 0 : found < 2 || found > lights) {
			throw new AssertionError(found + " lights instead of " + lights);
		}
	}

	private static int count(Level level, BlockPos around) {
		return (int) BlockPos.betweenClosedStream(around.offset(-9, -9, -9), around.offset(9, 9, 9))
				.filter(pos -> level.getBlockState(pos).is(Blocks.LIGHT)).count();
	}

	/** A bit above a sea floor of this depth. */
	private static Vec3 slope(TestServerContext server, int depth) {
		return server.computeOnServer(s -> {
			ServerLevel level = s.getLevel(Fathoms.OCEAN);
			for (int i = 0; i < 6000; i++) {
				int x = i % 80 * 16 - 640;
				int z = i / 80 * 16 - 640;
				int floor = level.getChunkSource().getGenerator().getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level,
						level.getChunkSource().randomState());
				if (Math.abs(level.getSeaLevel() - floor - depth) < 15) {
					return new Vec3(x, floor + 12, z);
				}
			}
			throw new AssertionError("No floor " + depth + " deep");
		});
	}

	private static void picture(ClientGameTestContext context, TestServerContext server, String name, Vec3 from, Vec3 to) {
		server.runCommand("execute in " + Fathoms.OCEAN.identifier() + " run tp @a " + from.x + " " + from.y + " " + from.z);
		context.waitTicks(40);
		context.runOnClient(client -> client.player.lookAt(EntityAnchorArgument.Anchor.EYES, to == null ? from.add(10, -2, 10) : to));
		context.getInput().pressKey(InputConstants.KEY_F1);
		context.waitTicks(40);
		context.takeScreenshot(TestScreenshotOptions.of(name).withSize(1280, 720));
		context.getInput().pressKey(InputConstants.KEY_F1);
		System.out.println("Health of " + name + " at " + from);
	}
}
