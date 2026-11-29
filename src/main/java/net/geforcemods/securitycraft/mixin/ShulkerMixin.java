package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity.TeleportationType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

@Mixin(Shulker.class)
public class ShulkerMixin {
	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "teleportSomewhere", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;noCollision(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Z"))
	private boolean securitycraft$onShulkerTeleport(Level level, Entity entity, AABB aabb, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> original) {
		if (!original.call(level, entity, aabb))
			return false;

		return !RiftStabilizerBlockEntity.onEntityTeleport(entity, entity.position(), aabb.getCenter(), TeleportationType.SHULKER);
	}
}
