package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.items.BlockReinforcerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/** Mending must not be applied to the consumable block reinforcer. */
@Mixin(Enchantment.class)
public class EnchantmentMixin {
	@Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
	private void securitycraft$disallowMendingOnReinforcer(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this == Enchantments.MENDING && stack.getItem() instanceof BlockReinforcerItem)
			cir.setReturnValue(false);
	}
}
