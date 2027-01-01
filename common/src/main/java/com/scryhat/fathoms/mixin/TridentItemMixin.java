package com.scryhat.fathoms.mixin;

import com.scryhat.fathoms.DivingSuit;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A metal suit is too heavy for Riptide. */
@Mixin(TridentItem.class)
abstract class TridentItemMixin {
	@Inject(method = "use", at = @At("HEAD"), cancellable = true)
	private void scryhatfathoms$stay(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
		if (DivingSuit.isHeavy(player) && EnchantmentHelper.getTridentSpinAttackStrength(player.getItemInHand(hand), player) > 0) {
			if (!level.isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.scryhatfathoms.suit.riptide"));
			}
			info.setReturnValue(InteractionResult.FAIL);
		}
	}
}
