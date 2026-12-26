package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/** Step sounds of disguised blocks. */
@Mixin(Entity.class)
public class EntityDisguiseSoundMixin {
	@ModifyExpressionValue(method = "playStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
	private SoundType securitycraft$disguisedStepSound(SoundType original, @Local(argsOnly = true) BlockPos pos) {
		return IDisguisable.getDisguisedSoundType(((Entity) (Object) this).level(), pos, original);
	}

	//the block that is muffled by another one is always the one being stood on
	@ModifyExpressionValue(method = "playMuffledStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
	private SoundType securitycraft$disguisedMuffledSound(SoundType original, @Local(argsOnly = true) BlockState state) {
		Entity entity = (Entity) (Object) this;
		BlockPos pos = entity.getOnPos();

		return entity.level().getBlockState(pos) == state ? IDisguisable.getDisguisedSoundType(entity.level(), pos, original) : original;
	}
}
