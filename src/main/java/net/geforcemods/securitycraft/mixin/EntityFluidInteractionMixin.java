package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.geforcemods.securitycraft.fluids.FakeFluids;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;

/** Vanilla looks for exactly its own water and lava and not for the fluid tags, so the fake fluids have to be counted as them here. */
@Mixin(EntityFluidInteraction.class)
public class EntityFluidInteractionMixin {
	@WrapOperation(method = { "isInFluid(Lnet/minecraft/resources/ResourceKey;)Z", "isEyeInFluid(Lnet/minecraft/resources/ResourceKey;)Z" }, at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/resources/ResourceKey;)Z"))
	private boolean securitycraft$countFakeFluids(Holder<Fluid> fluid, ResourceKey<Fluid> key, Operation<Boolean> original) {
		return original.call(fluid, key) || FakeFluids.imitates(fluid, key);
	}
}
