package com.scryhat.fathoms.creature;

import com.scryhat.fathoms.Setting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Hangs almost still in the dark behind its light, turns to whoever comes, and snaps when they are close. It doesn't chase. */
public class Anglerfish extends SeaHunter {
	/** Above 0 after it snapped, while it drifts back. That is the time to get away. */
	private int resting;
	private Vec3 restTo;

	public Anglerfish(EntityType<? extends Anglerfish> type, Level level) {
		super(type, level);
	}

	@Override
	protected Setting health() {
		return Setting.ANGLERFISH_HEALTH;
	}

	@Override
	protected Setting damage() {
		return Setting.ANGLERFISH_DAMAGE;
	}

	@Override
	protected Setting range() {
		return Setting.ANGLERFISH_RANGE;
	}

	@Override
	protected double cruisingSpeed() {
		return 0.02;
	}

	@Override
	protected void hunt(ServerLevel level, LivingEntity prey) {
		if (resting > 0) {
			resting--;
			swim(restTo, 0.12, 6, true);
			return;
		}
		Vec3 at = prey.position().add(0, prey.getBbHeight() * 0.6, 0);
		double distance = center().distanceTo(at);
		if (mood() == STRIKING) {
			swim(at, Setting.ANGLERFISH_SPEED.perTick(), 20, false);
			if (distance < 1.5 || prey.getBoundingBox().intersects(getBoundingBox())) {
				bite(level, prey);
				rest(prey);
			} else if (moodTicks > 25 || !prey.isInWater()) {
				rest(prey);
			}
			return;
		}
		// Whoever hits it from further away has to be quick too.
		double snap = Setting.ANGLERFISH_SNAP.get() * (getLastHurtByMob() == prey ? 2 : 1);
		swim(at, distance > snap ? 0.03 : 0.01, 5, false);
		if (distance < snap && moodTicks > 15 && prey.isInWater() && hasLineOfSight(prey) && isFacing(at)) {
			setMood(STRIKING);
		}
	}

	private void rest(LivingEntity from) {
		setMood(HUNTING);
		resting = 80;
		Vec3 away = center().subtract(from.position());
		restTo = center().add((away.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : away.normalize()).scale(10));
	}

	@Override
	public void playAttackSound() {
		playSound(SoundEvents.EVOKER_FANGS_ATTACK, 1, 1.3F);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PUFFER_FISH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.PUFFER_FISH_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.6F;
	}
}
