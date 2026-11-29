package net.geforcemods.securitycraft.mixin.camera;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@Shadow
	protected abstract boolean isControlledCamera();

	/**
	 * Fixes players mounted to cameras not sending movement packets to the server, which causes them to be immovable from
	 * the server's perspective
	 */
	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isControlledCamera()Z"))
	private boolean securitycraft$onIsControlledCamera(LocalPlayer player, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> original) {
		if (PlayerUtils.isPlayerMountedOnCamera(player))
			return true;

		return original.call(player);
	}
}
