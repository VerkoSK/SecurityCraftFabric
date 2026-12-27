package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.geforcemods.securitycraft.util.DisguiseUpdates;
import net.minecraft.world.level.block.entity.BlockEntity;

@Mixin(BlockEntity.class)
public class BlockEntityMixin {
	@Inject(method = "loadWithComponents", at = @At("TAIL"))
	private void securitycraft$updateDisguise(CallbackInfo ci) {
		DisguiseUpdates.update((BlockEntity) (Object) this);
	}
}
