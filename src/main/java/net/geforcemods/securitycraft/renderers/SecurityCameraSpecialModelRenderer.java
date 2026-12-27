package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.geforcemods.securitycraft.SecurityCraftClient;
import net.geforcemods.securitycraft.models.SecurityCameraModel;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemDisplayContext;

public record SecurityCameraSpecialModelRenderer(SecurityCameraModel model, ResourceLocation texture) implements NoDataSpecialModelRenderer {
	@Override
	public void render(ItemDisplayContext displayContext, PoseStack pose, MultiBufferSource buffer, int combinedLight, int combinedOverlay, boolean hasFoil) {
		model.renderToBuffer(pose, buffer.getBuffer(RenderType.entitySolid(texture)), combinedLight, combinedOverlay, ARGB.colorFromFloat(1.0F, 0.4392156862745098F, 1.0F, 1.0F));
	}

	@Override
	public void getExtents(java.util.Set<org.joml.Vector3f> extents) {
		//the model has no root part to measure, and nothing here needs the extents
	}

	public record Unbaked(ResourceLocation texture) implements SpecialModelRenderer.Unbaked {
		//@formatter:off
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
				i -> i.group(
						ResourceLocation.CODEC.fieldOf("texture").forGetter(Unbaked::texture))
				.apply(i, Unbaked::new));
		//@formatter:on

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public SpecialModelRenderer<?> bake(EntityModelSet modelSet) {
			SecurityCameraModel model = new SecurityCameraModel(modelSet.bakeLayer(SecurityCraftClient.SECURITY_CAMERA_LOCATION));

			model.cameraRotationPoint2.visible = false;
			model.rotateCameraY(0.0F);
			return new SecurityCameraSpecialModelRenderer(model, texture.withPrefix("textures/entity/security_camera/").withSuffix(".png"));
		}
	}
}
