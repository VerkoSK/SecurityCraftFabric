package net.geforcemods.securitycraft.mixin.camera;

import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.pipeline.PipelineCache;

import net.geforcemods.securitycraft.renderers.FrameBlockEntityRenderer;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

@Mixin(RenderPipelines.class)
public class RenderPipelinesMixin {
	/**
	 * Makes the shader manager compile the pipeline that draws the frame feeds along with the vanilla ones. Upstream does this with
	 * NeoForge's pipeline registration event.
	 */
	@ModifyReturnValue(method = "staticPipelinesToPrecompile", at = @At("RETURN"))
	private static Stream<PipelineCache.Key> securitycraft$addFramePipeline(Stream<PipelineCache.Key> original) {
		return Stream.concat(original, Stream.of(new PipelineCache.Key(FrameBlockEntityRenderer.FRAME_PIPELINE, RenderPassLayouts.COLOR_DEPTH.subpass(0))));
	}
}
