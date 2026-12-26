package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedScaffoldingBlock;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@Inject(method = "onClimbable", at = @At("RETURN"), cancellable = true)
	private void securitycraft$checkReinforcedScaffoldingClimbable(CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue()) {
			LivingEntity self = (LivingEntity) (Object) this;
			BlockState inBlock = self.getFeetBlockState();

			if (inBlock.getBlock() instanceof ReinforcedScaffoldingBlock scaffolding && !scaffolding.ownsScaffolding(self.level(), self.blockPosition(), self))
				cir.setReturnValue(false);
		}
	}

	@WrapOperation(method = "handleOnClimbable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
	private boolean securitycraft$isReinforcedScaffolding(BlockState state, Block block, Operation<Boolean> original) {
		if (original.call(state, block))
			return true;

		if (block == Blocks.SCAFFOLDING && state.getBlock() instanceof ReinforcedScaffoldingBlock scaffolding) {
			LivingEntity self = (LivingEntity) (Object) this;

			return scaffolding.ownsScaffolding(self.level(), self.blockPosition(), self);
		}

		return false;
	}

	@Inject(method = "randomTeleport", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onRandomTeleport(double x, double y, double z, boolean broadcastTeleport, CallbackInfoReturnable<Boolean> cir) {
		LivingEntity self = (LivingEntity) (Object) this;

		if (RiftStabilizerBlockEntity.onPotentialModdedTeleport(self, self.level(), new Vec3(x, y, z)))
			cir.setReturnValue(false);
	}

	@WrapOperation(method = "randomTeleport", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;teleportTo(DDD)V"))
	private void securitycraft$suppressInternalRandomTeleport(LivingEntity entity, double x, double y, double z, Operation<Void> original) {
		RiftStabilizerBlockEntity.pushModdedTeleportSuppression();

		try {
			original.call(entity, x, y, z);
		}
		finally {
			RiftStabilizerBlockEntity.popModdedTeleportSuppression();
		}
	}
}
