package net.geforcemods.securitycraft.mixin.camera;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;

import net.geforcemods.securitycraft.renderers.FrameBlockEntityRenderer;
import net.minecraft.client.renderer.RenderPipelines;

@Mixin(RenderPipelines.class)
public class RenderPipelinesMixin {
	/**
	 * Makes the shader manager compile the pipeline that draws the frame feeds along with the vanilla ones. Upstream does this with
	 * NeoForge's pipeline registration event.
	 */
	@ModifyReturnValue(method = "requiredPipelines", at = @At("RETURN"))
	private static List<RenderPipeline> securitycraft$addFramePipeline(List<RenderPipeline> original) {
		List<RenderPipeline> pipelines = new ArrayList<>(original);

		pipelines.add(FrameBlockEntityRenderer.FRAME_PIPELINE);
		return pipelines;
	}
}
