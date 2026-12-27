package net.geforcemods.securitycraft.mixin;

import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.fluids.FakeFluids;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.phys.Vec3;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "teleportTo(DDD)V", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onEntityTeleport(double x, double y, double z, CallbackInfo ci) {
		Entity self = (Entity) (Object) this;

		if (RiftStabilizerBlockEntity.onPotentialModdedTeleport(self, self.level(), new Vec3(x, y, z)))
			ci.cancel();
	}

	@Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FFZ)Z", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onEntityTeleportToLevel(ServerLevel level, double x, double y, double z, Set<Relative> relativeMovements, float yRot, float xRot, boolean setCamera, CallbackInfoReturnable<Boolean> cir) {
		Entity self = (Entity) (Object) this;

		if (RiftStabilizerBlockEntity.onPotentialModdedTeleport(self, level, new Vec3(x, y, z)))
			cir.setReturnValue(false);
	}

	@WrapOperation(method = { "dismountTo", "teleportRelative" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;teleportTo(DDD)V"))
	private void securitycraft$suppressVanillaInternalTeleport(Entity entity, double x, double y, double z, Operation<Void> original) {
		RiftStabilizerBlockEntity.pushModdedTeleportSuppression();

		try {
			original.call(entity, x, y, z);
		}
		finally {
			RiftStabilizerBlockEntity.popModdedTeleportSuppression();
		}
	}

	@WrapOperation(method = "onEnterFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/resources/ResourceKey;)Z"))
	private boolean securitycraft$splashInFakeWater(Holder<Fluid> fluid, ResourceKey<Fluid> key, Operation<Boolean> original) {
		return original.call(fluid, key) || FakeFluids.imitates(fluid, key);
	}

	@Inject(method = "removeVehicle()V", at = @At("HEAD"), cancellable = true)
	private void securitycraft$preventReinforcedFloorGlitching(CallbackInfo ci) {
		Entity self = (Entity) (Object) this;

		if (ConfigHandler.preventReinforcedFloorGlitching && self.getVehicle() instanceof Boat boat && self instanceof Player player && !player.getAbilities().invulnerable) {
			Vec3 incorrectDismountLocation = new Vec3(boat.getX(), boat.getBoundingBox().maxY, boat.getZ());
			Vec3 dismountLocation = boat.getDismountLocationForPassenger(player);
			Vec3 newCenterPos = dismountLocation.add(0.0F, player.getBbHeight() / 2, 0.0F);
			Vec3 newEyePos = dismountLocation.add(0.0F, player.getEyeHeight(), 0.0F);

			if (dismountLocation.equals(incorrectDismountLocation) && (BlockUtils.isInsideUnownedReinforcedBlocks(player.level(), player, newEyePos, player.getBbWidth()) || BlockUtils.isInsideUnownedReinforcedBlocks(player.level(), player, newCenterPos, player.getBbWidth()))) {
				float oldYRot = player.getYRot();

				player.setYRot(boat.getYRot() + 180.0F % 360.0F);
				dismountLocation = boat.getDismountLocationForPassenger(player);
				player.setYRot(oldYRot);

				if (!dismountLocation.equals(incorrectDismountLocation))
					player.setPos(dismountLocation);
				else
					ci.cancel();
			}
		}
	}
}
