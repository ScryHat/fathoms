package com.scryhat.fathoms.mixin;

import com.scryhat.fathoms.Portals;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A Heart of the Sea wakes a portal. */
@Mixin(Item.class)
abstract class ItemMixin {
	@Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
	private void scryhatfathoms$wakePortal(UseOnContext context, CallbackInfoReturnable<InteractionResult> info) {
		InteractionResult result = Portals.useHeart(context);
		if (result != null) {
			info.setReturnValue(result);
		}
	}
}
