package com.scryhat.fathoms.creature;

import com.scryhat.fathoms.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Swims freely in all directions, always the way it faces, and hunts players who are in water. */
public abstract class SeaHunter extends Monster {
	/** What it is up to, for how it looks. */
	private static final EntityDataAccessor<Byte> MOOD = SynchedEntityData.defineId(SeaHunter.class, EntityDataSerializers.BYTE);
	public static final int CALM = 0;
	public static final int HUNTING = 1;
	public static final int STRIKING = 2;
	public static final int HOLDING = 3;
	/** It has turned to its prey and is about to strike. */
	public static final int AIMING = 4;
	/** It has just noticed somebody, and shows it. */
	public static final int NOTICING = 5;

	/** How many ticks it is in this mood. */
	protected int moodTicks;
	private int settingsVersion = -1;
	/** How far down it faces. */
	private float steep;
	private int ticksWithoutPrey;
	private int ticksInAir;
	private Vec3 wanderTo;
	/** The way around rock, and for how many more ticks. */
	private Vec3 detour;
	private int detourTicks;

	/** Only on the client: how far it is into its swimming motion, and into attacking and holding, from 0 to 1. */
	private float stroke;
	private float oldStroke;
	private float strike;
	private float oldStrike;
	private float hold;
	private float oldHold;
	/** Only for the long ones. */
	private final Trail trail = createTrail();

	protected SeaHunter(EntityType<? extends SeaHunter> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder attributes() {
		return Monster.createMonsterAttributes().add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
	}

	@Override
	protected int getBaseExperienceReward(ServerLevel level) {
		return fights() && startsFights() ? 10 : 2;
	}

	protected Trail createTrail() {
		return null;
	}

	/** Which way a long one lies when it comes into sight. */
	protected float restingYaw() {
		return getYRot();
	}

	public Trail trail() {
		return trail;
	}

	protected abstract Setting health();

	protected abstract Setting damage();

	protected abstract Setting range();

	/** Whether it hunts players who did nothing to it. */
	protected boolean startsFights() {
		return true;
	}

	/** Whether it bites at all. */
	protected boolean fights() {
		return true;
	}

	/** What it does with its prey. */
	protected abstract void hunt(ServerLevel level, LivingEntity prey);

	/** In blocks per tick. */
	protected abstract double cruisingSpeed();

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(MOOD, (byte) CALM);
	}

	public int mood() {
		return entityData.get(MOOD);
	}

	protected void setMood(int mood) {
		entityData.set(MOOD, (byte) mood);
		moodTicks = 0;
	}

	// ---------------------------------------------------------------- hunting

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (settingsVersion != Setting.version()) {
			settingsVersion = Setting.version();
			double left = getHealth() / getMaxHealth();
			getAttribute(Attributes.MAX_HEALTH).setBaseValue(health().get());
			if (fights()) {
				getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(damage().get());
			}
			setHealth((float) (left * getMaxHealth()));
		}
		moodTicks++;
		if (!isInWater() && !isInRock()) {
			flop(level);
			return;
		}
		ticksInAir = 0;
		if (isBusy(level)) {
			return;
		}
		LivingEntity prey = findPrey(level);
		if (prey == null) {
			if (mood() != CALM) {
				setMood(CALM);
			}
			wander();
		} else {
			hunt(level, prey);
		}
	}

	private LivingEntity findPrey(ServerLevel level) {
		if (!fights()) {
			return null;
		}
		LivingEntity prey = getTarget();
		if (prey != null) {
			boolean reachable = prey.isInWater();
			ticksWithoutPrey = reachable ? 0 : ticksWithoutPrey + 1;
			// It waits a while for somebody who got into an air pocket.
			if (!prey.isAlive() || prey.level() != level || !canAttack(prey) || ticksWithoutPrey > 300 || distanceTo(prey) > rangeFor(prey) * 2.5) {
				prey = null;
				setTarget(null);
			}
		}
		if (prey == null && tickCount % 10 == 0) {
			LivingEntity attacker = getLastHurtByMob();
			if (attacker instanceof Player && canHunt(attacker, 64, true)) {
				prey = attacker;
			} else if (startsFights()) {
				double closest = Double.MAX_VALUE;
				for (Player player : level.players()) {
					double distance = distanceToSqr(player);
					boolean wounded = player.getHealth() <= player.getMaxHealth() / 2;
					if (distance < closest && canHunt(player, rangeFor(player) * (wounded && smellsBlood() ? 2 : 1), wounded && smellsBlood())) {
						prey = player;
						closest = distance;
					}
				}
			}
			if (prey != null) {
				ticksWithoutPrey = 0;
				setTarget(prey);
				setMood(HUNTING);
			}
		}
		return prey;
	}

	/** From how far away it notices somebody. */
	protected double rangeFor(LivingEntity prey) {
		return range().get();
	}

	/** Whether it finds wounded players from further away, and without seeing them. */
	protected boolean smellsBlood() {
		return false;
	}

	private boolean canHunt(LivingEntity entity, double range, boolean unseen) {
		return entity.isInWater() && canAttack(entity) && distanceTo(entity) <= range && (unseen || hasLineOfSight(entity));
	}

	/** Whether it is moving through rock. */
	protected boolean isInRock() {
		return false;
	}

	/** Whether it has something else to do, and does it. */
	protected boolean isBusy(ServerLevel level) {
		return false;
	}

	protected void wander() {
		if (wanderTo == null || moodTicks % 200 == 0 || center().distanceToSqr(wanderTo) < 9 + getBbWidth() * 4) {
			Vec3 to = center().add((random.nextDouble() - 0.5) * 40, (random.nextDouble() - 0.5) * 10, (random.nextDouble() - 0.5) * 40);
			wanderTo = isWater(level(), to) ? to : null;
		}
		if (wanderTo != null) {
			swim(wanderTo, cruisingSpeed(), (float) Math.min(4, 6 / getBbWidth()), true);
		}
	}

	// ---------------------------------------------------------------- swimming

	public Vec3 center() {
		return new Vec3(getX(), getY(0.5), getZ());
	}

	protected void bite(ServerLevel level, LivingEntity prey) {
		// Or a bite right after the pressure or the cold hurt would hardly count.
		CreatureVersioned.makeVulnerable(prey);
		doHurtTarget(level, prey);
	}

	protected boolean isFacing(Vec3 at) {
		return Vec3.directionFromRotation(getXRot(), getYRot()).dot(at.subtract(center()).normalize()) > 0.9;
	}

	protected static boolean isWater(LevelReader level, Vec3 at) {
		return level.getFluidState(BlockPos.containing(at)).is(FluidTags.WATER);
	}

	/** One tick toward a place, turning by this many degrees at most. */
	protected void swim(Vec3 to, double speed, float turn, boolean careful) {
		Vec3 from = center();
		Vec3 way = to.subtract(from).normalize();
		if (careful) {
			way = aroundRock(way, Math.max(getBbWidth(), 2) + speed * 12);
		} else {
			// Straight at its prey, even if it scrapes along a wall.
			detourTicks = 0;
		}
		// Right above or below, any direction would do.
		float yaw = way.horizontalDistance() < 0.1 ? getYRot() : (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90;
		float pitch = (float) -(Mth.atan2(way.y, way.horizontalDistance()) * Mth.RAD_TO_DEG);
		float off = Math.abs(Mth.wrapDegrees(yaw - getYRot()));
		face(turn(getYRot(), yaw, turn), turn(getXRot(), pitch, turn * 0.7F));
		// Slower in a tight turn, or it would circle around its goal forever.
		double pace = speed * (off > 60 ? 0.5 : 1);
		setDeltaMovement(getDeltaMovement().scale(0.85).add(Vec3.directionFromRotation(getXRot(), getYRot()).scale(pace * 0.15)));
	}

	/** The way itself when there is room, or else the best way around what is there. */
	private Vec3 aroundRock(Vec3 way, double reach) {
		if (detourTicks > 0) {
			detourTicks--;
			return detour;
		}
		if (room(way, reach) >= reach) {
			return way;
		}
		Vec3 look = Vec3.directionFromRotation(getXRot(), getYRot());
		double best = Double.NEGATIVE_INFINITY;
		for (int pitch = -60; pitch <= 60; pitch += 30) {
			for (int yaw = 0; yaw < 360; yaw += 30) {
				Vec3 other = Vec3.directionFromRotation(pitch, yaw);
				double score = other.dot(way) + 0.4 * other.dot(look) + 2 * room(other, reach) / reach;
				if (score > best) {
					best = score;
					detour = other;
				}
			}
		}
		detourTicks = 8;
		return detour;
	}

	/** How many blocks it can swim this way, up to the reach. */
	private double room(Vec3 way, double reach) {
		for (double far = Math.min(1, reach); ; far = Math.min(far + 1, reach)) {
			Vec3 step = way.scale(far);
			if (!isWater(level(), center().add(step)) || !level().noCollision(this, getBoundingBox().deflate(0.05).move(step))) {
				return far - 1;
			}
			if (far >= reach) {
				return reach;
			}
		}
	}

	/** The game's own ones crash on the way from -0 to 0, so these have no -0. */
	public static float approach(float from, float to, float step) {
		return Mth.approach(from + 0F, to + 0F, step);
	}

	public static float turn(float from, float to, float step) {
		return Mth.approachDegrees(from + 0F, to + 0F, step);
	}

	protected void face(float yaw, float pitch) {
		steep = Math.clamp(pitch, -80, 80);
		setYRot(yaw);
		setXRot(steep);
		yBodyRot = yaw;
		yHeadRot = yaw;
	}

	@Override
	public void travel(Vec3 input) {
		if (!level().isClientSide()) {
			// The usual look control has just leveled it out, as it does every tick.
			setXRot(steep);
		}
		if (isInWater() || isInRock()) {
			move(MoverType.SELF, getDeltaMovement());
			if (isNoAi() || isDeadOrDying()) {
				setDeltaMovement(getDeltaMovement().scale(0.9));
			}
		} else {
			super.travel(input);
		}
	}

	private void flop(ServerLevel level) {
		if (onGround() && random.nextInt(6) == 0) {
			setDeltaMovement((random.nextDouble() - 0.5) * 0.4, 0.4, (random.nextDouble() - 0.5) * 0.4);
			face(random.nextFloat() * 360, 0);
		}
		if (++ticksInAir > 100 && ticksInAir % 20 == 0) {
			hurtServer(level, damageSources().dryOut(), 2);
		}
	}

	@Override
	protected BodyRotationControl createBodyControl() {
		return new BodyRotationControl(this) {
			@Override
			public void clientTick() {
				yBodyRot = getYRot();
				yHeadRot = getYRot();
			}
		};
	}

	@Override
	public boolean isPreventingPlayerRest(ServerLevel level, Player player) {
		return fights() && startsFights();
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean checkSpawnObstruction(LevelReader level) {
		return level.isUnobstructed(this);
	}

	/** Anywhere in water with fewer than this many of its kind around, as often as the setting says. The biomes say how deep. */
	static boolean canSpawn(EntityType<?> type, LevelAccessor level, BlockPos pos, int group, double around, double chance, double roll) {
		return roll * 100 < chance && level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER)
				&& level.getFluidState(pos.below()).is(FluidTags.WATER)
				&& level.getEntitiesOfClass(SeaHunter.class, new AABB(pos).inflate(around), other -> other.getType() == type).size() < group;
	}

	// ---------------------------------------------------------------- looks

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			oldStroke = stroke;
			oldStrike = strike;
			oldHold = hold;
			double moved = Math.sqrt(Mth.square(getX() - xo) + Mth.square(getY() - yo) + Mth.square(getZ() - zo));
			// Big ones swim with slow strokes.
			stroke += (float) ((0.08 + Math.min(moved, 0.6) * 1.1) * Math.min(1.5, 1.5 / getBbWidth()));
			if (trail != null) {
				trail.tick(tickCount < 6, moved, getYRot(), getXRot(), restingYaw());
			}
			strike = approach(strike, mood() == STRIKING ? 1 : 0, 0.15F);
			hold = approach(hold, mood() == HOLDING ? 1 : 0, 0.25F);
		}
	}

	public float stroke(float partialTick) {
		return Mth.lerp(partialTick, oldStroke, stroke);
	}

	public float strike(float partialTick) {
		return Mth.lerp(partialTick, oldStrike, strike);
	}

	public float hold(float partialTick) {
		return Mth.lerp(partialTick, oldHold, hold);
	}
}
