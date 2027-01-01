package com.scryhat.fathoms;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/** What the deep does to one player's {@link DivingSuit}, and the coal it burns. */
public final class SuitWear {
	/** What a suit does as it wears down: it creaks, its window cracks, water leaks in, and then it is flooded. */
	private enum State {
		FINE(1, 0), CREAKING(0.5F, 200), CRACKED(0.25F, 120), LEAKING(0.1F, 60), FLOODED(0, 0);

		/** It starts when this much of the suit is left. */
		private final float from;
		private final int creaksEvery;

		State(float from, int creaksEvery) {
			this.from = from;
			this.creaksEvery = creaksEvery;
		}

		private static State of(float left) {
			State state = FINE;
			for (State next : values()) {
				if (left <= next.from) {
					state = next;
				}
			}
			return state;
		}
	}

	private static final SoundEvent GLASS = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("block.glass.break"));
	private static final SoundEvent METAL = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("block.copper.hit"));
	private static final Identifier HEAVY = Fathoms.id("heavy_suit");

	/** Only part of a point of damage so far. */
	private float wear;
	/** Ticks that the coal in the suit still burns. */
	private int burning;
	private boolean toldOfCoal;
	private State state = State.FINE;

	public int burning() {
		return burning;
	}

	public void setBurning(int burning) {
		this.burning = burning;
	}

	void tick(ServerPlayer player) {
		DivingSuit suit = DivingSuit.wornBy(player);
		if (suit == null) {
			state = State.FINE;
			return;
		}
		suit.setDamage(player, suit.damage(player));
		double deep = (Depths.depth(player) - Depths.SHALLOWS) / (Depths.BOTTOM - Depths.SHALLOWS);
		boolean pressed = Depths.isDiving(player) && deep > 0;
		if (pressed) {
			wear(player, suit, deep);
		}
		State now = State.of(DivingSuit.left(player));
		if (now.compareTo(state) > 0) {
			player.sendOverlayMessage(Component.translatable("message.scryhatfathoms.suit." + now.name().toLowerCase(java.util.Locale.ROOT)));
			if (now == State.CRACKED || now == State.FLOODED) {
				play(player, GLASS, 0.7F);
			}
			play(player, SoundEvents.CREAKING_AMBIENT, 0.5F);
		} else if (pressed && now.creaksEvery > 0 && player.tickCount % now.creaksEvery == 0) {
			play(player, SoundEvents.CREAKING_AMBIENT, 0.5F);
		}
		if (now == State.LEAKING && player.isInWater() && player.tickCount % 4 == 0) {
			player.level().sendParticles(ParticleTypes.BUBBLE, player.getX(), player.getEyeY(), player.getZ(), 4, 0.3, 0.2, 0.3, 0.05);
		}
		state = now;
	}

	/** On land a suit is heavy to walk in. In water it weighs less. Clients learn of it, as of any other change of speed. */
	static void weigh(ServerPlayer player) {
		DivingSuit suit = DivingSuit.wornBy(player);
		AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		double slower = suit == null || player.isInWater() ? 0 : suit.settings.land().get() / 100 - 1;
		AttributeModifier before = speed.getModifier(HEAVY);
		if ((before == null ? 0 : before.amount()) != slower) {
			speed.removeModifier(HEAVY);
			if (slower != 0) {
				speed.addTransientModifier(new AttributeModifier(HEAVY, slower, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			}
		}
	}

	/** As much as some ticks at the bottom do. */
	private void wear(ServerPlayer player, DivingSuit suit, double ticks) {
		wear += (float) (ticks * perTick(suit));
		int whole = (int) wear;
		wear -= whole;
		if (whole > 0) {
			suit.setDamage(player, Math.min(suit.damage(player) + whole, DivingSuit.WORN_OUT));
		}
	}

	private static double perTick(DivingSuit suit) {
		return DivingSuit.WORN_OUT / (suit.settings.lasts().get() * 1200);
	}

	/** For the mixin: how much damage is left for the player after the suit took what it can. */
	public float takeHit(ServerPlayer player, DamageSource source, float damage) {
		DivingSuit suit = DivingSuit.holding(player);
		// Armor doesn't help against hunger, drowning and the like, and neither does this. On land it is only armor.
		if (suit == null || damage <= 0 || !player.isInWater() || !Depths.isOcean(player.level()) || source.is(DamageTypeTags.BYPASSES_ARMOR)) {
			return damage;
		}
		double ticksPerDamage = suit.settings.bite().get() * 20 / 2;
		double left = (DivingSuit.WORN_OUT - suit.damage(player) - wear) / perTick(suit);
		float taken = ticksPerDamage == 0 ? damage : (float) Math.min(damage, left / ticksPerDamage);
		wear(player, suit, taken * ticksPerDamage);
		if (taken < damage) {
			suit.setDamage(player, DivingSuit.WORN_OUT);
		}
		play(player, METAL, 0.6F);
		return damage - taken;
	}

	/** Burns coal for a tick, if there is any. */
	boolean burn(ServerPlayer player, DivingSuit suit) {
		if (burning <= 0) {
			ItemStack coal = coal(player);
			if (coal.isEmpty()) {
				if (!toldOfCoal) {
					toldOfCoal = true;
					player.sendOverlayMessage(Component.translatable("message.scryhatfathoms.suit.coal"));
				}
				return false;
			}
			coal.shrink(1);
			burning = suit.settings.coal().ticks();
		}
		toldOfCoal = false;
		burning--;
		return true;
	}

	private static ItemStack coal(ServerPlayer player) {
		for (ItemStack stack : player.getInventory()) {
			if (stack.is(ItemTags.COALS)) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	private static void play(ServerPlayer player, SoundEvent sound, float pitch) {
		player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 0.8F, pitch);
	}
}
