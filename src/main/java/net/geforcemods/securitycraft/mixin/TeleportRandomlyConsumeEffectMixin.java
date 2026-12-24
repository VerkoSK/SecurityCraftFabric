package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity.TeleportationType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

@Mixin(TeleportRandomlyConsumeEffect.class)
public class TeleportRandomlyConsumeEffectMixin {
	@WrapOperation(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;randomTeleport(DDDZLnet/minecraft/tags/TagKey;)Z"))
	private boolean securitycraft$onChorusFruitTeleport(LivingEntity entity, double targetX, double targetY, double targetZ, boolean broadcastTeleport, TagKey<Block> blacklist, Operation<Boolean> original, @Share("teleportBlocked") LocalBooleanRef teleportBlocked) {
		if (RiftStabilizerBlockEntity.onEntityTeleport(entity, entity.position(), new Vec3(targetX, targetY, targetZ), TeleportationType.CHORUS_FRUIT)) {
			teleportBlocked.set(true);
			return false;
		}

		return original.call(entity, targetX, targetY, targetZ, broadcastTeleport, blacklist);
	}

	@Inject(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;randomTeleport(DDDZLnet/minecraft/tags/TagKey;)Z", shift = At.Shift.AFTER), cancellable = true)
	private void securitycraft$stopChorusFruitLoopIfBlocked(Level level, ItemStack stack, LivingEntity entity, CallbackInfoReturnable<Boolean> cir, @Share("teleportBlocked") LocalBooleanRef teleportBlocked) {
		if (teleportBlocked.get()) {
			teleportBlocked.set(false);
			cir.setReturnValue(false);
		}
	}
}
