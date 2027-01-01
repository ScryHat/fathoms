package com.scryhat.fathoms;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Remembers every lit ring and which one it leads to, and makes the one on the other side when there is none yet. */
public final class Portals extends SavedData {
	/** A portal without a known other side leads to the nearest one within this many blocks. */
	private static final int NEAR = 128;

	private record Link(GlobalPos from, Optional<GlobalPos> to) {
		static final Codec<Link> CODEC = RecordCodecBuilder.create(link -> link.group(
				GlobalPos.CODEC.fieldOf("from").forGetter(Link::from),
				GlobalPos.CODEC.optionalFieldOf("to").forGetter(Link::to)).apply(link, Link::new));
	}

	private static final SavedDataType<Portals> TYPE = new SavedDataType<>(Fathoms.id("portals"), () -> new Portals(List.of()),
			Link.CODEC.listOf().xmap(Portals::new, portals -> portals.links), DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	private final List<Link> links;

	private Portals(List<Link> links) {
		this.links = new ArrayList<>(links);
	}

	private static Portals of(ServerLevel level) {
		return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
	}

	private void put(GlobalPos from, Optional<GlobalPos> to) {
		links.removeIf(link -> link.from.equals(from));
		links.add(new Link(from, to));
		setDirty();
	}

	/** For the mixin: a Heart of the Sea used on a ring. */
	public static @Nullable InteractionResult useHeart(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		if (!context.getItemInHand().is(Items.HEART_OF_THE_SEA) || !level.getBlockState(pos).is(PortalRing.FRAME)) {
			return null;
		}
		PortalRing ring = PortalRing.withFrame(level, pos);
		Player player = context.getPlayer();
		String problem = !level.dimension().equals(Level.OVERWORLD) && !Depths.isOcean(level) ? "wrong_place"
				: ring == null ? "broken" : null;
		if (problem == null && ring.isLit(level)) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			if (problem != null) {
				if (player != null) {
					player.sendOverlayMessage(Component.translatable("message.scryhatfathoms.ring." + problem));
				}
			} else {
				ring.light(server);
				of(server).put(GlobalPos.of(server.dimension(), ring.corner()), Optional.empty());
				server.playSound(null, pos, SoundEvents.CONDUIT_ACTIVATE, SoundSource.BLOCKS, 1.5F, 0.8F);
				context.getItemInHand().consume(1, player);
			}
		}
		return problem == null ? InteractionResult.SUCCESS : InteractionResult.FAIL;
	}

	static @Nullable TeleportTransition destination(ServerLevel level, Entity entity, BlockPos entry) {
		ServerLevel other = level.getServer().getLevel(Depths.isOcean(level) ? Level.OVERWORLD : Fathoms.OCEAN);
		BlockState state = level.getBlockState(entry);
		PortalRing ring = state.is(Content.portal) ? PortalRing.around(level, entry, state.getValue(PortalBlock.AXIS)) : null;
		if (other == null || ring == null) {
			return null;
		}
		GlobalPos here = GlobalPos.of(level.dimension(), ring.corner());
		Portals portals = of(level);
		PortalRing exit = portals.linked(here, other);
		if (exit == null) {
			exit = portals.nearest(other, ring.corner());
		}
		if (exit == null) {
			BlockPos near = other.getWorldBorder().clampToBounds(ring.corner());
			exit = Depths.isOcean(other) ? Arrival.ruin(other, near, portals.isKnown(other) && Arrival.isDeep(other, near)) : plainRing(other, near);
			if (exit == null) {
				return null;
			}
			portals.put(GlobalPos.of(other.dimension(), exit.corner()), Optional.of(here));
		}
		portals.put(here, Optional.of(GlobalPos.of(other.dimension(), exit.corner())));
		BlockPos ticket = exit.corner();
		return new TeleportTransition(other, exit.standing(), Vec3.ZERO, 0, 0, Relative.ROTATION,
				TeleportTransition.PLAY_PORTAL_SOUND.then(traveler -> traveler.placePortalTicket(ticket)));
	}

	/** Whether anyone came to this world before. The first trip always ends where divers can look around. */
	private boolean isKnown(ServerLevel level) {
		return links.stream().anyMatch(link -> link.from.dimension().equals(level.dimension()));
	}

	private @Nullable PortalRing linked(GlobalPos here, ServerLevel other) {
		for (Link link : links) {
			if (link.from.equals(here) && link.to.isPresent() && link.to.get().dimension().equals(other.dimension())) {
				return lit(other, link.to.get().pos());
			}
		}
		return null;
	}

	private @Nullable PortalRing nearest(ServerLevel level, BlockPos to) {
		List<BlockPos> near = links.stream().map(Link::from).filter(pos -> pos.dimension().equals(level.dimension())).map(GlobalPos::pos)
				.filter(pos -> distance(pos, to) <= NEAR).sorted((a, b) -> Double.compare(distance(a, to), distance(b, to))).toList();
		for (BlockPos pos : near) {
			PortalRing ring = lit(level, pos);
			if (ring != null) {
				return ring;
			}
			// It was broken since.
			links.removeIf(link -> link.from.equals(GlobalPos.of(level.dimension(), pos)));
			setDirty();
		}
		return null;
	}

	/** The two worlds have their sea floors at different heights, so that isn't part of it. */
	private static double distance(BlockPos a, BlockPos b) {
		return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
	}

	private static @Nullable PortalRing lit(ServerLevel level, BlockPos corner) {
		BlockState state = level.getBlockState(corner);
		return state.is(Content.portal) ? PortalRing.around(level, corner, state.getValue(PortalBlock.AXIS)) : null;
	}

	/** In the Overworld, for those who come from a portal that was made in the ocean. */
	private static PortalRing plainRing(ServerLevel level, BlockPos near) {
		level.getChunk(near);
		int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, near.getX(), near.getZ());
		BlockPos corner = near.atY(Math.clamp(floor, level.getMinY() + 2, level.getMaxY() - 5));
		for (int x = -1; x <= 2; x++) {
			for (int y = -1; y <= 3; y++) {
				for (int z = -1; z <= 1; z++) {
					BlockPos pos = corner.offset(x, y, z);
					boolean opening = x >= 0 && x <= 1 && y >= 0 && y <= 2;
					if (z == 0 && !opening || y == -1) {
						level.setBlockAndUpdate(pos, Blocks.PRISMARINE_BRICKS.defaultBlockState());
					} else if (!level.getBlockState(pos).canBeReplaced() || !opening && z == 0) {
						boolean sea = pos.getY() < level.getSeaLevel() && floor < level.getSeaLevel();
						level.setBlockAndUpdate(pos, (sea ? Blocks.WATER : Blocks.AIR).defaultBlockState());
					}
				}
			}
		}
		PortalRing ring = new PortalRing(Direction.Axis.X, corner, 2, 3);
		ring.light(level);
		return ring;
	}
}
