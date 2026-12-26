package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SoundType;

/** Fall sounds of disguised blocks. */
@Mixin(LivingEntity.class)
public class LivingEntityDisguiseSoundMixin {
	@ModifyExpressionValue(method = "playBlockFallSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
	private SoundType securitycraft$disguisedSound(SoundType original, @Local BlockPos pos) {
		return IDisguisable.getDisguisedSoundType(((LivingEntity) (Object) this).level(), pos, original);
	}
}
