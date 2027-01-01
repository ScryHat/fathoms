package com.scryhat.fathoms;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The light of the lanterns that players hold. Every client puts the game's invisible light blocks where a player's lantern shines,
 * and only in its own copy of the world. The server and the saved world never know, so nothing can stay behind.
 */
public final class LanternLight {
	/** A light block alone is bright for only a few blocks. A Diving Lantern has more of them this far out, unless a wall is closer. */
	private static final int AROUND = 7;
	/** How far a Bullseye Lantern reaches, at most. */
	public static final int BEAM = 64;
	/** How much further its holder sees in the water. Without its light, there is only more darkness to see there. */
	public static final float BEAM_SIGHT = 2;
	private static final int BRIGHT = 15;
	/** A Bullseye Lantern leaves the water around its holder dim. */
	private static final int DIM = 6;
	/** What is left of all that at the very bottom, where the water swallows most of the light. */
	private static final int DEEP_BRIGHT = 9;
	private static final int DEEP_AROUND = 2;
	private static final int DEEP_BEAM = 32;
	private static final int DEEP_BEAM_BRIGHT = 10;
	private static final int DEEP_DIM = 3;
	private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	/** How far off a light may get, squared, before it moves. Each move makes the game work out the light again. */
	private static final int NEAR = 2;

	private final Map<Source, BlockPos> lights = new HashMap<>();
	private Map<BlockPos, Integer> lit = Map.of();

	/** What someone's light comes from: where they are, the beam, or a direction around them. */
	private record Source(UUID player, Object what) {
	}

	/** For the client, every tick. */
	public void tick(Level level) {
		Map<Source, BlockPos> before = new HashMap<>(lights);
		Map<BlockPos, Integer> now = new HashMap<>();
		lights.clear();
		for (Player player : level.players()) {
			if (!player.isAlive() || player.isSpectator()) {
				continue;
			}
			float left = Depths.isDiving(player) ? Depths.lanternLight(Depths.depth(player)) : 1;
			boolean lantern = isHolding(player, Content.lantern);
			boolean bullseye = isHolding(player, Content.bullseye);
			BlockPos eyes = player.blockPosition().atY(Mth.floor(player.getEyeY()));
			if (lantern || bullseye) {
				light(level, new Source(player.getUUID(), "here"), eyes, lantern ? fade(BRIGHT, DEEP_BRIGHT, left) : fade(DIM, DEEP_DIM, left), before, now);
			}
			if (lantern) {
				for (Direction direction : Direction.values()) {
					BlockPos at = target(level, player, Vec3.atLowerCornerOf(direction.getUnitVec3i()), fade(AROUND, DEEP_AROUND, left));
					// Right next to them it is bright already.
					if (at.distManhattan(eyes) > 2) {
						light(level, new Source(player.getUUID(), direction), at, fade(BRIGHT, DEEP_BRIGHT, left), before, now);
					}
				}
			}
			if (bullseye) {
				light(level, new Source(player.getUUID(), "beam"), target(level, player, player.getViewVector(1), fade(BEAM, DEEP_BEAM, left)),
						fade(BRIGHT, DEEP_BEAM_BRIGHT, left), before, now);
			}
		}
		// The new light comes first, so that it never goes dark in between.
		now.forEach((pos, brightness) -> {
			BlockState state = level.getBlockState(pos);
			boolean water = state.is(Blocks.LIGHT) ? state.getValue(LightBlock.WATERLOGGED) : state.is(Blocks.WATER);
			BlockState light = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.WATERLOGGED, water).setValue(LightBlock.LEVEL, brightness);
			if (state != light) {
				level.setBlock(pos, light, FLAGS);
			}
		});
		for (BlockPos pos : lit.keySet()) {
			BlockState state = level.getBlockState(pos);
			// Otherwise the server has sent something else since.
			if (!now.containsKey(pos) && state.is(Blocks.LIGHT)) {
				level.setBlock(pos, (state.getValue(LightBlock.WATERLOGGED) ? Blocks.WATER : Blocks.AIR).defaultBlockState(), FLAGS);
			}
		}
		lit = now;
	}

	private static int fade(int full, int deep, float left) {
		return Math.round(Mth.lerp(left, deep, full));
	}

	public static boolean isHolding(Player player, Item item) {
		return player.getOffhandItem().is(item) || player.getMainHandItem().is(item);
	}

	private void light(Level level, Source source, BlockPos at, int brightness, Map<Source, BlockPos> before, Map<BlockPos, Integer> now) {
		BlockPos pos = place(level, at, before.get(source));
		if (pos != null) {
			lights.put(source, pos);
			now.merge(pos, brightness, Math::max);
		}
	}

	/** In front of what is there, or as far as the light goes. */
	private static BlockPos target(Level level, Player player, Vec3 direction, int reach) {
		Vec3 from = player.getEyePosition();
		Vec3 to = from.add(direction.scale(reach));
		BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		return hit.getType() == HitResult.Type.MISS ? BlockPos.containing(to) : hit.getBlockPos().relative(hit.getDirection());
	}

	private @Nullable BlockPos place(Level level, BlockPos at, @Nullable BlockPos before) {
		if (before != null && before.distSqr(at) <= NEAR && level.getBlockState(before).is(Blocks.LIGHT)) {
			return before;
		}
		return BlockPos.betweenClosedStream(at.offset(-1, -1, -1), at.offset(1, 1, 1)).map(BlockPos::immutable)
				.filter(pos -> isFree(level, pos)).min(Comparator.comparingDouble(pos -> pos.distSqr(at))).orElse(null);
	}

	/** Plants and light blocks of the world itself stay as they are. */
	private boolean isFree(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return level.isLoaded(pos) && level.isInWorldBounds(pos) && (state.isAir() || state.is(Blocks.WATER) && state.getFluidState().isSource()
				|| state.is(Blocks.LIGHT) && lit.containsKey(pos));
	}
}
