package net.geforcemods.securitycraft.mixin.f3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.geforcemods.securitycraft.misc.F3Spoofer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * BetterF3's replacement of the targeted block/fluid text shows the disguised block/fluid too, so that the player
 * cannot see the actual block
 */
@Pseudo
@Mixin(targets = "me.cominixo.betterf3.modules.TargetModule", remap = false)
public class BetterF3TargetModuleMixin {
	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", remap = true), remap = false)
	private BlockState securitycraft$spoofBlockState(ClientLevel level, BlockPos pos, Operation<BlockState> original) {
		return F3Spoofer.spoofBlockState(original.call(level, pos), pos);
	}

	@WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;", remap = true), remap = false)
	private FluidState securitycraft$spoofFluidState(ClientLevel level, BlockPos pos, Operation<FluidState> original) {
		return F3Spoofer.spoofFluidState(original.call(level, pos));
	}
}
