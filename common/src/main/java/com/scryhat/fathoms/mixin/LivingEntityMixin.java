package com.scryhat.fathoms.mixin;

import com.scryhat.fathoms.Swimming;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Flippers and cold, for swimming forward. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@ModifyArg(method = "travelInWater", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"))
	private float scryhatfathoms$swim(float speed) {
		return speed * Swimming.speed((LivingEntity) (Object) this);
	}
}
