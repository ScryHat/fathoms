package com.scryhat.fathoms.creature;

import com.scryhat.fathoms.Setting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A squid that hunts: it creeps up, shoots forward with its arms spread, holds on and drags its prey down while it bites. */
public class Snatcher extends SeaHunter {
	private static final double LUNGE = 9;
	/** From its middle to who it holds. */
	private static final double ARMS = 1.9;

	/** Above 0 after it let go, while it keeps away. */
	private int fleeing;
	private Vec3 fleeTo;
	/** How much damage it took while holding on. */
	private float hurt;

	public Snatcher(EntityType<? extends Snatcher> type, Level level) {
		super(type, level);
	}

	@Override
	protected Setting health() {
		return Setting.SNATCHER_HEALTH;
	}

	@Override
	protected Setting damage() {
		return Setting.SNATCHER_DAMAGE;
	}

	@Override
	protected Setting range() {
		return Setting.SNATCHER_RANGE;
	}

	@Override
	protected double cruisingSpeed() {
		return Setting.SNATCHER_SPEED.perTick() * 0.18;
	}

	@Override
	protected void hunt(ServerLevel level, LivingEntity prey) {
		double speed = Setting.SNATCHER_SPEED.perTick();
		if (fleeing > 0) {
			fleeing--;
			swim(fleeTo, speed * 0.7, 20, true);
			return;
		}
		Vec3 at = prey.position().add(0, prey.getBbHeight() * 0.6, 0);
		double distance = center().distanceTo(at);
		switch (mood()) {
			case HOLDING -> hold(level, prey, at);
			case STRIKING -> {
				swim(at, speed, 12, false);
				if (distance < ARMS + 0.8 && prey.isInWater()) {
					setMood(HOLDING);
					hurt = 0;
					playSound(SoundEvents.SQUID_SQUIRT, 1.5F, 0.5F);
				} else if (moodTicks > 50 || !prey.isInWater()) {
					flee(prey, 50);
				}
			}
			default -> {
				// Closer bit by bit, then it waits for a moment.
				if (distance > LUNGE * 0.8) {
					swim(at, speed * (distance > LUNGE * 1.5 ? 0.45 : 0.25), 6, true);
				} else {
					swim(at, 0.01, 10, false);
				}
				if (distance < LUNGE && moodTicks > 40 && prey.isInWater() && hasLineOfSight(prey) && isFacing(at)) {
					setMood(STRIKING);
				}
			}
		}
	}

	private boolean isFacing(Vec3 at) {
		return Vec3.directionFromRotation(getXRot(), getYRot()).dot(at.subtract(center()).normalize()) > 0.9;
	}

	private void hold(ServerLevel level, LivingEntity prey, Vec3 at) {
		if (moodTicks > Setting.SNATCHER_GRIP.ticks() || hurt >= Setting.SNATCHER_RELEASE.get() || !prey.isInWater()
				|| center().distanceTo(at) > ARMS + 3) {
			letGo(level, prey);
			return;
		}
		// Both sink. The squid keeps its prey at its mouth, and the prey can't swim away.
		Vec3 down = new Vec3(0, -Setting.SNATCHER_DRAG.perTick(), 0);
		Vec3 toPrey = at.subtract(center());
		Vec3 way = toPrey.normalize();
		face((float) Math.toDegrees(Math.atan2(way.z, way.x)) - 90, (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
		setDeltaMovement(toPrey.subtract(way.scale(ARMS)).scale(0.4).add(down));
		prey.setDeltaMovement(way.multiply(-0.04, 0, -0.04).add(down));
		if (prey instanceof ServerPlayer player) {
			player.connection.send(new ClientboundSetEntityMotionPacket(player));
		}
		if (moodTicks % 20 == 10) {
			doHurtTarget(level, prey);
		}
	}

	private void letGo(ServerLevel level, LivingEntity prey) {
		Vec3 at = center().add(Vec3.directionFromRotation(getXRot(), getYRot()));
		level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y, at.z, 60, 0.8, 0.8, 0.8, 0.05);
		playSound(SoundEvents.SQUID_SQUIRT, 1.5F, 0.7F);
		flee(prey, 100);
	}

	private void flee(LivingEntity from, int ticks) {
		setMood(HUNTING);
		fleeing = ticks;
		Vec3 away = center().subtract(from.position()).multiply(1, 0, 1);
		fleeTo = center().add((away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize()).scale(40)).add(0, random.nextDouble() * 10 - 5, 0);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean worked = super.hurtServer(level, source, damage);
		if (worked && mood() == HOLDING) {
			hurt += damage;
		}
		return worked;
	}

	@Override
	public void playAttackSound() {
		playSound(SoundEvents.PARROT_EAT, 1, 0.5F);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.SQUID_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.SQUID_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SQUID_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.5F;
	}
}
