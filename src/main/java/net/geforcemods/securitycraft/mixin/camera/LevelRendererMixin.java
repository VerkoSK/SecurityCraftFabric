package net.geforcemods.securitycraft.mixin.camera;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import net.geforcemods.securitycraft.compat.ium.IumCompat;
import net.geforcemods.securitycraft.entity.camera.CameraViewAreaExtension;
import net.geforcemods.securitycraft.entity.camera.FrameFeedHandler;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ViewArea;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;

@Mixin(value = LevelRenderer.class, priority = 1100)
public class LevelRendererMixin {
	@Shadow
	@Final
	private Minecraft minecraft;
	@Shadow
	private SectionRenderDispatcher sectionRenderDispatcher;
	@Shadow
	private ClientLevel level;

	/**
	 * Fixes camera chunks disappearing when the player entity moves while mounted to a camera (e.g. while being in a minecart or
	 * falling)
	 */
	@WrapWithCondition(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ViewArea;repositionCamera(Lnet/minecraft/core/SectionPos;)V"))
	private boolean securitycraft$shouldRepositionCamera(ViewArea viewArea, SectionPos pos) {
		return !PlayerUtils.isPlayerMountedOnCamera(minecraft.player);
	}

	/**
	 * When rendering the world in a frame, the necessary visible sections are captured manually within SecurityCraft. Vanilla
	 * usually does the same process in cullTerrain, so that method is exited early when a frame feed is rendered. However, when
	 * Embeddium or Sodium is installed, these mods may perform their visible section capture themselves since it's much more
	 * performant, and since that happens in cullTerrain too, the method is not exited early in this case.
	 */
	@Inject(method = "cullTerrain", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onCullTerrain(Camera camera, Frustum frustum, boolean isSpectator, CallbackInfo ci) {
		if (FrameFeedHandler.isCapturingCamera() && !IumCompat.isActive())
			ci.cancel();
	}

	/**
	 * Updates the camera view area with the refreshed section render dispatcher when F3+A is pressed
	 */
	@Inject(method = "allChanged", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SectionOcclusionGraph;waitAndReset(Lnet/minecraft/client/renderer/ViewArea;)V"))
	private void securitycraft$onAllChanged(CallbackInfo ci) {
		CameraViewAreaExtension.allChanged(sectionRenderDispatcher, level);
	}

	/**
	 * If rendering a frame camera, makes sure that all compiled sections within the camera view area extension are properly
	 * treated as compiled (e.g. for the purpose of entity rendering)
	 */
	@Inject(method = "isSectionCompiled", at = @At("HEAD"), cancellable = true)
	private void securitycraft$onIsSectionCompiled(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (FrameFeedHandler.isCapturingCamera()) {
			SectionPos sectionPos = SectionPos.of(pos);
			SectionRenderDispatcher.RenderSection renderSection = CameraViewAreaExtension.rawFetch(sectionPos.x(), sectionPos.y(), sectionPos.z(), false);

			if (renderSection != null && renderSection.getSectionMesh() != net.minecraft.client.renderer.chunk.CompiledSectionMesh.UNCOMPILED)
				cir.setReturnValue(true);
		}
	}

	/**
	 * When the player is mounted to a camera, and while a frame feed is captured, whose camera is a separate marker entity, ensures the player entity is rendered instead of being skipped.
	 */
	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "extractVisibleEntities", at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;entity()Lnet/minecraft/world/entity/Entity;", ordinal = 3), require = 0)
	private net.minecraft.world.entity.Entity securitycraft$renderPlayerWhenMountedOnCamera(Camera camera, com.llamalad7.mixinextras.injector.wrapoperation.Operation<net.minecraft.world.entity.Entity> original) {
		if (net.geforcemods.securitycraft.SecurityCraftClient.isPlayerMountedOnCamera() || net.geforcemods.securitycraft.entity.camera.FrameFeedHandler.isCapturingCamera())
			return Minecraft.getInstance().player;

		return original.call(camera);
	}

	/**
	 * Hands the frustum used for extracting the level render state to the frame feed handler, which uses it to find out which
	 * frames are visible to the player, and to cull the sections of the feed that is currently being captured
	 */
	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "extractLevel", at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getCullFrustum()Lnet/minecraft/client/renderer/culling/Frustum;"))
	private Frustum securitycraft$onExtractLevel(Camera camera, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Frustum> original) {
		Frustum frustum = original.call(camera);

		FrameFeedHandler.onExtractLevelRenderState(frustum);
		return frustum;
	}
}
