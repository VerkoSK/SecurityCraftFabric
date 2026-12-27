package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

/** Step sounds of disguised blocks. */
@Mixin(Entity.class)
public class EntityDisguiseSoundMixin {
	@ModifyExpressionValue(method = "playStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
	private BlockSoundSet securitycraft$disguisedStepSound(BlockSoundSet original, @Local(argsOnly = true) BlockPos pos) {
		return IDisguisable.getDisguisedSounds(((Entity) (Object) this).level(), pos, original);
	}

	//the block that is muffled by another one is always the one being stood on
	@ModifyExpressionValue(method = "playMuffledStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
	private BlockSoundSet securitycraft$disguisedMuffledSound(BlockSoundSet original, @Local(argsOnly = true) BlockState state) {
		Entity entity = (Entity) (Object) this;
		BlockPos pos = entity.getOnPos();

		return entity.level().getBlockState(pos) == state ? IDisguisable.getDisguisedSounds(entity.level(), pos, original) : original;
	}
}
