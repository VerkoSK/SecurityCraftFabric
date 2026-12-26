package net.geforcemods.securitycraft.models;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.blockview.v2.FabricBlockView;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Wraps disguisable block models. When the block entity supplies a disguise {@link BlockState}
 * as render data, this emits that block's quads instead in its own render layer.
 */
public class DisguisableBakedModel implements BakedModel, FabricBakedModel {
	private final BakedModel base;

	public DisguisableBakedModel(BakedModel base) {
		this.base = base;
	}

	@Override
	public boolean isVanillaAdapter() {
		return false;
	}

	@Override
	public void emitBlockQuads(QuadEmitter emitter, BlockAndTintGetter blockView, BlockState state, BlockPos pos, Supplier<RandomSource> randomSupplier, Predicate<Direction> cullTest) {
		Object data = ((FabricBlockView) blockView).getBlockEntityRenderData(IDisguisable.getDisguisePos(state, pos));

		if (data instanceof BlockState disguised) {
			BakedModel disguiseModel = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getBlockModel(disguised);
			BlendMode blendMode = BlendMode.fromRenderLayer(ItemBlockRenderTypes.getChunkRenderType(disguised));

			//the disguise has to be drawn in its own render layer instead of the one of the disguised block
			emitter.pushTransform(quad -> {
				if (quad.material().blendMode() == BlendMode.DEFAULT)
					quad.material(Renderer.get().materialFinder().copyFrom(quad.material()).blendMode(blendMode).find());

				return true;
			});
			((FabricBakedModel) disguiseModel).emitBlockQuads(emitter, blockView, disguised, pos, randomSupplier, cullTest);
			emitter.popTransform();
		}
		else
			((FabricBakedModel) base).emitBlockQuads(emitter, blockView, state, pos, randomSupplier, cullTest);
	}

	@Override
	public void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> randomSupplier) {
		((FabricBakedModel) base).emitItemQuads(emitter, randomSupplier);
	}

	@Override
	public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand) {
		return base.getQuads(state, side, rand);
	}

	@Override
	public boolean useAmbientOcclusion() {
		return base.useAmbientOcclusion();
	}

	@Override
	public boolean isGui3d() {
		return base.isGui3d();
	}

	@Override
	public boolean usesBlockLight() {
		return base.usesBlockLight();
	}

	@Override
	public TextureAtlasSprite getParticleIcon() {
		return base.getParticleIcon();
	}

	@Override
	public ItemTransforms getTransforms() {
		return base.getTransforms();
	}
}
