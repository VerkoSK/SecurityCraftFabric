package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.geforcemods.securitycraft.SecurityCraftClient;
import net.geforcemods.securitycraft.models.SecurityCameraModel;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;

public record SecurityCameraSpecialModelRenderer(SecurityCameraModel model, Identifier texture) implements NoDataSpecialModelRenderer {
	@Override
	public void submit(ItemDisplayContext displayContext, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int seed) {
		collector.submitModelPart(model.root(), pose, RenderTypes.entitySolid(texture), light, overlay, null, false, hasFoil, -1, null, seed);
	}

	@Override
	public void getExtents(java.util.function.Consumer<org.joml.Vector3fc> extents) {
		model.root().getExtentsForGui(new PoseStack(), extents);
	}

	public record Unbaked(Identifier texture) implements SpecialModelRenderer.Unbaked {
		//@formatter:off
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
				i -> i.group(
						Identifier.CODEC.fieldOf("texture").forGetter(Unbaked::texture))
				.apply(i, Unbaked::new));
		//@formatter:on

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public SpecialModelRenderer<?> bake(BakingContext ctx) {
			SecurityCameraModel model = new SecurityCameraModel(ctx.entityModelSet().bakeLayer(SecurityCraftClient.SECURITY_CAMERA_LOCATION));

			model.cameraRotationPoint2.visible = false;
			model.rotateCameraY(0.0F);
			model.rotateCameraX(SecurityCameraModel.DEFAULT_X_ROT);
			return new SecurityCameraSpecialModelRenderer(model, texture.withPrefix("textures/entity/security_camera/").withSuffix(".png"));
		}
	}
}
