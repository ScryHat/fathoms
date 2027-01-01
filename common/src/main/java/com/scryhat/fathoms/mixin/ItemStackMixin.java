package com.scryhat.fathoms.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.scryhat.fathoms.DivingSuit;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A worn out metal suit stays, so that it can be repaired. */
@Mixin(ItemStack.class)
abstract class ItemStackMixin {
	@Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At("HEAD"),
			cancellable = true)
	private void scryhatfathoms$keep(CallbackInfo info, @Local(argsOnly = true) int damage) {
		if (DivingSuit.wouldBreak((ItemStack) (Object) this, damage)) {
			info.cancel();
		}
	}
}
