package net.geforcemods.securitycraft.mixin.reinforced;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Lets sugar cane grow on reinforced dirt and sand next to water. */
@Mixin(SugarCaneBlock.class)
public class SugarCaneBlockMixin {
	@Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
	private void securitycraft$askReinforcedSoil(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		BlockPos soilPos = pos.below();
		BlockState soil = level.getBlockState(soilPos);

		if (soil.getBlock() instanceof IReinforcedBlock reinforced) {
			Boolean decision = reinforced.canSustainPlant(soil, level, soilPos, state);

			if (decision != null)
				cir.setReturnValue(decision);
		}
	}
}
