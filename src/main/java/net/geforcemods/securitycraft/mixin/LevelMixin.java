package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.blocks.AlarmBlock;
import net.geforcemods.securitycraft.util.PlacementCapture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(Level.class)
public class LevelMixin {
	@Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("RETURN"))
	private void securitycraft$capturePlacement(BlockPos pos, BlockState state, int flags, int recursionLeft, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue())
			PlacementCapture.onBlockChanged((Level) (Object) this, pos);
	}

	//an alarm also updates when the comparator output of a neighbor changes
	@Inject(method = "updateNeighbourForOutputSignal", at = @At("HEAD"))
	private void securitycraft$updateAlarms(BlockPos pos, Block block, CallbackInfo ci) {
		Level level = (Level) (Object) this;

		for (Direction direction : Direction.values()) {
			BlockPos neighbor = pos.relative(direction);

			if (level.hasChunkAt(neighbor)) {
				BlockState state = level.getBlockState(neighbor);

				if (state.getBlock() instanceof AlarmBlock alarm)
					alarm.onNeighborChange(state, level, neighbor, pos);
			}
		}
	}
}
