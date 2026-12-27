package net.geforcemods.securitycraft.api;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import java.util.Optional;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.components.SavedBlockState;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public interface IDisguisable {
	public default ItemStack getDisguisedStack(BlockGetter level, BlockPos pos) {
		if (level != null && pos != null && level.getBlockEntity(getDisguisePos(level.getBlockState(pos), pos)) instanceof IModuleInventory be) {
			ItemStack stack = be.isModuleEnabled(ModuleType.DISGUISE) ? be.getModule(ModuleType.DISGUISE) : ItemStack.EMPTY;

			if (!stack.isEmpty()) {
				Block block = ModuleItem.getBlockAddon(stack);

				if (block != null)
					return new ItemStack(block);
			}
		}

		return getDefaultStack();
	}

	public default ItemStack getDefaultStack() {
		return new ItemStack((Block) this);
	}

	/** The sounds of the disguise at the given position, or the given ones if nothing is disguised there. */
	public static BlockSoundSet getDisguisedSounds(LevelReader level, BlockPos pos, BlockSoundSet original) {
		BlockState state = level.getBlockState(pos);

		if (state.getBlock() instanceof IDisguisable) {
			BlockState disguisedState = getDisguisedStateOrDefault(state, level, pos);

			if (disguisedState.getBlock() != state.getBlock())
				return disguisedState.getSounds(level);
		}

		return original;
	}

	/** Where the disguise module of the given block is kept: both halves of a door use the lower one's. */
	public static BlockPos getDisguisePos(BlockState state, BlockPos pos) {
		if (state.getBlock() instanceof DoorBlock && state.getBlock() instanceof IDisguisable && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER)
			return pos.below();

		return pos;
	}

	public static boolean shouldPickBlockDisguise(BlockGetter level, BlockPos pos, Player player) {
		return !player.isCreative() && !(level != null && level.getBlockEntity(pos) instanceof IOwnable ownable && ownable.isOwnedBy(player));
	}

	public static BlockState getDisguisedStateOrDefault(BlockState state, BlockGetter level, BlockPos pos) {
		if (level == null || pos == null)
			return state;

		return getDisguisedBlockState(level.getBlockEntity(getDisguisePos(state, pos))).orElse(state);
	}

	public static Optional<BlockState> getDisguisedBlockState(BlockEntity be) {
		if (be instanceof IModuleInventory moduleInv && moduleInv.isModuleEnabled(ModuleType.DISGUISE))
			return getDisguisedBlockStateFromStack(moduleInv.getModule(ModuleType.DISGUISE));

		return Optional.empty();
	}

	public static Optional<BlockState> getDisguisedBlockStateFromStack(ItemStack module) {
		SavedBlockState savedBlockState = module.get(SCContent.SAVED_BLOCK_STATE);

		if (savedBlockState != null) {
			BlockState disguisedState = savedBlockState.state();

			if (disguisedState != null && disguisedState.getBlock() != Blocks.AIR)
				return Optional.of(disguisedState);
		}

		//fallback when no SavedBlockState is set (e.g. DisguiseModuleScreen or old worlds)
		Block block = ModuleItem.getBlockAddon(module);

		if (block != null)
			return Optional.of(block.defaultBlockState());

		return Optional.empty();
	}

	/** What the block of the given block entity is shown as, if it is disguised. Not every block that can be disguised implements this interface. */
	public static Optional<BlockState> getShownState(BlockEntity be) {
		return be != null && be.getRenderData() instanceof BlockState shownState ? Optional.of(shownState) : Optional.empty();
	}
}
