package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.BlockGetter;
import net.geforcemods.securitycraft.api.IOwnable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ReinforcedMagmaBlock extends BaseReinforcedBlock {
	public ReinforcedMagmaBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public Boolean canSustainPlant(BlockState soilState, BlockGetter level, BlockPos soilPos, BlockState plant) {
		if (plant.getBlock() instanceof SeagrassBlock || plant.getBlock() instanceof TallSeagrassBlock)
			return false;

		return super.canSustainPlant(soilState, level, soilPos, plant);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (!entity.isSteppingCarefully() && entity instanceof LivingEntity && level.getBlockEntity(pos) instanceof IOwnable ownable && !ownable.isOwnedBy(entity))
			entity.hurt(level.damageSources().hotFloor(), 1.0F);

		super.stepOn(level, pos, state, entity);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		BubbleColumnBlock.updateColumn(Blocks.BUBBLE_COLUMN, level, pos.above(), state);
	}

	@Override
	protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess tickAccess, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
		if (facing == Direction.UP && facingState.is(Blocks.WATER))
			tickAccess.scheduleTick(currentPos, this, 20);

		return super.updateShape(state, level, tickAccess, currentPos, facing, facingPos, facingState, random);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
		level.scheduleTick(pos, this, 20);
	}
}
