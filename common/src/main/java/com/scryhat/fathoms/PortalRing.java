package com.scryhat.fathoms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The opening of a whole portal ring: its lowest corner, and how wide and high it is. Rings are as big as Nether portals. */
record PortalRing(Direction.Axis axis, BlockPos corner, int width, int height) {
	static final TagKey<Block> FRAME = TagKey.create(Registries.BLOCK, Fathoms.id("portal_frame"));
	private static final int MIN_WIDTH = 2;
	private static final int MIN_HEIGHT = 3;
	private static final int MAX = 21;

	/** The ring that this block is inside of, or null if it isn't in one or the ring has gaps. Corners don't matter. */
	static @Nullable PortalRing around(BlockGetter level, BlockPos inside, Direction.Axis axis) {
		Direction right = right(axis);
		BlockPos corner = edge(level, inside, Direction.DOWN);
		corner = corner == null ? null : edge(level, corner, right.getOpposite());
		if (corner == null) {
			return null;
		}
		int width = length(level, corner, right);
		int height = length(level, corner, Direction.UP);
		if (width < MIN_WIDTH || height < MIN_HEIGHT) {
			return null;
		}
		PortalRing ring = new PortalRing(axis, corner, width, height);
		for (int x = -1; x <= width; x++) {
			for (int y = -1; y <= height; y++) {
				boolean side = x == -1 || x == width;
				boolean end = y == -1 || y == height;
				BlockState state = level.getBlockState(corner.relative(right, x).above(y));
				if (!(side && end) && !(side || end ? state.is(FRAME) : isOpen(state))) {
					return null;
				}
			}
		}
		return ring;
	}

	/** The ring that has this block in its frame, or null. */
	static @Nullable PortalRing withFrame(BlockGetter level, BlockPos frame) {
		for (Direction.Axis axis : new Direction.Axis[] {Direction.Axis.X, Direction.Axis.Z}) {
			for (Direction side : new Direction[] {Direction.UP, Direction.DOWN, right(axis), right(axis).getOpposite()}) {
				PortalRing ring = isOpen(level.getBlockState(frame.relative(side))) ? around(level, frame.relative(side), axis) : null;
				if (ring != null) {
					return ring;
				}
			}
		}
		return null;
	}

	private static Direction right(Direction.Axis axis) {
		return axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
	}

	private static boolean isOpen(BlockState state) {
		return state.isAir() || state.is(Content.portal) || state.canBeReplaced();
	}

	/** The last open block in a direction, before the frame. */
	private static @Nullable BlockPos edge(BlockGetter level, BlockPos from, Direction direction) {
		for (int i = 0; i < MAX; i++) {
			BlockState next = level.getBlockState(from.relative(direction));
			if (next.is(FRAME)) {
				return from;
			}
			if (!isOpen(next)) {
				return null;
			}
			from = from.relative(direction);
		}
		return null;
	}

	private static int length(BlockGetter level, BlockPos from, Direction direction) {
		BlockPos edge = edge(level, from, direction);
		return edge == null ? 0 : edge.distManhattan(from) + 1;
	}

	void light(LevelAccessor level) {
		for (BlockPos pos : BlockPos.betweenClosed(corner, corner.relative(right(axis), width - 1).above(height - 1))) {
			boolean water = level.getFluidState(pos).isSourceOfType(Fluids.WATER);
			level.setBlock(pos, Content.portal.defaultBlockState().setValue(PortalBlock.AXIS, axis)
					.setValue(PortalBlock.WATERLOGGED, water), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
	}

	boolean isLit(BlockGetter level) {
		return level.getBlockState(corner).is(Content.portal);
	}

	/** Where to stand in it. */
	Vec3 standing() {
		Vec3 middle = Vec3.atBottomCenterOf(corner);
		double right = (width - 1) / 2.0;
		return axis == Direction.Axis.X ? middle.add(right, 0, 0) : middle.add(0, 0, right);
	}
}
