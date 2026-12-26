package net.geforcemods.securitycraft.mixin.potion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.misc.FakeLiquidBrewing;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;

/** Allows hoppers to put water and lava buckets into the bottle slots of a brewing stand */
@Mixin(BrewingStandBlockEntity.class)
public class BrewingStandBlockEntityMixin {
	@Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
	private void securitycraft$allowBuckets(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (slot < 3 && FakeLiquidBrewing.isInput(stack) && ((Container) this).getItem(slot).isEmpty())
			cir.setReturnValue(true);
	}
}
