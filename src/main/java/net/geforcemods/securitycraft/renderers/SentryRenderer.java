package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.SecurityCraftClient;
import net.geforcemods.securitycraft.entity.sentry.Sentry;
import net.geforcemods.securitycraft.models.SentryModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class SentryRenderer extends EntityRenderer<Sentry, SentryRenderState> {
	private static final Identifier TEXTURE = SecurityCraft.resLoc("textures/entity/sentry.png");
	private final SentryModel model;

	public SentryRenderer(EntityRendererProvider.Context ctx) {
		super(ctx);

		model = new SentryModel(ctx.bakeLayer(SecurityCraftClient.SENTRY_LOCATION));
	}

	@Override
	public void submit(SentryRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		RenderType renderType = RenderTypes.entitySolid(TEXTURE);
		float scale = state.scale;

		pose.pushPose();
		pose.scale(scale, scale, scale);
		pose.translate(0.0D, 1.5D, 0.0D);
		pose.scale(-1, -1, 1); //rotate model rightside up
		collector.submitModelPart(model.base, pose, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor);
		pose.mulPose(Axis.YP.rotationDegrees(state.headRotation));
		pose.translate(0.0F, state.headY, 0.0F);

		for (ModelPart part : model.headPartList) {
			collector.submitModelPart(part, pose, renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor);
		}

		pose.popPose();
	}

	@Override
	public SentryRenderState createRenderState() {
		return new SentryRenderState();
	}

	@Override
	public void extractRenderState(Sentry sentry, SentryRenderState state, float partialTicks) {
		super.extractRenderState(sentry, state, partialTicks);
		state.scale = sentry.getScale();
		state.headRotation = Mth.lerp(partialTicks, sentry.getOriginalHeadRotation(), sentry.getHeadRotation());
		state.headY = sentry.getHeadYTranslation(partialTicks);
	}
}
