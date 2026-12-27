package net.geforcemods.securitycraft.mixin.reinforced;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Makes reinforced prismarine and sea lanterns count as conduit frame blocks. */
@Mixin(ConduitBlockEntity.class)
public class ConduitBlockEntityMixin {
	@WrapOperation(method = "updateShape", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
	private static boolean securitycraft$acceptReinforcedFrame(BlockState state, Block block, Operation<Boolean> original) {
		return original.call(state, block) || state.getBlock() instanceof IReinforcedBlock reinforced && reinforced.getVanillaBlock() == block;
	}
}
