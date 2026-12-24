package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity.TeleportationType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;

@Mixin(ThrownEnderpearl.class)
public class ThrownEnderpearlMixin {
	@Inject(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/throwableitemprojectile/ThrownEnderpearl;oldPosition()Lnet/minecraft/world/phys/Vec3;"), cancellable = true)
	private void securitycraft$onEnderPearlHit(HitResult result, CallbackInfo ci) {
		ThrownEnderpearl self = (ThrownEnderpearl) (Object) this;
		Entity owner = self.getOwner();

		if (owner != null && (!(owner instanceof ServerPlayer player) || player.connection.isAcceptingMessages())) {
			if (RiftStabilizerBlockEntity.onEntityTeleport(owner, owner.level(), owner.position(), self.level(), self.oldPosition(), TeleportationType.ENDER_PEARL)) {
				self.discard();
				ci.cancel();
			}
		}
	}
}
