package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.block.SoundType;

/** Horse step sounds on disguised blocks. */
@Mixin(AbstractHorse.class)
public class AbstractHorseDisguiseSoundMixin {
	@ModifyExpressionValue(method = "playStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
	private SoundType securitycraft$disguisedSound(SoundType original, @Local(argsOnly = true) BlockPos pos) {
		return IDisguisable.getDisguisedSoundType(((AbstractHorse) (Object) this).level(), pos, original);
	}
}
