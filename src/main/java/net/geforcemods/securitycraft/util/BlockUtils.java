package net.geforcemods.securitycraft.util;

import java.util.function.BiPredicate;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.blockentities.IMSBlockEntity;
import net.geforcemods.securitycraft.blockentities.ReinforcedHopperBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Small block helpers ported from the original SecurityCraft {@code util.BlockUtils}. */
public class BlockUtils {
	private BlockUtils() {}

	/**
	 * MC 1.21.6 routes block-entity deserialization through {@link net.minecraft.world.level.storage.ValueInput}
	 * instead of a raw {@link CompoundTag}. These bridge a {@link CompoundTag} (still produced by
	 * {@code saveWithFullMetadata}/{@code saveCustomOnly}) back into the new load methods.
	 */
	public static void loadBlockEntityWithComponents(net.minecraft.world.level.block.entity.BlockEntity be, CompoundTag tag, HolderLookup.Provider registries) {
		be.loadWithComponents(net.minecraft.world.level.storage.TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
	}

	public static void loadBlockEntityCustomOnly(net.minecraft.world.level.block.entity.BlockEntity be, CompoundTag tag, HolderLookup.Provider registries) {
		be.loadCustomOnly(net.minecraft.world.level.storage.TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
	}

	public static net.minecraft.nbt.CompoundTag saveBlockEntity(net.minecraft.world.level.block.entity.BlockEntity be, Level level) {
		return be.saveCustomOnly(level.registryAccess());
	}

	public static void loadBlockEntity(net.minecraft.world.level.block.entity.BlockEntity be, net.minecraft.nbt.CompoundTag tag, Level level) {
		try (net.minecraft.util.ProblemReporter.ScopedCollector reporter = new net.minecraft.util.ProblemReporter.ScopedCollector(be.problemPath(), net.geforcemods.securitycraft.SecurityCraft.LOGGER)) {
			be.loadCustomOnly(net.minecraft.world.level.storage.TagValueInput.create(reporter, level.registryAccess(), tag));
		}
	}

	/** Removes blocks in a straight line from {@code pos} along each direction, as long as {@code stateMatcher} keeps matching. */
	public static void removeInSequence(BiPredicate<Direction, BlockState> stateMatcher, LevelAccessor level, BlockPos pos, Direction... directions) {
		for (Direction direction : directions) {
			int i = 1;
			BlockPos modifiedPos = pos.relative(direction, i);

			while (stateMatcher.test(direction, level.getBlockState(modifiedPos))) {
				level.removeBlock(modifiedPos, false);
				modifiedPos = pos.relative(direction, ++i);
			}
		}
	}

	public static boolean isSideSolid(LevelReader level, BlockPos pos, Direction side) {
		return level.getBlockState(pos).isFaceSturdy(level, pos, side);
	}

	public static ExplosionInteraction getExplosionInteraction() {
		return ConfigHandler.mineExplosionsBreakBlocks ? ExplosionInteraction.BLOCK : ExplosionInteraction.NONE;
	}

	public static void updateIndirectNeighbors(Level level, BlockPos pos, Block block) {
		updateIndirectNeighbors(level, pos, block, Direction.values());
	}

	public static void updateIndirectNeighbors(Level level, BlockPos pos, Block block, Direction... directions) {
		level.updateNeighborsAt(pos, block);

		for (Direction dir : directions) {
			level.updateNeighborsAt(pos.relative(dir), block);
		}
	}

	public static boolean areItemsEqual(ItemStack firstItemStack, ItemStack secondItemStack, boolean exactComponentCheck) {
		return exactComponentCheck ? ItemStack.isSameItemSameComponents(firstItemStack, secondItemStack) : firstItemStack.is(secondItemStack.getItem());
	}

	public static boolean isInsideUnownedReinforcedBlocks(Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.Vec3 pos, float entityWidth) {
		float width = entityWidth * 0.8F;
		net.minecraft.world.phys.AABB inWallArea = net.minecraft.world.phys.AABB.ofSize(pos, width, 1.0E-6, width);

		return BlockPos.betweenClosedStream(inWallArea).anyMatch(testPos -> {
			BlockState wallState = level.getBlockState(testPos);

			return wallState.getBlock() instanceof net.geforcemods.securitycraft.api.IReinforcedBlock && wallState.isSuffocating(level, testPos) && (!(level.getBlockEntity(testPos) instanceof net.geforcemods.securitycraft.api.IOwnable ownable) || !ownable.isOwnedBy(player)) && net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(wallState.getCollisionShape(level, testPos).move(testPos.getX(), testPos.getY(), testPos.getZ()), net.minecraft.world.phys.shapes.Shapes.create(inWallArea), net.minecraft.world.phys.shapes.BooleanOp.AND);
		});
	}

	public static <T extends BlockEntity & IOwnable> boolean isAllowedToExtractFromProtectedObject(Direction side, T be) {
		return isAllowedToExtractFromProtectedObject(side, be, be.getLevel(), be.getBlockPos());
	}

	public static boolean isAllowedToExtractFromProtectedObject(Direction side, IOwnable ownable, Level level, BlockPos pos) {
		if (side != null && level != null) {
			BlockPos offsetPos = pos.relative(side);
			BlockEntity offsetBe = level.getBlockEntity(offsetPos);

			if (offsetBe instanceof ReinforcedHopperBlockEntity hopperBe) {
				if (!hopperBe.getOwner().isValidated())
					return false;
				else if (!ownable.getOwner().owns(hopperBe))
					return ownable instanceof IModuleInventory inv && inv.isAllowed(hopperBe.getOwner().getName());
				else
					return true;
			}
			else if (offsetBe instanceof IMSBlockEntity imsBe)
				return ownable.getOwner().owns(imsBe);
		}

		return false;
	}
}
