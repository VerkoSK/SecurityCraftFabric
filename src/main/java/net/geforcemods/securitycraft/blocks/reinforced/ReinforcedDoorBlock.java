package net.geforcemods.securitycraft.blocks.reinforced;

import net.geforcemods.securitycraft.api.IDoorActivator;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.util.DoorActivatorUtils;
import net.geforcemods.securitycraft.util.OwnershipUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Reinforced iron door: opens only when a powered {@link IDoorActivator} (Keypad, Retinal Scanner, Keycard Reader
 * or Lock) is adjacent, not from ordinary redstone, and — like every reinforced block — can only be mined by
 * whoever placed it. Mirrors the trapdoor's behaviour.
 */
public class ReinforcedDoorBlock extends DoorBlock implements IReinforcedBlock, EntityBlock {
	private final float destroyTimeForOwner;

	public ReinforcedDoorBlock(BlockSetType type, BlockBehaviour.Properties properties) {
		super(type, OwnableBlock.withReinforcedDestroyTime(properties));
		destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();
	}

	/** Checks both halves, so an active door activator next to either one opens the whole door. */
	private static boolean hasActiveDoorActivatorNextTo(Level level, BlockPos pos, BlockState state) {
		BlockPos other = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();

		return DoorActivatorUtils.hasActiveSCBlockNextTo(level, pos) || DoorActivatorUtils.hasActiveSCBlockNextTo(level, other);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockState base = super.getStateForPlacement(ctx);

		if (base == null)
			return null;

		boolean active = hasActiveDoorActivatorNextTo(ctx.getLevel(), ctx.getClickedPos(), base);

		return base.setValue(BlockStateProperties.OPEN, active).setValue(BlockStateProperties.POWERED, active);
	}

	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos firstDoorPos, Block neighborBlock, net.minecraft.world.level.redstone.Orientation orientation, boolean movedByPiston) {
		BlockState firstDoorState = level.getBlockState(firstDoorPos);

		if (firstDoorState.getBlock() != this)
			return;

		if (firstDoorState.getValue(HALF) == DoubleBlockHalf.UPPER) {
			BlockPos blockBelow = firstDoorPos.below();
			BlockState stateBelow = level.getBlockState(blockBelow);

			if (stateBelow.getBlock() != this)
				level.destroyBlock(firstDoorPos, false);
			else if (neighborBlock != this)
				neighborChanged(stateBelow, level, blockBelow, neighborBlock, orientation, movedByPiston);
		}
		else {
			boolean drop = false;
			BlockPos blockAbove = firstDoorPos.above();
			BlockState stateAbove = level.getBlockState(blockAbove);

			if (stateAbove.getBlock() != this) {
				level.destroyBlock(firstDoorPos, false);
				drop = true;
			}

			if (!level.getBlockState(firstDoorPos.below()).isFaceSturdy(level, firstDoorPos.below(), Direction.UP)) {
				level.destroyBlock(firstDoorPos, false);
				drop = true;

				if (stateAbove.getBlock() == this)
					level.destroyBlock(blockAbove, false);
			}

			if (drop) {
				if (!level.isClientSide) {
					level.destroyBlock(firstDoorPos, false);
					Block.popResource(level, firstDoorPos, new ItemStack(this));
				}
			}
			else if (neighborBlock != this) {
				boolean hasActiveSCBlock = DoorActivatorUtils.hasActiveSCBlockNextTo(level, firstDoorPos) || DoorActivatorUtils.hasActiveSCBlockNextTo(level, firstDoorPos.above());
				Direction directionToCheck = firstDoorState.getValue(FACING).getClockWise();
				BlockPos secondDoorPos = firstDoorPos.relative(directionToCheck);
				BlockState secondDoorState = level.getBlockState(secondDoorPos);

				if (!(secondDoorState.getBlock() == this && secondDoorState.getValue(HALF) == DoubleBlockHalf.LOWER && secondDoorState.getValue(HINGE) == DoorHingeSide.RIGHT && firstDoorState.getValue(HINGE) != secondDoorState.getValue(HINGE))) {
					secondDoorPos = firstDoorPos.relative(directionToCheck.getOpposite());
					secondDoorState = level.getBlockState(secondDoorPos);

					if (!(secondDoorState.getBlock() == this && secondDoorState.getValue(HALF) == DoubleBlockHalf.LOWER && secondDoorState.getValue(HINGE) == DoorHingeSide.LEFT && firstDoorState.getValue(HINGE) != secondDoorState.getValue(HINGE)))
						secondDoorPos = null;
				}

				boolean hasSecondDoorActiveSCBlock = secondDoorPos != null && (DoorActivatorUtils.hasActiveSCBlockNextTo(level, secondDoorPos) || DoorActivatorUtils.hasActiveSCBlockNextTo(level, secondDoorPos.above()));
				boolean shouldBeOpen = hasActiveSCBlock != hasSecondDoorActiveSCBlock || hasActiveSCBlock;

				if (shouldBeOpen != firstDoorState.getValue(OPEN))
					setDoorState(level, firstDoorPos, firstDoorState, shouldBeOpen);

				if (secondDoorPos != null && shouldBeOpen != secondDoorState.getValue(OPEN))
					setDoorState(level, secondDoorPos, secondDoorState, shouldBeOpen);
			}
		}
	}

	private void setDoorState(Level level, BlockPos pos, BlockState state, boolean open) {
		level.setBlock(pos, state.setValue(OPEN, open).setValue(POWERED, open), 10);
		BlockState aboveState = level.getBlockState(pos.above());
		if (aboveState.getBlock() == this && aboveState.getValue(HALF) == DoubleBlockHalf.UPPER)
			level.setBlock(pos.above(), aboveState.setValue(OPEN, open).setValue(POWERED, open), 10);
		level.playSound(null, pos, open ? type().doorOpen() : type().doorClose(), SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(null, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
	}

	@Override
	public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		return OwnershipUtils.getDestroyProgress(destroyTimeForOwner, state, player, level, pos);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		//vanilla's DoorBlock places the upper half from here, so both halves exist by now and both get the owner
		OwnershipUtils.setPlacedBy(level, pos, placer);
		OwnershipUtils.setPlacedBy(level, pos.above(), placer);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		//both halves carry one: an ownerless upper half would be breakable by anyone and would show no owner
		return new net.geforcemods.securitycraft.blockentities.ReinforcedDoorBlockEntity(pos, state);
	}
}
