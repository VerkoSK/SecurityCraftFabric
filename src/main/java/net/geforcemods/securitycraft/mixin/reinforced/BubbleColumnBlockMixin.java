package net.geforcemods.securitycraft.mixin.reinforced;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedMagmaBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedSoulSandBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(BubbleColumnBlock.class)
public class BubbleColumnBlockMixin {
	@Inject(method = "getColumnState", at = @At("HEAD"), cancellable = true)
	private static void securitycraft$getReinforcedColumnState(BlockState blockState, CallbackInfoReturnable<BlockState> cir) {
		if (blockState.getBlock() instanceof ReinforcedSoulSandBlock)
			cir.setReturnValue(Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, false));
		else if (blockState.getBlock() instanceof ReinforcedMagmaBlock)
			cir.setReturnValue(Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, true));
	}

	@Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
	private void securitycraft$canSurviveOnReinforced(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		BlockState below = level.getBlockState(pos.below());

		if (below.getBlock() instanceof ReinforcedSoulSandBlock || below.getBlock() instanceof ReinforcedMagmaBlock)
			cir.setReturnValue(true);
	}
}
