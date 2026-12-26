package net.geforcemods.securitycraft.api;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.SoundType;
import java.util.Optional;

import net.geforcemods.securitycraft.compat.IOverlayDisplay;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.StandingOrWallType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public interface IDisguisable extends IOverlayDisplay {
	default ItemStack getDisguisedStack(BlockGetter level, BlockPos pos) {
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

	default ItemStack getDefaultStack() {
		return new ItemStack((Block) this);
	}

	@Override
	default ItemStack getDisplayStack(Level level, BlockState state, BlockPos pos) {
		return getDisguisedStack(level, pos);
	}

	/** The sound type of the disguise at the given position, or the given one if nothing is disguised there. */
	public static SoundType getDisguisedSoundType(BlockGetter level, BlockPos pos, SoundType original) {
		BlockState state = level.getBlockState(pos);

		if (state.getBlock() instanceof IDisguisable) {
			BlockState disguisedState = getDisguisedStateOrDefault(state, level, pos);

			if (disguisedState.getBlock() != state.getBlock())
				return disguisedState.getSoundType();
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

	@Override
	default boolean shouldShowSCInfo(Level level, BlockState state, BlockPos pos) {
		return getDisguisedStack(level, pos).getItem() == ((Block) this).asItem();
	}

	public static Optional<BlockState> getDisguisedBlockState(BlockGetter level, BlockPos pos) {
		if (level != null)
			return getDisguisedBlockState(level.getBlockEntity(pos));

		return Optional.empty();
	}

	public static Optional<BlockState> getDisguisedBlockState(BlockEntity be) {
		if (be instanceof IModuleInventory moduleInv) {
			ItemStack module = moduleInv.isModuleEnabled(ModuleType.DISGUISE) ? moduleInv.getModule(ModuleType.DISGUISE) : ItemStack.EMPTY;

			if (!module.isEmpty())
				return Optional.ofNullable(getDisguisedBlockStateFromStack(be, module));
		}

		return Optional.empty();
	}

	public static Optional<BlockState> getDisguisedBlockState(BlockEntity be, BlockGetter level) {
		return getDisguisedBlockState(be);
	}

	public static BlockState getDisguisedBlockStateFromStack(BlockEntity be, ItemStack module) {
		CompoundTag moduleTag = module.getOrCreateTag();
		BlockState disguisedState = NbtUtils.readBlockState(be.getLevel().holderLookup(Registries.BLOCK), moduleTag.getCompound("SavedState"));

		if (disguisedState != null && disguisedState.getBlock() != Blocks.AIR)
			return disguisedState;
		else { //fallback, mainly for upgrading old worlds from before the state selector existed
			Block block = ModuleItem.getBlockAddon(module);

			if (block != null) {
				StandingOrWallType type = StandingOrWallType.values()[moduleTag.getInt("StandingOrWall")];

				return type.getState(block);
			}
		}

		return null;
	}

	public static BlockState getDisguisedStateOrDefault(BlockState state, BlockGetter level, BlockPos pos) {
		return getDisguisedBlockState(level, getDisguisePos(state, pos)).orElse(state);
	}

	default ItemStack getCloneItemStack(BlockState state, BlockGetter level, BlockPos pos, Player player) {
		if (IDisguisable.shouldPickDisguise(level, pos, player))
			return getDisguisedStack(level, pos);

		return getDefaultStack();
	}

	static boolean shouldPickDisguise(BlockGetter level, BlockPos pos, Player player) {
		return !player.isCreative() && !(level.getBlockEntity(pos) instanceof IOwnable ownable && ownable.isOwnedBy(player));
	}

	/** What the block of the given block entity is shown as, if it is disguised. Not every block that can be disguised implements this interface. */
	public static Optional<BlockState> getShownState(BlockEntity be) {
		return be != null && be.getRenderData() instanceof BlockState shownState ? Optional.of(shownState) : Optional.empty();
	}
}
