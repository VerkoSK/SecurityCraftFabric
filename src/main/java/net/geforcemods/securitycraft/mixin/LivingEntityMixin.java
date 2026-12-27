package net.geforcemods.securitycraft.mixin;

import java.util.function.Predicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedScaffoldingBlock;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@Inject(method = "onClimbable", at = @At("RETURN"), cancellable = true)
	private void securitycraft$checkReinforcedScaffoldingClimbable(CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue()) {
			LivingEntity self = (LivingEntity) (Object) this;
			BlockState inBlock = self.getInBlockState();

			if (inBlock.getBlock() instanceof ReinforcedScaffoldingBlock scaffolding && !scaffolding.ownsScaffolding(self.level(), self.blockPosition(), self))
				cir.setReturnValue(false);
		}
	}

	@WrapOperation(method = "handleOnClimbable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
	private boolean securitycraft$isReinforcedScaffolding(BlockState state, Object block, Operation<Boolean> original) {
		if (original.call(state, block))
			return true;

		if (block == Blocks.SCAFFOLDING && state.getBlock() instanceof ReinforcedScaffoldingBlock scaffolding) {
			LivingEntity self = (LivingEntity) (Object) this;

			return scaffolding.ownsScaffolding(self.level(), self.blockPosition(), self);
		}

		return false;
	}

	@Inject(method = "randomTeleport(DDDZLjava/util/function/Predicate;)Z", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onRandomTeleport(double x, double y, double z, boolean broadcastTeleport, Predicate<BlockState> blacklist, CallbackInfoReturnable<Boolean> cir) {
		LivingEntity self = (LivingEntity) (Object) this;

		if (RiftStabilizerBlockEntity.onPotentialModdedTeleport(self, self.level(), new Vec3(x, y, z)))
			cir.setReturnValue(false);
	}

	@WrapOperation(method = "randomTeleport(DDDZLjava/util/function/Predicate;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;checkPositionAndTeleport(DDDZLjava/util/function/Predicate;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;)Z"))
	private boolean securitycraft$suppressInternalRandomTeleport(LivingEntity entity, double x, double y, double z, boolean broadcastTeleport, Predicate<BlockState> blacklist, BlockState blockState, Level level, Operation<Boolean> original) {
		RiftStabilizerBlockEntity.pushModdedTeleportSuppression();

		try {
			return original.call(entity, x, y, z, broadcastTeleport, blacklist, blockState, level);
		}
		finally {
			RiftStabilizerBlockEntity.popModdedTeleportSuppression();
		}
	}
}
