package net.geforcemods.securitycraft.mixin.potion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.misc.FakeLiquidBrewing;
import net.minecraft.world.item.ItemStack;

/** Allows water and lava buckets into the bottle slots of the brewing stand menu */
@Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$PotionSlot")
public class BrewingStandPotionSlotMixin {
	@Inject(method = "mayPlaceItem", at = @At("HEAD"), cancellable = true)
	private static void securitycraft$allowBuckets(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (FakeLiquidBrewing.isInput(stack))
			cir.setReturnValue(true);
	}
}
