package com.scryhat.fathoms.mixin;

import com.scryhat.fathoms.Depths;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The game puts lava below y -54 in every dimension. The ocean is water all the way down. */
@Mixin(NoiseBasedChunkGenerator.class)
abstract class NoiseBasedChunkGeneratorMixin {
	@Inject(method = "createFluidPicker", at = @At("HEAD"), cancellable = true)
	private static void scryhatfathoms$onlyWater(NoiseGeneratorSettings settings, CallbackInfoReturnable<Aquifer.FluidPicker> result) {
		if (settings.seaLevel() == Depths.SEA_LEVEL && settings.noiseSettings().minY() == Depths.MIN_Y) {
			Aquifer.FluidStatus sea = new Aquifer.FluidStatus(settings.seaLevel(), settings.defaultFluid());
			result.setReturnValue((x, y, z) -> sea);
		}
	}
}
