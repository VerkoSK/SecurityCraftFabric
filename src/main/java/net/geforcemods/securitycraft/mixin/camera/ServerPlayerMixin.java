package net.geforcemods.securitycraft.mixin.camera;

import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.phys.Vec3;

@Mixin(value = ServerPlayer.class, priority = 1100)
public abstract class ServerPlayerMixin {
	@Shadow
	public abstract Entity getCamera();

	/**
	 * Makes sure the server does not move the player mounting a camera to the camera's position
	 */
	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;absSnapTo(DDDFF)V"), require = 1)
	private boolean securitycraft$shouldMoveTo(ServerPlayer player, double x, double y, double z, float yaw, float pitch) {
		return !PlayerUtils.isPlayerMountedOnCamera(player);
	}

	/**
	 * Ensures that players in spectator mode are able to see players that are currently viewing a camera, because players
	 * that are spectating another entity are usually invisible for other spectators
	 */
	@Inject(method = "broadcastToPlayer", at = @At("HEAD"), cancellable = true)
	private void securitycraft$broadcastPlayerViewingCamera(ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
		if (getCamera() instanceof SecurityCamera && player.isSpectator())
			cir.setReturnValue(true);
	}

	@Inject(method = "teleportTo(DDD)V", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onPlayerTeleport(double x, double y, double z, CallbackInfo ci) {
		ServerPlayer self = (ServerPlayer) (Object) this;

		if (RiftStabilizerBlockEntity.onPotentialModdedTeleport(self, self.level(), new Vec3(x, y, z)))
			ci.cancel();
	}

	@Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onPlayerTeleportToLevelRelative(ServerLevel level, double x, double y, double z, Set<RelativeMovement> relativeMovements, float yRot, float xRot, CallbackInfoReturnable<Boolean> cir) {
		ServerPlayer self = (ServerPlayer) (Object) this;

		if (RiftStabilizerBlockEntity.onPotentialModdedTeleport(self, level, new Vec3(x, y, z)))
			cir.setReturnValue(false);
	}

	@Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onPlayerTeleportToLevel(ServerLevel level, double x, double y, double z, float yaw, float pitch, CallbackInfo ci) {
		ServerPlayer self = (ServerPlayer) (Object) this;

		if (RiftStabilizerBlockEntity.onPotentialModdedTeleport(self, level, new Vec3(x, y, z)))
			ci.cancel();
	}

	@WrapOperation(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V"))
	private void securitycraft$suppressInternalPlayerLevelTeleport(ServerPlayer player, ServerLevel level, double x, double y, double z, float yaw, float pitch, Operation<Void> original) {
		RiftStabilizerBlockEntity.pushModdedTeleportSuppression();

		try {
			original.call(player, level, x, y, z, yaw, pitch);
		}
		finally {
			RiftStabilizerBlockEntity.popModdedTeleportSuppression();
		}
	}

	@WrapOperation(method = "setCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z"))
	private boolean securitycraft$suppressCameraDismountTeleport(ServerPlayer player, ServerLevel level, double x, double y, double z, Set<RelativeMovement> relativeMovements, float yRot, float xRot, Operation<Boolean> original) {
		RiftStabilizerBlockEntity.pushModdedTeleportSuppression();

		try {
			return original.call(player, level, x, y, z, relativeMovements, yRot, xRot);
		}
		finally {
			RiftStabilizerBlockEntity.popModdedTeleportSuppression();
		}
	}
}
