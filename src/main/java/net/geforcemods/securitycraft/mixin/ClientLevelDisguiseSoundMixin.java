package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SoundType;

/** Mining a disguised block sounds like the block it looks like */
@Mixin(ClientLevel.class)
public class ClientLevelDisguiseSoundMixin {
	@ModifyExpressionValue(method = "playBreakingSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
	private SoundType securitycraft$disguisedHitSound(SoundType original, @Local(argsOnly = true) BlockPos pos) {
		return IDisguisable.getDisguisedSoundType((ClientLevel) (Object) this, pos, original);
	}
}
