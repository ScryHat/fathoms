package com.scryhat.fathoms.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.scryhat.fathoms.DivingPiece;
import com.scryhat.fathoms.DivingSuit;
import com.scryhat.fathoms.Setting;
import com.scryhat.fathoms.Swimming;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Flippers and cold, for swimming forward, and the air that a mask saves. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@Shadow
	protected abstract void jumpOutOfFluid(double oldY);

	/** In a metal suit people sink, walk and rise instead of swimming. */
	@Inject(method = "travelInWater", at = @At("HEAD"), cancellable = true)
	private void scryhatfathoms$walk(Vec3 input, double gravity, boolean falling, double oldY, CallbackInfo info) {
		LivingEntity entity = (LivingEntity) (Object) this;
		DivingSuit suit = entity instanceof Player ? DivingSuit.wornBy(entity) : null;
		if (suit != null) {
			suit.walk(entity, input);
			jumpOutOfFluid(oldY);
			info.cancel();
		}
	}

	@Inject(method = {"jumpInLiquid", "goDownInWater"}, at = @At("HEAD"), cancellable = true)
	private void scryhatfathoms$dontPaddle(CallbackInfo info) {
		if (DivingSuit.isHeavy((LivingEntity) (Object) this)) {
			info.cancel();
		}
	}

	/** A worn out suit stays, so that it can be repaired. */
	@WrapWithCondition(method = "doHurtEquipment", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
	private boolean scryhatfathoms$keep(ItemStack stack, int damage, LivingEntity entity, EquipmentSlot slot) {
		return !DivingSuit.wouldBreak(stack, damage);
	}

	@ModifyReturnValue(method = "increaseAirSupply", at = @At("RETURN"))
	private int scryhatfathoms$fillTank(int air) {
		LivingEntity entity = (LivingEntity) (Object) this;
		return Math.min(air + DivingSuit.refill(entity), entity.getMaxAirSupply());
	}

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
