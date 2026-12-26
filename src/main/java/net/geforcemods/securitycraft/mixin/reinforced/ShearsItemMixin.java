package net.geforcemods.securitycraft.mixin.reinforced;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.SCTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.block.state.BlockState;

/** Allows reinforced cobweb to be mined faster using shears. */
@Mixin(ShearsItem.class)
public class ShearsItemMixin {
	@Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
	private void securitycraft$allowShearsToMineReinforcedCobwebFaster(ItemStack stack, BlockState state, CallbackInfoReturnable<Float> cir) {
		if (state.is(SCTags.Blocks.REINFORCED_COBWEB))
			cir.setReturnValue(15.0F);
	}

	@Inject(method = "isCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
	private void securitycraft$setShearsAsCorrectToolForReinforcedCobweb(BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (state.is(SCTags.Blocks.REINFORCED_COBWEB))
			cir.setReturnValue(true);
	}
}
