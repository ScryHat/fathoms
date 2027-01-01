package com.scryhat.fathoms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jspecify.annotations.Nullable;

/**
 * The ruin with a portal and an air pocket that divers come out in. It is built when the first of them goes through. Most are on
 * mountains. Some are far down, where a diver can only look out until they have the gear for it.
 */
final class Arrival {
	/** Where the opening of the ring is in the ruin. See ruin() in scripts/generate.py. */
	private static final BlockPos OPENING = new BlockPos(5, 5, 7);
	/** One in this many. */
	private static final int DEEP_CHANCE = 5;
	/** How deep the sea floor may be on mountains: never where there is pressure or cold. */
	private static final int MIN_DEPTH = 100;
	private static final int MAX_DEPTH = 134;
	private static final int DEEPEST = 2000;
	private static final int STEP = 16;
	private static final int SEARCH = 40;
	private static final int DEEP_SEARCH = 12;

	private Arrival() {
	}

	/** Whether the portal at this place in the Overworld leads far down. */
	static boolean isDeep(ServerLevel level, BlockPos near) {
		return RandomSource.create(level.getSeed() ^ near.asLong()).nextInt(DEEP_CHANCE) == 0;
	}

	static @Nullable PortalRing ruin(ServerLevel level, BlockPos near, boolean deep) {
		BlockPos middle = deep ? null : find(level, near, MIN_DEPTH, MAX_DEPTH, SEARCH);
		if (middle == null) {
			deep = true;
			middle = find(level, near, Depths.DEEP, DEEPEST, DEEP_SEARCH);
		}
		if (middle == null) {
			middle = near;
		}
		StructureTemplate template = Versioned.template(level, Fathoms.id(deep ? "ruin/arrival_deep" : "ruin/arrival"));
		Vec3i size = template.getSize();
		BlockPos corner = middle.offset(-size.getX() / 2, 0, -size.getZ() / 2);
		for (int x = corner.getX() >> 4; x <= corner.getX() + size.getX() >> 4; x++) {
			for (int z = corner.getZ() >> 4; z <= corner.getZ() + size.getZ() >> 4; z++) {
				level.getChunk(x, z);
			}
		}
		int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, middle.getX(), middle.getZ());
		corner = corner.atY(Math.clamp(floor - 1, level.getMinY() + 1, level.getSeaLevel() - MIN_DEPTH));
		// Terrain that is in the way of the arches, and then what the ruin stands on.
		for (BlockPos pos : BlockPos.betweenClosed(corner.offset(-1, 1, -1), corner.offset(size.getX(), size.getY(), size.getZ()))) {
			level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
		StructurePlaceSettings settings = new StructurePlaceSettings().setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING)
				.setKnownShape(true);
		template.placeInWorld(level, corner, corner, settings, RandomSource.create(corner.asLong()),
				Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		for (int x = 0; x < size.getX(); x++) {
			for (int z = 0; z < size.getZ(); z++) {
				BlockPos.MutableBlockPos pos = corner.offset(x, -1, z).mutable();
				while (pos.getY() > level.getMinY() && isSoft(level.getBlockState(pos))) {
					level.setBlock(pos, (deep ? Blocks.DEEPSLATE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState(),
							Block.UPDATE_CLIENTS);
					pos.move(Direction.DOWN);
				}
			}
		}
		return PortalRing.around(level, corner.offset(OPENING), Direction.Axis.X);
	}

	private static boolean isSoft(BlockState state) {
		return state.canBeReplaced() || !state.getFluidState().isEmpty();
	}

	/** The nearest place with a good depth, in growing squares. */
	private static @Nullable BlockPos find(ServerLevel level, BlockPos near, int minDepth, int maxDepth, int search) {
		for (int ring = 0; ring <= search; ring++) {
			for (int x = -ring; x <= ring; x++) {
				for (int z = -ring; z <= ring; z++) {
					if (Math.max(Math.abs(x), Math.abs(z)) == ring) {
						BlockPos pos = near.offset(x * STEP, 0, z * STEP);
						int depth = level.getSeaLevel() - floor(level, pos);
						if (depth >= minDepth && depth <= maxDepth && isFlat(level, pos) && level.getWorldBorder().isWithinBounds(pos)) {
							return pos;
						}
					}
				}
			}
		}
		return null;
	}

	/** Whether a ruin here wouldn't hang off a slope. */
	private static boolean isFlat(ServerLevel level, BlockPos pos) {
		int floor = floor(level, pos);
		return BlockPos.betweenClosedStream(pos.offset(-1, 0, -1), pos.offset(1, 0, 1)).filter(near -> near.distManhattan(pos) == 2)
				.allMatch(near -> Math.abs(floor(level, pos.offset((near.getX() - pos.getX()) * 5, 0, (near.getZ() - pos.getZ()) * 5)) - floor) <= 3);
	}

	/** From the shape of the terrain, without making the chunk. */
	private static int floor(ServerLevel level, BlockPos pos) {
		RandomState random = level.getChunkSource().randomState();
		return level.getChunkSource().getGenerator().getFirstFreeHeight(pos.getX(), pos.getZ(), Heightmap.Types.OCEAN_FLOOR_WG, level, random);
	}
}
