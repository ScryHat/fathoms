package com.scryhat.fathoms;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.phys.Vec3;

/** Pictures of the gear, worn. Runs alone with FATHOMS_LOOK=gear. */
public final class GearLookTest implements FabricClientGameTest {
	private static final List<String> METALS = List.of("copper", "iron", "diamond", "netherite");

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!"gear".equals(System.getenv("FATHOMS_LOOK"))) {
			return;
		}
		try (var world = context.worldBuilder().setUseConsistentSettings(true).create()) {
			TestServerContext server = world.getServer();
			context.runOnClient(client -> {
				client.options.fov().set(40);
				client.options.gamma().set(0.6);
			});
			server.runCommand("gamemode spectator @a");
			server.runCommand("gamerule minecraft:advance_time false");
			server.runCommand("time set noon");
			server.runCommand("fill -14 99 -14 14 99 14 minecraft:smooth_stone");
			for (int i = 0; i < METALS.size(); i++) {
				String metal = METALS.get(i);
				wearer(server, 3.3 - i * 2.2, 0, 0, metal, "scryhatfathoms:" + metal + "_diving_", "helmet", "suit", "leggings", "boots");
			}
			picture(context, server, "suits-front", new Vec3(0, 101.5, 7.6), new Vec3(0, 101, 0));
			picture(context, server, "suits-back", new Vec3(0, 101.8, -7.6), new Vec3(0, 101, 0));
			picture(context, server, "suit-copper-front", new Vec3(4.5, 101.6, 3.2), new Vec3(3.3, 101, 0));
			picture(context, server, "suit-copper-side", new Vec3(6.7, 101.3, 0), new Vec3(3.3, 101, 0));
			picture(context, server, "suit-copper-back", new Vec3(4.6, 101.8, -3.2), new Vec3(3.3, 101, 0));
			server.runCommand("kill @e[type=minecraft:mannequin]");
			context.waitTicks(60);
			for (int i = 0; i < 3; i++) {
				wearer(server, 2 - i * 2, 0, i * 90 + 20, "kelp", "scryhatfathoms:kelp_", "mask", "suit", "leggings", "flippers");
			}
			picture(context, server, "kelp", new Vec3(0, 101.5, 5.4), new Vec3(0, 100.9, 0));
		}
	}

	private static void wearer(TestServerContext server, double x, double z, int yaw, String tag, String set, String head, String chest, String legs,
			String feet) {
		server.runCommand("summon minecraft:mannequin " + x + " 100 " + z + " {Rotation:[" + yaw + "f,0f],hide_description:true,immovable:true,equipment:{head:{id:\""
				+ set + head + "\"},chest:{id:\"" + set + chest + "\"},legs:{id:\"" + set + legs + "\"},feet:{id:\"" + set + feet + "\"}}}");
	}

	private static void picture(ClientGameTestContext context, TestServerContext server, String name, Vec3 from, Vec3 to) {
		server.runCommand("tp @a " + from.x + " " + (from.y - 1.62) + " " + from.z);
		context.waitTicks(10);
		context.runOnClient(client -> client.player.lookAt(EntityAnchorArgument.Anchor.EYES, to));
		context.getInput().pressKey(InputConstants.KEY_F1);
		context.waitTicks(20);
		context.takeScreenshot(TestScreenshotOptions.of(name).withSize(1600, 900));
		context.getInput().pressKey(InputConstants.KEY_F1);
		context.waitTicks(2);
	}
}
