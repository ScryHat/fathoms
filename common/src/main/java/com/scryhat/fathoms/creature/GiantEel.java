package com.scryhat.fathoms.creature;

import com.scryhat.fathoms.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Lives in a rock wall with only its head outside, watches who swims by, and darts out to bite. Then it goes back into the rock, turns
 * around in there and looks out again. Its body passes through the rock, so it needs no real hole.
 */
public class GiantEel extends SeaHunter {
	public static final int PARTS = 9;
	/** How deep in the rock it turns around: as long as it is. */
	private static final double INSIDE = 10.5;

	/** Which way is out of its wall, for clients. -1 if it has none. */
	private static final EntityDataAccessor<Byte> OUT = SynchedEntityData.defineId(GiantEel.class, EntityDataSerializers.BYTE);

	private enum Going {
		NOWHERE, HOME, IN, OUT
	}

	/** Where its head is when it looks out, and which way is out. */
	private Vec3 home;
	private Direction out = Direction.NORTH;
	private Going going = Going.NOWHERE;
	private int goingTicks;

	public GiantEel(EntityType<? extends GiantEel> type, Level level) {
		super(type, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(OUT, (byte) -1);
	}

	@Override
	protected float restingYaw() {
		byte wall = entityData.get(OUT);
		return wall < 0 ? getYRot() : Direction.from2DDataValue(wall).toYRot();
	}

	private void live(Vec3 home, Direction out) {
		this.home = home;
		this.out = out;
		entityData.set(OUT, (byte) out.get2DDataValue());
	}

	@Override
	protected Trail createTrail() {
		return new Trail(PARTS, 1);
	}

	@Override
	protected Setting health() {
		return Setting.GIANT_EEL_HEALTH;
	}

	@Override
	protected Setting damage() {
		return Setting.GIANT_EEL_DAMAGE;
	}

	@Override
	protected Setting range() {
		return Setting.GIANT_EEL_RANGE;
	}

	@Override
	protected double cruisingSpeed() {
		return 0.12;
	}

	/** A wall that is rock all the way in, close to here. */
	private static BlockHitResult findWall(Level level, Vec3 from, double far, float turned, SeaHunter eel) {
		BlockHitResult best = null;
		for (int i = 0; i < 12; i++) {
			Vec3 to = from.add(Vec3.directionFromRotation(0, turned + i * 30).scale(far));
			BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, eel));
			if (hit.getType() != HitResult.Type.MISS && hit.getDirection().getAxis().isHorizontal()
					&& (best == null || hit.getLocation().distanceToSqr(from) < best.getLocation().distanceToSqr(from))
					&& isRock(level, hit.getBlockPos(), hit.getDirection().getOpposite())) {
				best = hit;
			}
		}
		return best;
	}

	private static boolean isRock(LevelReader level, BlockPos pos, Direction in) {
		for (int i = 0; i <= INSIDE + 1; i++) {
			BlockPos at = pos.relative(in, i);
			for (BlockPos part : new BlockPos[] {at, at.above(), at.below()}) {
				if (i > 0 && !level.getBlockState(part).isCollisionShapeFullBlock(level, part)) {
					return false;
				}
			}
		}
		return true;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (home == null && (tickCount == 2 || tickCount % 40 == 0) && isInWater() && mood() != STRIKING) {
			BlockHitResult wall = findWall(level, center(), 24, random.nextFloat() * 30, this);
			if (wall != null) {
				Vec3 outward = Vec3.atLowerCornerOf(wall.getDirection().getUnitVec3i());
				live(wall.getLocation().add(outward.scale(0.6)).subtract(0, getBbHeight() / 2, 0), wall.getDirection());
				if (tickCount == 2) {
					// It was there all along.
					setPos(home);
					face(out.toYRot(), 0);
				} else {
					go(Going.HOME);
				}
			}
		}
	}

	/** Null while it has none. */
	Vec3 home() {
		return home;
	}

	Direction out() {
		return out;
	}

	private void go(Going going) {
		this.going = going;
		goingTicks = 0;
		noPhysics = going == Going.IN || going == Going.OUT;
	}

	@Override
	protected boolean isInRock() {
		return noPhysics;
	}

	/** While it goes back in, turns around and comes out again. */
	@Override
	protected boolean isBusy(ServerLevel level) {
		if (home == null || going == Going.NOWHERE) {
			return false;
		}
		goingTicks++;
		Vec3 outward = Vec3.atLowerCornerOf(out.getUnitVec3i());
		double speed = Setting.GIANT_EEL_SPEED.perTick();
		switch (going) {
			case HOME -> {
				Vec3 before = home.add(outward.scale(1.5)).add(0, getBbHeight() / 2, 0);
				double far = center().distanceTo(before);
				swim(before, speed * 0.6, 12, far > 5);
				if (far < 1.5 || goingTicks > 200) {
					go(Going.IN);
				}
			}
			case IN -> {
				if (glide(home.subtract(outward.scale(INSIDE)), speed * 0.6) || goingTicks > 200) {
					setPos(home.subtract(outward.scale(INSIDE)));
					face(out.toYRot(), 0);
					setMood(CALM);
					go(Going.OUT);
				}
			}
			case OUT -> {
				// It waits in there first.
				if (goingTicks > 40 && glide(home, 0.25)) {
					setDeltaMovement(Vec3.ZERO);
					level.sendParticles(ParticleTypes.BUBBLE, home.x, getY(0.5), home.z, 12, 0.5, 0.4, 0.5, 0.05);
					// Again it watches for a while first.
					setMood(getTarget() == null ? CALM : HUNTING);
					go(Going.NOWHERE);
				}
			}
			default -> {
			}
		}
		return true;
	}

	/** Straight to a place, through rock. Says if it's there. */
	private boolean glide(Vec3 to, double speed) {
		Vec3 way = to.subtract(position());
		if (way.length() <= speed) {
			setPos(to);
			setDeltaMovement(Vec3.ZERO);
			return true;
		}
		setDeltaMovement(way.normalize().scale(speed));
		if (going == Going.IN) {
			face(out.getOpposite().toYRot(), 0);
		}
		return false;
	}

	@Override
	protected void wander() {
		if (home == null) {
			super.wander();
		} else if (position().distanceTo(home) > 1) {
			go(Going.HOME);
		} else {
			stay();
			face(out.toYRot() + (float) Math.sin(tickCount * 0.03) * 25, (float) Math.sin(tickCount * 0.021) * 8);
		}
	}

	private void stay() {
		setDeltaMovement(home.subtract(position()).scale(0.2));
	}

	@Override
	protected void hunt(ServerLevel level, LivingEntity prey) {
		Vec3 at = prey.position().add(0, prey.getBbHeight() * 0.6, 0);
		if (mood() == STRIKING) {
			swim(at, Setting.GIANT_EEL_SPEED.perTick(), 16, false);
			boolean close = center().distanceTo(at) < 2 || prey.getBoundingBox().intersects(getBoundingBox());
			if (close) {
				bite(level, prey);
			}
			if (close || moodTicks > 40 || !prey.isInWater() || home != null && position().distanceTo(home) > Setting.GIANT_EEL_REACH.get()) {
				setMood(HUNTING);
				if (home != null) {
					go(Going.HOME);
				}
			}
			return;
		}
		if (home == null) {
			// Without a wall it has to fight in the open.
			swim(at, 0.1, 6, true);
		} else if (position().distanceTo(home) > 1) {
			go(Going.HOME);
			return;
		} else {
			// Only its head follows its prey, as far as its neck bends.
			stay();
			Vec3 way = at.subtract(center());
			float yaw = (float) Math.toDegrees(Math.atan2(way.z, way.x)) - 90;
			float off = Math.clamp(Mth.wrapDegrees(yaw - out.toYRot()), -75, 75);
			float pitch = (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()));
			face(Mth.approachDegrees(getYRot(), out.toYRot() + off, 6),
					Mth.approachDegrees(getXRot(), Math.clamp(pitch, -50, 50), 5));
		}
		double reach = home == null ? 8 : Setting.GIANT_EEL_REACH.get() - 2;
		if (moodTicks > 25 && prey.isInWater() && center().distanceTo(at) < reach && hasLineOfSight(prey) && isFacing(at)) {
			setMood(STRIKING);
			playSound(SoundEvents.PHANTOM_BITE, 1.5F, 0.5F);
		}
	}

	@Override
	public boolean isInWall() {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (home != null) {
			output.putDouble("home_x", home.x);
			output.putDouble("home_y", home.y);
			output.putDouble("home_z", home.z);
			output.putInt("out", out.get2DDataValue());
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		double y = input.getDoubleOr("home_y", Double.NaN);
		if (!Double.isNaN(y)) {
			live(new Vec3(input.getDoubleOr("home_x", 0), y, input.getDoubleOr("home_z", 0)), Direction.from2DDataValue(input.getIntOr("out", 0)));
			// It may have been saved inside the rock.
			setPos(home);
			face(out.toYRot(), 0);
		}
	}

	@Override
	public void playAttackSound() {
		playSound(SoundEvents.EVOKER_FANGS_ATTACK, 1.2F, 0.6F);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.RAVAGER_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.7F;
	}

	/** Near a wall that it can live in. */
	static boolean canLive(LevelReader level, BlockPos pos) {
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			for (int i = 1; i <= 12; i++) {
				BlockPos at = pos.relative(direction, i);
				if (level.hasChunkAt(at) && level.getBlockState(at).isCollisionShapeFullBlock(level, at)) {
					if (isRock(level, at, direction)) {
						return true;
					}
					break;
				}
			}
		}
		return false;
	}
}
