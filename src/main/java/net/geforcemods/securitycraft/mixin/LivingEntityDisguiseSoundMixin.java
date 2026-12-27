package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

/** Fall sounds of disguised blocks. */
@Mixin(LivingEntity.class)
public class LivingEntityDisguiseSoundMixin {
	@ModifyExpressionValue(method = "playBlockFallSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
	private BlockSoundSet securitycraft$disguisedSound(BlockSoundSet original, @Local(ordinal = 0) int x, @Local(ordinal = 1) int y, @Local(ordinal = 2) int z) {
		return IDisguisable.getDisguisedSounds(((LivingEntity) (Object) this).level(), new BlockPos(x, y, z), original);
	}
}
