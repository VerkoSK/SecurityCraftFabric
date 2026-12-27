package net.geforcemods.securitycraft.fluids;

import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.tags.FluidTags;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.geforcemods.securitycraft.SecurityCraft;
import java.util.Optional;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * Lava that is not lava: it looks and flows exactly like it, but it puts fires out and heals whoever stands in
 * it (see {@link net.geforcemods.securitycraft.blocks.FakeLavaBlock}).
 *
 * <p>Upstream builds this out of NeoForge's {@code ForgeFlowingFluid}, which Fabric has no counterpart for, so
 * the flow behaviour is spelled out here the way vanilla's own {@code LavaFluid} does it.
 */
public abstract class FakeLavaFluid extends FlowingFluid {
	@Override
	public Fluid getFlowing() {
		return SCContent.FLOWING_FAKE_LAVA;
	}

	@Override
	public Fluid getSource() {
		return SCContent.FAKE_LAVA;
	}

	@Override
	public Item getBucket() {
		return SCContent.FAKE_LAVA_BUCKET;
	}

	@Override
	public void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random) {
		BlockPos posAbove = pos.above();

		if (level.getBlockState(posAbove).isAir() && !level.getBlockState(posAbove).isSolidRender()) {
			if (random.nextInt(100) == 0) {
				double x = pos.getX() + random.nextFloat();
				double y = pos.getY() + 1;
				double z = pos.getZ() + random.nextFloat();

				level.addParticle(ParticleTypes.LAVA, x, y, z, 0.0D, 0.0D, 0.0D);
				level.playLocalSound(x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
			}

			if (random.nextInt(200) == 0)
				level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
		}
	}

	@Override
	public void randomTick(net.minecraft.server.level.ServerLevel level, BlockPos pos, FluidState state, RandomSource random) {
		if (level.canSpreadFireAround(pos)) {
			int i = random.nextInt(3);

			if (i > 0) {
				BlockPos posToUpdate = pos;

				for (int j = 0; j < i; ++j) {
					posToUpdate = posToUpdate.offset(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);

					if (!level.isLoaded(posToUpdate))
						return;

					BlockState stateToUpdate = level.getBlockState(posToUpdate);

					if (stateToUpdate.isAir()) {
						if (isSurroundingBlockFlammable(level, posToUpdate)) {
							level.setBlockAndUpdate(posToUpdate, Blocks.FIRE.defaultBlockState());
							return;
						}
					}
					else if (stateToUpdate.blocksMotion())
						return;
				}
			}
			else {
				for (int k = 0; k < 3; ++k) {
					BlockPos posToUpdate = pos.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);

					if (!level.isLoaded(posToUpdate))
						return;

					BlockPos posAbove = posToUpdate.above();

					if (level.isEmptyBlock(posAbove) && isFlammable(level, posToUpdate))
						level.setBlockAndUpdate(posAbove, Blocks.FIRE.defaultBlockState());
				}
			}
		}
	}

	private boolean isSurroundingBlockFlammable(Level level, BlockPos pos) {
		for (Direction direction : Direction.values()) {
			if (isFlammable(level, pos.relative(direction)))
				return true;
		}

		return false;
	}

	private boolean isFlammable(LevelReader level, BlockPos pos) {
		if (pos.getY() >= level.getMinY() && pos.getY() <= level.getMaxY() && !level.hasChunkAt(pos))
			return false;

		BlockState state = level.getBlockState(pos);

		if (!state.ignitedByLava() || state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED))
			return false;

		FlammableBlockRegistry.Entry entry = FlammableBlockRegistry.getDefaultInstance().get(state.getBlock());

		return entry != null && entry.getSpreadChance() > 0;
	}

	@Override
	public ParticleOptions getDripParticle() {
		return ParticleTypes.DRIPPING_LAVA;
	}

	@Override
	protected boolean canConvertToSource(net.minecraft.server.level.ServerLevel level) {
		return level.getGameRules().get(SecurityCraft.RULE_FAKE_LAVA_SOURCE_CONVERSION);
	}

	@Override
	protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
		triggerEffects(level, pos);
	}

	@Override
	protected int getSlopeFindDistance(LevelReader level) {
		return isFastLava(level) ? 4 : 2;
	}

	@Override
	protected int getDropOff(LevelReader level) {
		return isFastLava(level) ? 1 : 2;
	}

	@Override
	public int getTickDelay(LevelReader level) {
		return isFastLava(level) ? 10 : 30;
	}

	@Override
	protected int getSpreadDelay(Level level, BlockPos pos, FluidState currentState, FluidState newState) {
		int tickDelay = getTickDelay(level);

		if (!currentState.isEmpty() && !newState.isEmpty() && !currentState.getValue(FALLING) && !newState.getValue(FALLING) && newState.getHeight(level, pos) > currentState.getHeight(level, pos) && level.getRandom().nextInt(4) != 0)
			tickDelay *= 4;

		return tickDelay;
	}

	private static boolean isFastLava(LevelReader level) {
		return level.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA);
	}

	private void triggerEffects(LevelAccessor level, BlockPos pos) {
		level.levelEvent(LevelEvent.LAVA_FIZZ, pos, 0);
	}

	@Override
	protected boolean isRandomlyTicking() {
		return true;
	}

	@Override
	protected float getExplosionResistance() {
		return 100.0F;
	}

	@Override
	protected BlockState createLegacyBlock(FluidState state) {
		return SCContent.FAKE_LAVA_BLOCK.defaultBlockState().setValue(BlockStateProperties.LEVEL, getLegacyLevel(state));
	}

	@Override
	public boolean isSame(Fluid fluid) {
		return fluid == SCContent.FAKE_LAVA || fluid == SCContent.FLOWING_FAKE_LAVA;
	}

	@Override
	protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
		return state.getHeight(level, pos) >= 0.44444445F && fluid.is(FluidTags.WATER);
	}

	@Override
	public Optional<SoundEvent> getPickupSound() {
		return Optional.of(SoundEvents.BUCKET_FILL_LAVA);
	}

	public static class Flowing extends FakeLavaFluid {
		@Override
		protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
			super.createFluidStateDefinition(builder);
			builder.add(LEVEL);
		}

		@Override
		public int getAmount(FluidState state) {
			return state.getValue(LEVEL);
		}

		@Override
		public boolean isSource(FluidState state) {
			return false;
		}
	}

	public static class Source extends FakeLavaFluid {
		@Override
		public int getAmount(FluidState state) {
			return 8;
		}

		@Override
		public boolean isSource(FluidState state) {
			return true;
		}
	}
}
