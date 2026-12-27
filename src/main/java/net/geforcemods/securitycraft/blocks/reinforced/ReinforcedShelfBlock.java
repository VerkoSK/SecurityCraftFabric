package net.geforcemods.securitycraft.blocks.reinforced;

import net.geforcemods.securitycraft.SCTags;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blockentities.ReinforcedShelfBlockEntity;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.util.OwnershipUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The reinforced counterpart of a vanilla shelf. Only its owner and the players on its Allowlist Module can change the
 * items on it, and powered shelves only connect to other reinforced shelves.
 */
public class ReinforcedShelfBlock extends ShelfBlock implements IReinforcedBlock {
	private final float destroyTimeForOwner;

	public ReinforcedShelfBlock(BlockBehaviour.Properties properties) {
		super(OwnableBlock.withReinforcedDestroyTime(properties));
		destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();
	}

	@Override
	public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		return OwnershipUtils.getDestroyProgress(destroyTimeForOwner, state, player, level, pos);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		//a swap moves items in every connected shelf, so the player needs access to all of them
		if (!isConnectable(state)) {
			if (isNonInteractableShelf(level, pos, player))
				return InteractionResult.SUCCESS;
		}
		else {
			for (BlockPos connectedPos : getAllBlocksConnectedTo(level, pos)) {
				if (isNonInteractableShelf(level, connectedPos, player))
					return InteractionResult.SUCCESS;
			}
		}

		return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
	}

	private boolean isNonInteractableShelf(Level level, BlockPos pos, Player player) {
		return !(level.getBlockEntity(pos) instanceof ReinforcedShelfBlockEntity be) || (!be.isOwnedBy(player) && !be.isAllowed(player));
	}

	@Override
	public boolean isConnectable(BlockState state) {
		return state.is(SCTags.Blocks.REINFORCED_WOODEN_SHELVES) && state.hasProperty(POWERED) && state.getValue(POWERED);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		OwnershipUtils.setPlacedBy(level, pos, placer);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ReinforcedShelfBlockEntity(pos, state);
	}
}
