package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity.TeleportationType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.phys.Vec3;

@Mixin(Shulker.class)
public class ShulkerMixin {
	@Inject(method = "teleportSomewhere", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Shulker;unRide()V"), cancellable = true)
	private void securitycraft$onShulkerTeleport(CallbackInfoReturnable<Boolean> cir, @Local(ordinal = 1) BlockPos targetPos) {
		Shulker self = (Shulker) (Object) this;

		if (RiftStabilizerBlockEntity.onEntityTeleport(self, self.position(), new Vec3(targetPos.getX(), targetPos.getY(), targetPos.getZ()), TeleportationType.SHULKER))
			cir.setReturnValue(false);
	}
}
