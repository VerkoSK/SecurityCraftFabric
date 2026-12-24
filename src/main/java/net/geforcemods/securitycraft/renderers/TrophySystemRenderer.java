package net.geforcemods.securitycraft.renderers;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.geforcemods.securitycraft.SecurityCraftClient;
import net.geforcemods.securitycraft.blockentities.TrophySystemBlockEntity;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class TrophySystemRenderer implements BlockEntityRenderer<TrophySystemBlockEntity, TrophySystemRenderState> {
	/**
	 * The number of blocks away from the trophy system you can be for the laser beam between itself and the projectile to be
	 * rendered
	 */
	public static final int RENDER_DISTANCE = 50;

	public TrophySystemRenderer(BlockEntityRendererProvider.Context ctx) {}

	@Override
	public TrophySystemRenderState createRenderState() {
		return new TrophySystemRenderState();
	}

	@Override
	public void extractRenderState(TrophySystemBlockEntity be, TrophySystemRenderState state, float partialTicks, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumblingOverlay);
		state.disguiseRenderState = SecurityCraftClient.DISGUISED_BLOCK_RENDER_DELEGATE.tryExtractFromDelegate(be, partialTicks, cameraPos, crumblingOverlay);

		Entity target = be.getTarget();

		if (target == null) {
			state.hasTarget = false;
			return;
		}

		BlockPos pos = be.getBlockPos();
		ItemStack lens = be.getLensContainer().getItem(0);

		state.hasTarget = true;
		state.targetX = (float) (target.getX() - pos.getX());
		state.targetY = (float) (target.getY() - pos.getY());
		state.targetZ = (float) (target.getZ() - pos.getZ());

		if (lens.has(DataComponents.DYED_COLOR)) {
			int color = lens.get(DataComponents.DYED_COLOR).rgb();

			state.r = (color >> 0x10) & 0xFF;
			state.g = (color >> 0x8) & 0xFF;
			state.b = color & 0xFF;
		}
		else {
			state.r = 255;
			state.g = 255;
			state.b = 255;
		}
	}

	@Override
	public void submit(TrophySystemRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		SecurityCraftClient.DISGUISED_BLOCK_RENDER_DELEGATE.trySubmitDelegate(state.disguiseRenderState, pose, collector, camera);

		if (!state.hasTarget)
			return;

		//draws a line between the trophy system and the projectile that it's targeting
		collector.submitCustomGeometry(pose, RenderTypes.lines(), (poseEntry, builder) -> {
			Matrix4f positionMatrix = poseEntry.pose();

			builder.addVertex(positionMatrix, 0.5F, 0.75F, 0.5F).setColor(state.r, state.g, state.b, 255).setNormal(1.0F, 1.0F, 1.0F).setLineWidth(2.0F);
			builder.addVertex(positionMatrix, state.targetX, state.targetY, state.targetZ).setColor(state.r, state.g, state.b, 255).setNormal(1.0F, 1.0F, 1.0F).setLineWidth(2.0F);
		});
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public int getViewDistance() {
		return RENDER_DISTANCE;
	}
}
