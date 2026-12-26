package net.geforcemods.securitycraft.mixin.reinforced;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Lets cacti grow on reinforced sand only, out of all reinforced blocks. */
@Mixin(CactusBlock.class)
public class CactusBlockMixin {
	@Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
	private void securitycraft$askReinforcedSoil(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		BlockPos soilPos = pos.below();
		BlockState soil = level.getBlockState(soilPos);

		if (soil.getBlock() instanceof IReinforcedBlock reinforced) {
			Boolean decision = reinforced.canSustainPlant(soil, level, soilPos, state);

			if (decision == null)
				return;

			for (Direction direction : Direction.Plane.HORIZONTAL) {
				BlockPos sidePos = pos.relative(direction);

				if (level.getBlockState(sidePos).isSolid() || level.getFluidState(sidePos).is(FluidTags.LAVA))
					return; //vanilla rejects the position itself
			}

			cir.setReturnValue(decision && !level.getBlockState(pos.above()).liquid());
		}
	}
}
