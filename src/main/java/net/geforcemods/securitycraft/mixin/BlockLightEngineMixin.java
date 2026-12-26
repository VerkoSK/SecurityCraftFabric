package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.util.DisguiseUpdates;
import net.minecraft.world.level.lighting.BlockLightEngine;

/** Lets disguised blocks emit the light of their disguise. */
@Mixin(BlockLightEngine.class)
public abstract class BlockLightEngineMixin {
	@ModifyExpressionValue(method = "getEmission", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I"))
	private int securitycraft$disguiseLight(int original, @Local(argsOnly = true) long pos) {
		int disguiseLight = DisguiseUpdates.getLight(((LightEngineChunkSourceAccessor) this).securitycraft$getChunkSource().getLevel(), pos);

		return disguiseLight > 0 ? disguiseLight : original;
	}
}
