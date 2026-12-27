package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedLightningRodBlock;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(PoiType.class)
public class PoiTypeMixin {
	@Inject(method = "is", at = @At("RETURN"), cancellable = true)
	private void securitycraft$includeReinforcedLightningRod(BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValue() && state.getBlock() instanceof ReinforcedLightningRodBlock && ((PoiType) (Object) this).matchingStates().contains(Blocks.LIGHTNING_ROD.weathering().unaffected().defaultBlockState()))
			cir.setReturnValue(true);
	}
}
