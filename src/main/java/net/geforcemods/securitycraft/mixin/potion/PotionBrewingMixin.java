package net.geforcemods.securitycraft.mixin.potion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.misc.FakeLiquidBrewing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;

/** Adds the fake liquid recipes, which vanilla cannot express because their input is not a potion */
@Mixin(PotionBrewing.class)
public class PotionBrewingMixin {
	@Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
	private static void securitycraft$isFakeLiquidIngredient(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (FakeLiquidBrewing.isIngredient(stack))
			cir.setReturnValue(true);
	}

	@Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
	private static void securitycraft$hasFakeLiquidMix(ItemStack input, ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
		if (!FakeLiquidBrewing.getOutput(input, ingredient).isEmpty())
			cir.setReturnValue(true);
	}

	@Inject(method = "mix", at = @At("HEAD"), cancellable = true)
	private static void securitycraft$mixFakeLiquid(ItemStack ingredient, ItemStack input, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack output = FakeLiquidBrewing.getOutput(input, ingredient);

		if (!output.isEmpty())
			cir.setReturnValue(output);
	}
}
