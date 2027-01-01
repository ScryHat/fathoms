package com.scryhat.fathoms;

import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FathomsGameTests {
	private static ServerLevel ocean(GameTestHelper helper) {
		ServerLevel ocean = helper.getLevel().getServer().getLevel(Fathoms.OCEAN);
		helper.assertTrue(ocean != null, "There is no ocean");
		return ocean;
	}

	/** About half of the ocean is Shallows, and the biomes fit the depth of the sea floor. */
	@GameTest
	public void floorHasMountainsAndTrenches(GameTestHelper helper) {
		ServerLevel ocean = ocean(helper);
		var generator = ocean.getChunkSource().getGenerator();
		Map<Integer, Integer> depths = new TreeMap<>();
		int mountains = 0;
		int trenches = 0;
		int all = 0;
		for (int x = -4000; x < 4000; x += 250) {
			for (int z = -4000; z < 4000; z += 250) {
				int depth = ocean.getSeaLevel()
						- generator.getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, ocean, ocean.getChunkSource().randomState());
				depths.merge(depth / 50 * 50, 1, Integer::sum);
				all++;
				mountains += depth < Depths.SHALLOWS ? 1 : 0;
				trenches += depth > 800 ? 1 : 0;
				helper.assertTrue(depth >= 100 && depth < 1045, "The sea floor is " + depth + " deep at " + x + " " + z);
			}
		}
		System.out.println("Depths: " + depths + ", mountains " + mountains + ", trenches " + trenches + " of " + all);
		helper.assertTrue(mountains > all / 12 && mountains < all / 2, "Mountains: " + mountains + " of " + all);
		helper.assertTrue(trenches > all / 50, "Trenches: " + trenches + " of " + all);
		helper.succeed();
	}

	/** Some portals come out far down, and there as well with air, a fire and a way back. */
	@GameTest(maxTicks = 400)
	public void deepArrival(GameTestHelper helper) {
		ServerLevel ocean = ocean(helper);
		PortalRing ring = Arrival.ruin(ocean, new BlockPos(-9000, 0, 9000), true);
		helper.assertTrue(ring != null && ring.isLit(ocean), "No portal far down");
		BlockPos at = ring.corner();
		int depth = ocean.getSeaLevel() - at.getY();
		System.out.println("Arrives at " + at + " when deep");
		helper.assertTrue(depth > Depths.DEEP - 20, "Only " + depth + " deep");
		helper.assertTrue(BlockPos.betweenClosedStream(at.offset(-6, -1, -8), at.offset(6, 3, 2)).anyMatch(pos -> ocean.getBlockState(pos).is(Blocks.CAMPFIRE)),
				"No fire");
		helper.runAfterDelay(100, () -> {
			helper.assertTrue(ocean.getBlockState(at.north()).isAir(), "The air pocket is flooded");
			helper.succeed();
		});
	}

	/** Sea pickles light the Twilight, fewer of them toward its end, and nothing further down. */
	@GameTest(maxTicks = 1200)
	public void deepIsDark(GameTestHelper helper) {
		ServerLevel ocean = ocean(helper);
		int high = pickles(ocean, Depths.SHALLOWS + 10, 210);
		int low = pickles(ocean, 230, Depths.DEEP - 10);
		int deep = pickles(ocean, Depths.DEEP + 10, 1000);
		System.out.println("Depths: pickles " + high + ", " + low + ", " + deep);
		helper.assertTrue(high > low && deep == 0, "Sea pickles from high to deep: " + high + ", " + low + ", " + deep);
		helper.succeed();
	}

	/** How many there are between these depths, in 60 chunks with such a floor. */
	private static int pickles(ServerLevel ocean, int from, int to) {
		int chunks = 0;
		int pickles = 0;
		for (int i = 0; i < 20000 && chunks < 60; i++) {
			int x = 3000 + i % 140 * 16;
			int z = 3000 + i / 140 * 16;
			int depth = ocean.getSeaLevel() - ocean.getChunkSource().getGenerator().getFirstFreeHeight(x + 8, z + 8,
					Heightmap.Types.OCEAN_FLOOR_WG, ocean, ocean.getChunkSource().randomState());
			if (depth < from || depth > to) {
				continue;
			}
			chunks++;
			ocean.getChunk(x >> 4, z >> 4);
			for (BlockPos pos : BlockPos.betweenClosed(x, ocean.getSeaLevel() - to, z, x + 15, ocean.getSeaLevel() - from, z + 15)) {
				if (ocean.getBlockState(pos).is(Blocks.SEA_PICKLE)) {
					pickles++;
				}
			}
		}
		return pickles;
	}

	/** No air or moving water in the open sea, so no odd walls of water. */
	@GameTest(maxTicks = 1200)
	public void seaIsFull(GameTestHelper helper) {
		ServerLevel ocean = ocean(helper);
		Map<String, Integer> odd = new TreeMap<>();
		String first = "";
		for (int chunkX = 200; chunkX < 206; chunkX++) {
			for (int chunkZ = 200; chunkZ < 206; chunkZ++) {
				ocean.getChunk(chunkX, chunkZ);
				for (BlockPos pos : BlockPos.betweenClosed(chunkX * 16, ocean.getMinY(), chunkZ * 16, chunkX * 16 + 15, ocean.getSeaLevel() - 1, chunkZ * 16 + 15)) {
					var state = ocean.getBlockState(pos);
					if (state.isAir() || state.is(Blocks.LAVA) || !state.getFluidState().isEmpty() && !state.getFluidState().isSource()) {
						odd.merge(state.toString() + " y " + pos.getY() / 10 * 10, 1, Integer::sum);
						first = first.isEmpty() ? pos.toShortString() : first;
					}
				}
				for (BlockPos pos : BlockPos.betweenClosed(chunkX * 16, ocean.getSeaLevel(), chunkZ * 16, chunkX * 16 + 15, ocean.getSeaLevel(), chunkZ * 16 + 15)) {
					helper.assertTrue(ocean.getBlockState(pos).is(Content.ceiling), "No ice at " + pos);
				}
			}
		}
		System.out.println("Ruin at odd: " + odd + " first " + first);
		helper.assertTrue(odd.isEmpty(), "Not full of water at " + first + ": " + odd);
		helper.succeed();
	}

	private static InteractionResult useHeart(ServerPlayer player, BlockPos frame) {
		return player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(frame), Direction.UP, frame, false)));
	}

	@GameTest(maxTicks = 400)
	public void portalGoesThereAndBack(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos corner = helper.absolutePos(new BlockPos(3, 2, 3));
		for (int x = -1; x <= 2; x++) {
			for (int y = -1; y <= 3; y++) {
				if ((x == -1 || x == 2) != (y == -1 || y == 3)) {
					level.setBlockAndUpdate(corner.offset(x, y, 0), Blocks.PRISMARINE_BRICKS.defaultBlockState());
				}
			}
		}
		ServerPlayer player = FakePlayer.get(level);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.HEART_OF_THE_SEA, 2));
		level.setBlockAndUpdate(corner.offset(2, 1, 0), Blocks.AIR.defaultBlockState());
		useHeart(player, corner.below());
		helper.assertFalse(level.getBlockState(corner).is(Content.portal), "A ring with a gap was lit");
		level.setBlockAndUpdate(corner.offset(2, 1, 0), Blocks.DARK_PRISMARINE.defaultBlockState());
		useHeart(player, corner.below());
		helper.assertTrue(level.getBlockState(corner.offset(1, 2, 0)).is(Content.portal), "The ring isn't lit");
		helper.assertTrue(player.getMainHandItem().getCount() == 1, "The heart wasn't used up");

		ServerLevel ocean = ocean(helper);
		TeleportTransition there = Portals.destination(level, player, corner);
		helper.assertTrue(there != null && there.newLevel() == ocean, "The portal doesn't lead to the ocean");
		BlockPos arrival = BlockPos.containing(there.position());
		System.out.println("Arrives at " + arrival);
		helper.assertTrue(ocean.getBlockState(arrival).is(Content.portal), "No portal where players arrive");
		helper.assertTrue(ocean.getBlockState(arrival.north()).isAir() && ocean.getBlockState(arrival.north().above()).isAir(),
				"No air where players arrive");
		int depth = ocean.getSeaLevel() - arrival.getY();
		helper.assertTrue(depth > 80 && depth < Depths.SHALLOWS, "Players arrive " + depth + " deep");
		TeleportTransition back = Portals.destination(ocean, player, arrival);
		helper.assertTrue(back != null && back.newLevel() == level && BlockPos.containing(back.position()).closerThan(corner, 3),
				"The way back leads elsewhere");
		helper.assertTrue(Portals.destination(level, player, corner).position().equals(there.position()), "The second trip leads elsewhere");

		// The air stays in, also after the water around it moved.
		helper.runAfterDelay(200, () -> {
			helper.assertTrue(ocean.getBlockState(arrival.north()).isAir(), "The air pocket is flooded");
			level.setBlockAndUpdate(corner.below(), Blocks.AIR.defaultBlockState());
			helper.assertFalse(level.getBlockState(corner.above(2)).is(Content.portal), "A broken ring stays lit");
			helper.succeed();
		});
	}
}
