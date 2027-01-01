package com.scryhat.fathoms;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Only pictures of the ocean, from the ice to the trenches. Runs alone with the environment variable FATHOMS_LOOK. */
public class FathomsLookTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (System.getenv("FATHOMS_LOOK") == null) {
			return;
		}
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).create()) {
			TestServerContext server = world.getServer();
			server.runCommand("gamemode spectator @a");
			BlockPos top = server.computeOnServer(s -> Arrival.ruin(s.getLevel(Fathoms.OCEAN), BlockPos.ZERO, false).corner());
			BlockPos bottom = server.computeOnServer(s -> Arrival.ruin(s.getLevel(Fathoms.OCEAN), new BlockPos(500, 0, 500), true).corner());
			Vec3 a = Vec3.atCenterOf(top);
			Vec3 b = Vec3.atCenterOf(bottom);
			picture(context, server, "a-mountain", a.add(-30, 10, -30), a.add(0, -4, 0));
			picture(context, server, "b-ice-from-30-below", new Vec3(a.x - 14, 130, a.z - 14), new Vec3(a.x, 162, a.z));
			picture(context, server, "c-slope", slope(server, 200), null);
			picture(context, server, "d-open-water", slope(server, 420), null);
			picture(context, server, "e-plain", slope(server, 620), null);
			picture(context, server, "f-deep-ruin", b.add(-14, 6, -15), b);
			picture(context, server, "g-deep-room", b.add(-2.4, 0, -4.6), b.add(0.8, 0.5, 0));
		}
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
		context.waitTicks(60);
		context.runOnClient(client -> client.player.lookAt(EntityAnchorArgument.Anchor.EYES, to == null ? from.add(10, -2, 10) : to));
		context.getInput().pressKey(InputConstants.KEY_F1);
		context.waitTicks(40);
		context.takeScreenshot(TestScreenshotOptions.of(name).withSize(1280, 720));
		context.getInput().pressKey(InputConstants.KEY_F1);
		System.out.println("Health of " + name + " at " + from);
	}
}
