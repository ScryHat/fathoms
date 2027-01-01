package com.scryhat.fathoms.mixin;

import com.scryhat.fathoms.DivingSuit;
import com.scryhat.fathoms.Portals;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A Heart of the Sea wakes a portal, and metal repairs the suit that someone wears. */
@Mixin(Item.class)
abstract class ItemMixin {
	@Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
	private void scryhatfathoms$wakePortal(UseOnContext context, CallbackInfoReturnable<InteractionResult> info) {
		InteractionResult result = Portals.useHeart(context);
		if (result != null) {
			info.setReturnValue(result);
		}
	}

	@Inject(method = "use", at = @At("HEAD"), cancellable = true)
	private void scryhatfathoms$repairSuit(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
		InteractionResult result = DivingSuit.repair(player, player.getItemInHand(hand));
		if (result != null) {
			info.setReturnValue(result);
		}
	}
}
