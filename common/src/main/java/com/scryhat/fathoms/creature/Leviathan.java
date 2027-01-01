package com.scryhat.fathoms.creature;

import com.scryhat.fathoms.Content;
import com.scryhat.fathoms.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

/**
 * About 35 blocks long. It cruises through the dark without any light. When it notices somebody, the lights along its sides come on one
 * after another, from its head to its tail, and then it charges. It is too big for ruins and narrow gaps, and after a while it gives up.
 */
public class Leviathan extends SeaHunter {
	public static final int PARTS = 10;
	/** From the middle of its head to the middle of its mouth. */
	private static final double MOUTH = 2.6;
	/** For how many ticks it looks for somebody who hides, and then leaves everybody alone. */
	private static final int PATIENCE = 400;
	private static final int TIRED = 800;

	/** How many of its lights are on, from 0 to 1. */
	private static final EntityDataAccessor<Float> LIT = SynchedEntityData.defineId(Leviathan.class, EntityDataSerializers.FLOAT);

	private boolean noticed;
	private int unseen;
	private int tired;
	/** After a charge it swims on for a while. */
	private int passing;
	private Vec3 passTo = Vec3.ZERO;
	private Vec3 cruiseTo;
	private int cruising;
	private float shownLit;
	private float oldShownLit;
	/** For its renderer: 1 while no rock hides any of it. */
	public float inSight;

	public Leviathan(EntityType<? extends Leviathan> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(LIT, 0F);
	}

	@Override
	protected Trail createTrail() {
		return new Trail(PARTS, 3);
	}

	@Override
	protected Setting health() {
		return Setting.LEVIATHAN_HEALTH;
	}

	@Override
	protected Setting damage() {
		return Setting.LEVIATHAN_DAMAGE;
	}

	@Override
	protected Setting range() {
		return Setting.LEVIATHAN_RANGE;
	}

	@Override
	protected double rangeFor(LivingEntity prey) {
		return Math.max(range().get(), hasLantern(prey) ? Setting.LEVIATHAN_LANTERN.get() : 0);
	}

	private static boolean hasLantern(LivingEntity entity) {
		return entity.isHolding(Content.lantern) || entity.isHolding(Content.bullseye);
	}

	@Override
	protected double cruisingSpeed() {
		return 0.2;
	}

	@Override
	protected boolean startsFights() {
		return tired == 0;
	}

	@Override
	protected int getBaseExperienceReward(ServerLevel level) {
		return 50;
	}

	boolean isLit() {
		return entityData.get(LIT) > 0.99F;
	}

	void setLit(float lit) {
		entityData.set(LIT, Math.clamp(lit, 0, 1));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		tired = Math.max(0, tired - 1);
		float lit = entityData.get(LIT);
		int before = (int) (lit * PARTS);
		setLit(lit + (mood() == CALM ? -0.02F : 1F / Math.max(1, Setting.LEVIATHAN_WARNING.ticks())));
		int now = (int) (entityData.get(LIT) * PARTS);
		if (now > before) {
			playSound(SoundEvents.BEACON_POWER_SELECT, 4, 0.5F + 0.03F * now);
		}
	}

	// ---------------------------------------------------------------- cruising

	@Override
	protected void wander() {
		noticed = false;
		unseen = 0;
		cruising--;
		if (cruising <= 0 || cruiseTo == null || center().distanceTo(cruiseTo) < 12) {
			cruising = 400;
			double angle = random.nextDouble() * Math.PI * 2;
			double far = 50 + random.nextDouble() * 40;
			Vec3 to = center().add(Math.cos(angle) * far, (random.nextDouble() - 0.5) * 16, Math.sin(angle) * far);
			cruiseTo = isWater(level(), to) ? to : null;
		}
		if (tired == 0 && tickCount % 20 == 0) {
			// It comes to look at a light, from further away than it makes out who holds it.
			for (Player player : level().players()) {
				if (hasLantern(player) && player.isInWater() && canAttack(player) && distanceTo(player) < Setting.LEVIATHAN_LANTERN.get() * 2) {
					cruiseTo = player.position();
					cruising = 100;
				}
			}
		}
		if (cruiseTo != null) {
			swim(cruiseTo, cruisingSpeed(), 1.2F, true);
		}
	}

	// ---------------------------------------------------------------- hunting

	@Override
	protected void hunt(ServerLevel level, LivingEntity prey) {
		double speed = Setting.LEVIATHAN_SPEED.perTick();
		Vec3 at = prey.position().add(0, prey.getBbHeight() * 0.6, 0);
		boolean sees = prey.isInWater() && hasLineOfSight(prey);
		unseen = sees ? 0 : unseen + 1;
		if (unseen > PATIENCE) {
			giveUp();
			return;
		}
		if (!noticed) {
			noticed = true;
			passing = 0;
			setMood(NOTICING);
			playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 4, 0.5F);
		}
		switch (mood()) {
			case NOTICING -> {
				swim(at, 0.03, 1.5F, false);
				if (moodTicks > Setting.LEVIATHAN_WARNING.ticks()) {
					setMood(AIMING);
				}
			}
			case STRIKING -> charge(level, prey, at, sees, speed);
			case AIMING -> {
				swim(at, speed * 0.35, 3, true);
				if (sees && isFacing(at)) {
					setMood(STRIKING);
					playSound(SoundEvents.ENDER_DRAGON_GROWL, 5, 0.5F);
				} else if (moodTicks > (sees ? 100 : 20)) {
					pass(20);
				}
			}
			default -> {
				if (passing > 0) {
					passing--;
					swim(passTo, speed * 0.5, 2.5F, true);
				} else if (sees && center().distanceTo(at) > 10) {
					setMood(AIMING);
				} else {
					// Around where its prey hides, for a while.
					double angle = Math.atan2(getZ() - at.z, getX() - at.x) + 0.6;
					swim(at.add(Math.cos(angle) * 18, 2, Math.sin(angle) * 18), speed * 0.3, 2.5F, true);
				}
			}
		}
	}

	private void charge(ServerLevel level, LivingEntity prey, Vec3 at, boolean sees, double speed) {
		swim(at, speed, 5, false);
		Vec3 look = Vec3.directionFromRotation(getXRot(), getYRot());
		if (sees && (center().add(look.scale(MOUTH)).distanceTo(at) < 2.2 || prey.getBoundingBox().intersects(getBoundingBox()))) {
			bite(level, prey);
			prey.setDeltaMovement(look.scale(1.1));
			if (prey instanceof ServerPlayer player) {
				player.connection.send(new ClientboundSetEntityMotionPacket(player));
			}
			pass(50);
		} else if (moodTicks > 5 && (horizontalCollision || verticalCollision) && getDeltaMovement().length() < speed * 0.5) {
			playSound(SoundEvents.RAVAGER_STUNNED, 4, 0.5F);
			pass(60);
		} else if (moodTicks > 120 || unseen > 20 || moodTicks > 10 && look.dot(at.subtract(center())) < 0) {
			pass(50);
		}
	}

	/** On past its prey, before it turns around. */
	private void pass(int ticks) {
		setMood(HUNTING);
		passing = ticks;
		passTo = center().add(Vec3.directionFromRotation(getXRot() * 0.3F, getYRot()).scale(60));
	}

	private void giveUp() {
		tired = TIRED;
		setTarget(null);
		setLastHurtByMob(null);
		cruiseTo = null;
		setMood(CALM);
	}

	/** Only where it has room, and not in front of anybody. */
	static boolean canCome(LevelAccessor level, BlockPos pos) {
		for (Direction direction : Direction.values()) {
			for (int far = 4; far <= (direction.getAxis().isVertical() ? 4 : 12); far += 4) {
				BlockPos at = pos.relative(direction, far);
				if (!level.hasChunkAt(at) || !level.getFluidState(at).is(FluidTags.WATER)) {
					return false;
				}
			}
		}
		return level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 48, false) == null;
	}

	// ---------------------------------------------------------------- looks and sounds

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			oldShownLit = shownLit;
			shownLit = approach(shownLit, entityData.get(LIT), 0.05F);
		}
	}

	/** How many of its parts are lit, its head first. */
	public float lit(float partialTick) {
		return Mth.lerp(partialTick, oldShownLit, shownLit) * (PARTS + 1);
	}

	@Override
	protected float getSoundVolume() {
		return 4;
	}

	@Override
	public void playAttackSound() {
		playSound(SoundEvents.EVOKER_FANGS_ATTACK, 2, 0.5F);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return mood() == CALM ? SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_ULTRA_RARE : null;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 300;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENDER_DRAGON_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WARDEN_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.5F + random.nextFloat() * 0.1F;
	}
}
