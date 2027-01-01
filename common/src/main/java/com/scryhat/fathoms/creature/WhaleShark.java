package com.scryhat.fathoms.creature;

import com.scryhat.fathoms.Setting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** Huge and gentle. It drifts through the Twilight, and only swims faster for a while when it's hurt. */
public class WhaleShark extends SeaHunter {
	private int startled;

	WhaleShark(EntityType<WhaleShark> type, Level level) {
		super(type, level);
	}

	@Override
	protected boolean fights() {
		return false;
	}

	@Override
	protected Setting health() {
		return Setting.WHALE_SHARK_HEALTH;
	}

	@Override
	protected Setting damage() {
		return null;
	}

	@Override
	protected Setting range() {
		return null;
	}

	@Override
	protected void hunt(ServerLevel level, LivingEntity prey) {
	}

	@Override
	protected double cruisingSpeed() {
		return Setting.WHALE_SHARK_SPEED.perTick() * (startled > 0 ? 1 : 0.4);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		startled = Math.max(0, startled - 1);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean worked = super.hurtServer(level, source, damage);
		if (worked) {
			startled = 200;
		}
		return worked;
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
		return super.getVoicePitch() * 0.25F;
	}
}
