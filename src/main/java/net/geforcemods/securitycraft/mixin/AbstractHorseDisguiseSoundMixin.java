package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

/** Horse step sounds on disguised blocks. */
@Mixin(AbstractHorse.class)
public class AbstractHorseDisguiseSoundMixin {
	@ModifyExpressionValue(method = "playStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundsAsHolder(Lnet/minecraft/world/level/LevelReader;)Ljava/util/Optional;"))
	private Optional<Holder<BlockSoundSet>> securitycraft$disguisedSound(Optional<Holder<BlockSoundSet>> original, @Local(argsOnly = true) BlockPos pos) {
		Level level = ((AbstractHorse) (Object) this).level();
		BlockState state = level.getBlockState(pos);

		if (state.getBlock() instanceof IDisguisable) {
			BlockState disguisedState = IDisguisable.getDisguisedStateOrDefault(state, level, pos);

			if (disguisedState.getBlock() != state.getBlock())
				return disguisedState.getSoundsAsHolder(level);
		}

		return original;
	}
}
