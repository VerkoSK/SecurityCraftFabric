package net.geforcemods.securitycraft.blocks.reinforced;

import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blockentities.AllowlistOnlyBlockEntity;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.util.OwnershipUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
/**
 * The reinforced counterpart of a vanilla PressurePlateBlock: only its owner and the players on its Allowlist Module
 * can press it, like upstream. Vanilla's checkPressed reads the strength from getSignalStrength, so filtering there is enough.
 */
public class ReinforcedPressurePlateBlock extends PressurePlateBlock implements IReinforcedBlock, EntityBlock {
	private final float destroyTimeForOwner;

	//adaptation: 1.21.1's PressurePlateBlock constructor drops the Sensitivity parameter and takes (setType, properties)
	public ReinforcedPressurePlateBlock(BlockBehaviour.Properties properties, BlockSetType setType) {
		super(setType, OwnableBlock.withReinforcedDestroyTime(properties));
		destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();
	}

	@Override
	public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		return OwnershipUtils.getDestroyProgress(destroyTimeForOwner, state, player, level, pos);
	}

	@Override
	protected int getSignalStrength(Level level, BlockPos pos) {
		for (Entity entity : level.getEntities(null, TOUCH_AABB.move(pos))) {
			if (entity instanceof Player player && OwnershipUtils.isAllowedToPress(level, pos, player))
				return 15;
		}

		return 0;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		OwnershipUtils.clearModulesInCreative(level, pos, player);
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
		OwnershipUtils.dropModulesOnRemove(state, level, pos, newState);
		super.onRemove(state, level, pos, newState, isMoving);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		OwnershipUtils.setPlacedBy(level, pos, placer);
	}

	@Override
	public BlockState convertToReinforced(BlockState vanillaState) {
		return IReinforcedBlock.super.convertToReinforced(vanillaState).setValue(POWERED, false);
	}

	@Override
	public BlockState convertToVanilla(BlockState reinforcedState) {
		return IReinforcedBlock.super.convertToVanilla(reinforcedState).setValue(POWERED, false);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AllowlistOnlyBlockEntity(pos, state);
	}
}
