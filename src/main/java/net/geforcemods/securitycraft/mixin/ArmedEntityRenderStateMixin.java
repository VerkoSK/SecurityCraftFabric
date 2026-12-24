package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.geforcemods.securitycraft.items.TaserItem;
import net.geforcemods.securitycraft.renderers.TaserRenderStateExtension;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;

@Mixin(ArmedEntityRenderState.class)
public class ArmedEntityRenderStateMixin implements TaserRenderStateExtension {
	@Unique
	private boolean securitycraft$holdingTaser;

	@Override
	public boolean securitycraft$isHoldingTaser() {
		return securitycraft$holdingTaser;
	}

	@Override
	public void securitycraft$setHoldingTaser(boolean holdingTaser) {
		securitycraft$holdingTaser = holdingTaser;
	}

	@Inject(method = "extractArmedEntityRenderState", at = @At("TAIL"))
	private static void securitycraft$extractTaserState(LivingEntity entity, ArmedEntityRenderState state, ItemModelResolver itemModelResolver, float partialTick, CallbackInfo ci) {
		((TaserRenderStateExtension) state).securitycraft$setHoldingTaser(entity.getMainHandItem().getItem() instanceof TaserItem || entity.getOffhandItem().getItem() instanceof TaserItem);
	}
}
