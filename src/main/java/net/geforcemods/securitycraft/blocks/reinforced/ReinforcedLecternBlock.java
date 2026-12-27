package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.server.level.ServerLevel;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blockentities.ReinforcedLecternBlockEntity;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.util.OwnershipUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The reinforced counterpart of vanilla's lectern. Dropped versus upstream: the {@code alwaysDrop} config check in {@code canHarvestBlock} (not ported, see {@code ReinforcedHopperBlock}). */
public class ReinforcedLecternBlock extends LecternBlock implements IReinforcedBlock {
	private final float destroyTimeForOwner;

	public ReinforcedLecternBlock(BlockBehaviour.Properties properties) {
		super(OwnableBlock.withReinforcedDestroyTime(properties));
		destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();
	}

	@Override
	public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		return OwnershipUtils.getDestroyProgress(destroyTimeForOwner, state, player, level, pos);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		OwnershipUtils.setPlacedBy(level, pos, placer);
	}

	@Override
	public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		//only allow the owner or players on the allowlist to access a reinforced lectern
		if (level.getBlockEntity(pos) instanceof ReinforcedLecternBlockEntity be && (be.isOwnedBy(player) || be.isAllowed(player))) {
			if (!state.getValue(HAS_BOOK) && (stack.is(Items.WRITABLE_BOOK) || stack.is(Items.WRITTEN_BOOK))) {
				if (be.isOwnedBy(player) && LecternBlock.tryPlaceBook(player, level, pos, state, stack)) {
					player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
					return InteractionResult.SUCCESS;
				}

				return InteractionResult.CONSUME;
			}

			return super.useItemOn(stack, state, level, pos, player, hand, hit);
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		//only allow the owner or players on the allowlist to access a reinforced lectern
		if (level.getBlockEntity(pos) instanceof ReinforcedLecternBlockEntity be && (be.isOwnedBy(player) || be.isAllowed(player)))
			return super.useWithoutItem(state, level, pos, player, hit);

		return InteractionResult.SUCCESS;
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		if (level.getBlockEntity(pos) instanceof ReinforcedLecternBlockEntity be) {
			if (movedByPiston)
				be.clearContent(); //Clear the items from the block before it is moved by a piston to prevent duplication

			level.updateNeighbourForOutputSignal(pos, this);
		}


		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	}

	@Override
	public void openScreen(Level level, BlockPos pos, Player player) {
		if (level.getBlockEntity(pos) instanceof ReinforcedLecternBlockEntity be) {
			((ServerPlayer) player).openMenu(be);
			player.awardStat(Stats.INTERACT_WITH_LECTERN);
		}
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ReinforcedLecternBlockEntity(pos, state);
	}

	@Override
	public Block getVanillaBlock() {
		return Blocks.LECTERN;
	}
}
