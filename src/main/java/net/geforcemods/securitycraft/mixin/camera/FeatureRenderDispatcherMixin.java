package net.geforcemods.securitycraft.mixin.camera;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.geforcemods.securitycraft.renderers.FrameBlockEntityRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import net.minecraft.client.renderer.state.GameRenderState;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;

@Mixin(FeatureRenderDispatcher.class)
public class FeatureRenderDispatcherMixin {
	@Shadow
	@Final
	private FeatureRendererMap featureRenderers;

	/**
	 * Registers the feature renderer that draws the frame feeds. Upstream does this with NeoForge's feature renderer registration
	 * event.
	 */
	@Inject(method = "<init>", at = @At("TAIL"))
	private void securitycraft$registerFrameFeatureRenderer(RenderBuffers renderBuffers, ModelManager modelManager, AtlasManager atlasManager, Font font, GameRenderState gameRenderState, CallbackInfo ci) {
		featureRenderers.put(FrameBlockEntityRenderer.FeatureRenderer.TYPE, new FrameBlockEntityRenderer.FeatureRenderer());
	}
}
