package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.geforcemods.securitycraft.recipe.ReinforcerRecipe;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;

@Mixin(ResultSlot.class)
public class ResultSlotMixin {
	/** Lets the reinforcer crafting recipes know which player takes the result, so the tool is damaged like a tool in the player's hand. */
	@Inject(method = "onTake", at = @At("HEAD"))
	private void securitycraft$setCraftingPlayer(Player player, ItemStack stack, CallbackInfo ci) {
		ReinforcerRecipe.CRAFTING_PLAYER.set(player);
	}

	@Inject(method = "onTake", at = @At("RETURN"))
	private void securitycraft$clearCraftingPlayer(Player player, ItemStack stack, CallbackInfo ci) {
		ReinforcerRecipe.CRAFTING_PLAYER.remove();
	}
}
