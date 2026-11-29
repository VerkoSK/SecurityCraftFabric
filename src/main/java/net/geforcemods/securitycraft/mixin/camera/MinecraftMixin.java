package net.geforcemods.securitycraft.mixin.camera;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.geforcemods.securitycraft.SecurityCraftClient;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

@Mixin(value = Minecraft.class, priority = 1100)
public class MinecraftMixin {
	/**
	 * Disallows players from pressing F5 (by default) to change to third person while being mounted to a camera
	 */
	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;setCameraType(Lnet/minecraft/client/CameraType;)V"))
	private void securitycraft$preventCameraSwitching(Options options, CameraType newType, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original) {
		if (!SecurityCraftClient.isPlayerMountedOnCamera())
			original.call(options, newType);
	}

	/**
	 * Renders the frame camera feeds right after the normal frame, where Forge fires the end of its render tick event
	 */
	@org.spongepowered.asm.mixin.injection.Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render(FJZ)V", shift = At.Shift.AFTER))
	private void securitycraft$renderFrameFeeds(boolean renderLevel, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		net.geforcemods.securitycraft.entity.camera.FrameFeedHandler.onRenderFramePost(((Minecraft) (Object) this).getFrameTime());
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onStartUseItem(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		if (SecurityCraftClient.isPlayerMountedOnCamera()) {
			Minecraft mc = (Minecraft) (Object) this;
			if (mc.player != null) {
				for (net.minecraft.world.InteractionHand hand : net.minecraft.world.InteractionHand.values()) {
					if (mc.player.getItemInHand(hand).is(net.geforcemods.securitycraft.SCContent.CAMERA_MONITOR))
						net.geforcemods.securitycraft.SCContent.CAMERA_MONITOR.use(mc.level, mc.player, hand);
				}
			}
			ci.cancel();
		}
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onStartAttack(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
		if (SecurityCraftClient.isPlayerMountedOnCamera()) {
			cir.setReturnValue(false);
		}
	}
}
