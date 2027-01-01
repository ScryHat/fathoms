package com.scryhat.fathoms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What the deep does to a player. Pressure starts as soon as they are too deep for their gear, and is over as soon as they
 * aren't. Cold builds up over time, and needs warmth to go away.
 */
public final class Dive {
	/** For {@code ServerPlayer}, each of which has one. */
	public interface Diver {
		Dive scryhatfathoms$dive();
	}

	private static final ResourceKey<DamageType> PRESSURE = ResourceKey.create(Registries.DAMAGE_TYPE, Fathoms.id("pressure"));
	private static final ResourceKey<DamageType> COLD = ResourceKey.create(Registries.DAMAGE_TYPE, Fathoms.id("cold"));

	/** Ticks of warning before pressure hurts. */
	public static final int WARNING = 100;
	private static final int PRESSURE_EVERY = 20;
	/** Every this many blocks too deep, pressure hurts for half a heart more. */
	private static final int PRESSURE_STEP = 20;

	/** Every this many blocks further down, it is as much colder again: twice as cold at 220 deep, three times at 300. */
	private static final double COLDER_EVERY = 80;
	/** And in the Deep and below, where it would be too much otherwise. */
	private static final double DEEP_COLDER_EVERY = 233;
	/** As cold as it gets in a metal suit that burns coal. */
	private static final float CHILLY = 0.5F;
	private static final int COLD_EVERY = 40;
	/** Ticks to warm up fully at a fire, and by itself where it isn't cold. */
	private static final int WARM_AFTER = 100;
	private static final int FADES_AFTER = 1200;
	/** How near a fire has to be. */
	private static final int WARMTH_RADIUS = 3;
	/** The game's own frost on the screen shows how cold a player is. At 140 the game would do damage of its own. */
	private static final int MOST_FROST = 138;

	private float cold;
	private int tooDeepFor;
	private int coldFor;
	private boolean warm;
	private boolean toldOfCold;
	private final SuitWear suit = new SuitWear();

	public SuitWear suit() {
		return suit;
	}

	/** From 0 to 1. */
	public float cold() {
		return cold;
	}

	public void setCold(float cold) {
		this.cold = Math.clamp(cold, 0, 1);
	}

	public void tick(ServerPlayer player) {
		SuitWear.weigh(player);
		// The air in a tank goes with the suit.
		if (player.getAirSupply() > player.getMaxAirSupply()) {
			player.setAirSupply(player.getMaxAirSupply());
		}
		if (Depths.isImmune(player) || !player.isAlive()) {
			cold = 0;
			tooDeepFor = 0;
			return;
		}
		suit.tick(player);
		pressure(player);
		cold(player);
	}

	private void pressure(ServerPlayer player) {
		double tooDeep = Depths.tooDeep(player);
		if (tooDeep <= 0) {
			tooDeepFor = 0;
			return;
		}
		if (DivingSuit.wornBy(player) != null) {
			// It is flooded, so the whole pressure comes at once.
			if (tooDeepFor < WARNING) {
				tooDeepFor = WARNING;
			}
		} else if (tooDeepFor % 40 == 0) {
			player.sendOverlayMessage(Component.translatable("message.scryhatfathoms.pressure", (int) Depths.depth(player),
					Depths.limit(player)));
			player.level().playSound(null, player.blockPosition(), SoundEvents.CREAKING_AMBIENT, SoundSource.PLAYERS, 0.8F, 0.6F);
		}
		tooDeepFor++;
		if (tooDeepFor >= WARNING && (tooDeepFor - WARNING) % PRESSURE_EVERY == 0) {
			player.hurtServer(player.level(), source(player.level(), PRESSURE), 1 + (int) (tooDeep / PRESSURE_STEP));
		}
	}

	private void cold(ServerPlayer player) {
		boolean deep = Depths.isOcean(player.level()) && Depths.depth(player) > Depths.SHALLOWS;
		boolean carried = deep && Currents.isIn(player);
		// A warm current keeps the cold from building, but only a fire takes it away.
		if (deep && !carried && Depths.isDiving(player)) {
			DivingSuit metal = DivingSuit.holding(player);
			float warmth = metal != null ? DivingSuit.WARMTH : DivingPiece.warmth(player);
			float colder = cold + coldness(Depths.depth(player)) * (1 - warmth) / Setting.WATER_COLD.ticks();
			// While a suit burns coal, it only gets chilly in there.
			cold = metal != null && suit.burn(player, metal) ? Math.max(cold, Math.min(colder, CHILLY)) : colder;
		} else if (cold > 0) {
			if (player.tickCount % 10 == 0) {
				warm = !player.isInWater() && isWarm(player.level(), player.blockPosition());
			}
			if (warm) {
				cold -= 1F / WARM_AFTER;
			} else if (!deep) {
				cold -= 1F / FADES_AFTER;
			}
		}
		setCold(cold);
		if (cold == 0) {
			toldOfCold = false;
			coldFor = 0;
			return;
		}
		if (cold > 0.5F && !toldOfCold) {
			toldOfCold = true;
			player.sendOverlayMessage(Component.translatable("message.scryhatfathoms.cold"));
		}
		if (cold == 1) {
			if (coldFor++ % COLD_EVERY == 0) {
				player.hurtServer(player.level(), source(player.level(), COLD), 1);
			}
		} else {
			coldFor = 0;
		}
		player.setTicksFrozen(Math.max(player.getTicksFrozen(), Math.round(cold * MOST_FROST)));
	}

	/** How cold the water is, compared with where the cold starts. */
	static float coldness(double depth) {
		return (float) (1 + (Math.min(depth, Depths.DEEP) - Depths.SHALLOWS) / COLDER_EVERY + Math.max(0, depth - Depths.DEEP) / DEEP_COLDER_EVERY);
	}

	private static boolean isWarm(ServerLevel level, BlockPos around) {
		for (BlockPos pos : BlockPos.betweenClosed(around.offset(-WARMTH_RADIUS, -2, -WARMTH_RADIUS),
				around.offset(WARMTH_RADIUS, 2, WARMTH_RADIUS))) {
			BlockState state = level.getBlockState(pos);
			if (state.is(Blocks.MAGMA_BLOCK) || state.is(BlockTags.FIRE) || state.getFluidState().is(FluidTags.LAVA)
					|| state.is(Blocks.LAVA_CAULDRON) || CampfireBlock.isLitCampfire(state)) {
				return true;
			}
		}
		return false;
	}

	private static DamageSource source(ServerLevel level, ResourceKey<DamageType> type) {
		return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type));
	}
}
