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

/** Circles its prey, ever closer, then rushes in for one bite, swims on and comes back. It smells wounded players from far away. */
public class Shark extends SeaHunter {
	private final Setting.SharkSettings settings;
	private final boolean startsFights;
	/** From its middle to its teeth. */
	private final double reach;
	/** How far from its prey it circles, at first and before it bites. */
	private final double wide;
	private final double close;
	private boolean clockwise;
	/** Above 0 after it turned around at a wall, so that it doesn't turn back at once. */
	private int turnedTicks;
	private int circleTicks;
	private double height;
	/** Above 0 after a bite, while it swims on. */
	private int passing;
	private Vec3 passTo;

	private Shark(EntityType<? extends Shark> type, Level level, Setting.SharkSettings settings, boolean startsFights, double reach) {
		super(type, level);
		this.settings = settings;
		this.startsFights = startsFights;
		this.reach = reach;
		wide = 7 + reach * 1.8;
		close = 2.5 + reach * 1.6;
		clockwise = random.nextBoolean();
	}

	/** Small, and only bites who hurt it. */
	static Shark reef(EntityType<Shark> type, Level level) {
		return new Shark(type, level, Setting.REEF_SHARK, false, 0.9);
	}

	static Shark tiger(EntityType<Shark> type, Level level) {
		return new Shark(type, level, Setting.TIGER_SHARK, true, 2.2);
	}

	static Shark greatWhite(EntityType<Shark> type, Level level) {
		return new Shark(type, level, Setting.GREAT_WHITE_SHARK, true, 3.8);
	}

	@Override
	protected boolean startsFights() {
		return startsFights;
	}

	@Override
	protected Setting health() {
		return settings.health();
	}

	@Override
	protected Setting damage() {
		return settings.damage();
	}

	@Override
	protected Setting range() {
		return settings.range();
	}

	@Override
	protected boolean smellsBlood() {
		return true;
	}

	@Override
	protected double cruisingSpeed() {
		return settings.speed().perTick() * 0.3;
	}

	@Override
	protected void setMood(int mood) {
		super.setMood(mood);
		if (mood == HUNTING) {
			circleTicks = (int) (settings.circling().ticks() * (0.7 + random.nextDouble() * 0.6));
			height = (random.nextDouble() - 0.5) * 5;
		}
	}

	@Override
	protected void hunt(ServerLevel level, LivingEntity prey) {
		double speed = settings.speed().perTick();
		if (passing > 0) {
			passing--;
			swim(passTo, speed * 0.8, 5, true);
			return;
		}
		if (mood() == STRIKING) {
			strike(level, prey, speed);
			return;
		}
		// Blood makes it impatient.
		boolean wounded = prey.getHealth() <= prey.getMaxHealth() / 2;
		double done = Math.min(1, moodTicks / Math.max(1.0, wounded ? circleTicks * 0.5 : circleTicks));
		circle(prey, wide + (close - wide) * done, speed * (0.45 + 0.15 * done));
		if (done >= 1 && prey.isInWater() && distanceTo(prey) < wide * 1.5 && hasLineOfSight(prey)) {
			setMood(STRIKING);
		}
	}

	private void circle(LivingEntity prey, double radius, double speed) {
		Vec3 out = center().subtract(prey.position());
		double angle = Math.atan2(out.z, out.x) + (clockwise ? 0.7 : -0.7);
		Vec3 to = prey.position().add(Math.cos(angle) * radius, 0.5 + height, Math.sin(angle) * radius);
		if (turnedTicks > 0) {
			turnedTicks--;
		} else if (horizontalCollision || !isWater(level(), to)) {
			clockwise = !clockwise;
			turnedTicks = 60;
		}
		// Far behind, it has to catch up first.
		swim(to, out.length() > wide * 1.5 ? speed * 1.6 : speed, 7, true);
	}

	private void strike(ServerLevel level, LivingEntity prey, double speed) {
		Vec3 at = prey.position().add(0, prey.getBbHeight() * 0.6, 0);
		swim(at, moodTicks < 8 ? speed * 0.6 : speed, 14, false);
		Vec3 look = Vec3.directionFromRotation(getXRot(), getYRot());
		boolean ahead = look.dot(at.subtract(center()).normalize()) > 0.7;
		if (ahead && center().distanceTo(at) < reach + 0.9 || prey.getBoundingBox().intersects(getBoundingBox())) {
			doHurtTarget(level, prey);
			swimOn();
		} else if (moodTicks > 80 || !prey.isInWater()) {
			swimOn();
		}
	}

	private void swimOn() {
		setMood(HUNTING);
		passing = 25;
		Vec3 look = Vec3.directionFromRotation(getXRot() * 0.3F, getYRot());
		passTo = center().add(look.scale(25)).add(0, random.nextDouble() * 4, 0);
	}

	@Override
	public void playAttackSound() {
		playSound(SoundEvents.EVOKER_FANGS_ATTACK, 1, 0.7F);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.DOLPHIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.DOLPHIN_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * (reach < 1 ? 0.8F : reach < 3 ? 0.45F : 0.3F);
	}
}
