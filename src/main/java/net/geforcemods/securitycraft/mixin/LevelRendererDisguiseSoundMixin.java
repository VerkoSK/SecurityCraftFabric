package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

/** Break sounds of disguised blocks. */
@Mixin(LevelEventHandler.class)
public class LevelRendererDisguiseSoundMixin {
	@Shadow
	@Final
	private ClientLevel level;

	@ModifyExpressionValue(method = "levelEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
	private BlockSoundSet securitycraft$disguisedBreakSound(BlockSoundSet original, @Local(argsOnly = true) BlockPos pos) {
		return IDisguisable.getDisguisedSounds(level, pos, original);
	}
}
