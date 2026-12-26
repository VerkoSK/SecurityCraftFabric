package net.geforcemods.securitycraft.mixin.camera;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.SCContent;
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

	/**
	 * With camera reset tracing enabled, a camera entity reset away from a mounted Security Camera is reported in
	 * chat and its stacktrace logged, to find another mod that may be responsible for it
	 */
	@Inject(method = "setCameraEntity", at = @At("HEAD"))
	private void securitycraft$onSetCameraEntity(net.minecraft.world.entity.Entity newCameraEntity, CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;

		if (net.geforcemods.securitycraft.SCClientConfig.debugCameraResetTracing && mc.cameraEntity instanceof net.geforcemods.securitycraft.entity.camera.SecurityCamera && !(newCameraEntity instanceof net.geforcemods.securitycraft.entity.camera.SecurityCamera)) {
			StackTraceElement[] stacktrace = StackWalker.getInstance().walk(frames -> frames.skip(1).map(StackWalker.StackFrame::toStackTraceElement).toArray(StackTraceElement[]::new)); //0 is this mixin, 1 is setCameraEntity
			Exception exception = new Exception();
			long millisSinceLastMount = net.geforcemods.securitycraft.entity.camera.CameraController.getMillisSinceLastMount();

			net.geforcemods.securitycraft.util.PlayerUtils.sendMessageToPlayer(mc.player, net.geforcemods.securitycraft.util.Utils.localize(SCContent.SECURITY_CAMERA.getDescriptionId()), net.geforcemods.securitycraft.util.Utils.localize("messages.securitycraft:security_camera.camera_reset_detected", millisSinceLastMount), net.minecraft.ChatFormatting.RED);
			net.geforcemods.securitycraft.SecurityCraft.LOGGER.warn("Detected camera entity reset {}ms after the camera was mounted. If this time interval is very short, a mod incompatibility could be at fault. See stacktrace below for potential culprits", millisSinceLastMount);
			exception.setStackTrace(stacktrace);
			exception.printStackTrace();
		}
	}

	/**
	 * Camera feeds and cached camera chunks belong to one level and are dropped when the client switches to another
	 */
	@Inject(method = "setLevel", at = @At("HEAD"))
	private void securitycraft$onLevelUnload(CallbackInfo ci) {
		if (((Minecraft) (Object) this).level != null) {
			net.geforcemods.securitycraft.entity.camera.FrameFeedHandler.removeAllFeeds();
			net.geforcemods.securitycraft.entity.camera.CameraClientChunkCacheExtension.clear();
			net.geforcemods.securitycraft.entity.camera.CameraViewAreaExtension.clear();
		}
	}

	@Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onStartUseItem(CallbackInfo ci) {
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

	@Inject(method = "pickBlock", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onPickBlock(CallbackInfo ci) {
		if (SecurityCraftClient.isPlayerMountedOnCamera())
			ci.cancel();
	}

	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onStartAttack(CallbackInfoReturnable<Boolean> cir) {
		if (SecurityCraftClient.isPlayerMountedOnCamera()) {
			cir.setReturnValue(false);
		}
	}
}
