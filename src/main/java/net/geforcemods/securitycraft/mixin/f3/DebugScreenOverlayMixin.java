package net.geforcemods.securitycraft.mixin.f3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.geforcemods.securitycraft.misc.F3Spoofer;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/** Shows the targeted block or fluid on the F3 screen as what it is disguised as, so that the player cannot see what it really is. */
@Mixin(DebugScreenOverlay.class)
public class DebugScreenOverlayMixin {
	@WrapOperation(method = "getSystemInformation", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState securitycraft$spoofBlockState(ClientLevel level, BlockPos pos, Operation<BlockState> original) {
		return F3Spoofer.spoofBlockState(original.call(level, pos), pos);
	}

	@WrapOperation(method = "getSystemInformation", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
	private FluidState securitycraft$spoofFluidState(ClientLevel level, BlockPos pos, Operation<FluidState> original) {
		return F3Spoofer.spoofFluidState(original.call(level, pos));
	}
}
