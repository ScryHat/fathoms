package com.scryhat.fathoms.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.scryhat.fathoms.DivingPiece;
import com.scryhat.fathoms.Setting;
import com.scryhat.fathoms.Swimming;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Flippers and cold, for swimming forward, and the air that a mask saves. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@ModifyArg(method = "travelInWater", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"))
	private float scryhatfathoms$swim(float speed) {
		return speed * Swimming.speed((LivingEntity) (Object) this);
	}

	@ModifyReturnValue(method = "decreaseAirSupply", at = @At("RETURN"))
	private int scryhatfathoms$saveAir(int left, @Local(argsOnly = true) int before) {
		LivingEntity entity = (LivingEntity) (Object) this;
		return left < before && DivingPiece.MASK.isWornBy(entity) && entity.getRandom().nextFloat() < Setting.KELP_AIR.part() ? before : left;
	}
}
