package net.geforcemods.securitycraft.mixin.reinforced;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedObsidianBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.portal.PortalShape;

@Mixin(PortalShape.class)
public class PortalShapeMixin {
	@Shadow
	@Final
	@Mutable
	private static BlockBehaviour.StatePredicate FRAME;

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void securitycraft$allowReinforcedObsidianFrame(CallbackInfo ci) {
		BlockBehaviour.StatePredicate original = FRAME;

		FRAME = (state, level, pos) -> original.test(state, level, pos) || state.getBlock() instanceof ReinforcedObsidianBlock;
	}
}
