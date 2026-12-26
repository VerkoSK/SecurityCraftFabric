package net.geforcemods.securitycraft.util;

import java.util.Set;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDoorActivator;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.blockentities.InventoryScannerBlockEntity;
import net.geforcemods.securitycraft.blocks.SecurityCameraBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedButtonBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPressurePlateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Port of upstream's {@code BlockUtils#hasActiveSCBlockNextTo} together with its registered door activators
 * ({@code CommonDoorActivator}, the reinforced pressure plates, the reinforced redstone block and the inventory
 * scanner): decides whether a reinforced door/trapdoor next to {@code pos} should be open. An activator counts when
 * it is directly adjacent, or one block away behind a block it fully powers (e.g. a reinforced lever on the wall
 * next to the door), and only if it belongs to the same owner as the door.
 */
public final class DoorActivatorUtils {
	private static Set<Block> commonActivators;

	private DoorActivatorUtils() {}

	private static Set<Block> commonActivators() {
		if (commonActivators == null) {
			commonActivators = Set.of(
					SCContent.BLOCK_CHANGE_DETECTOR,
					SCContent.KEYCARD_LOCK,
					SCContent.KEYCARD_READER,
					SCContent.KEYPAD,
					SCContent.KEY_PANEL,
					SCContent.LASER_BLOCK,
					SCContent.PANIC_BUTTON,
					SCContent.PORTABLE_RADAR,
					SCContent.REINFORCED_BY_NAME.get("reinforced_lever"),
					SCContent.REINFORCED_BY_NAME.get("reinforced_observer"),
					SCContent.RETINAL_SCANNER,
					SCContent.RIFT_STABILIZER,
					SCContent.SECURE_TRADING_STATION,
					SCContent.SECURITY_CAMERA);
		}

		return commonActivators;
	}

	public static boolean hasActiveSCBlockNextTo(Level level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		IOwnable door = be instanceof IOwnable ownable ? ownable : null;

		for (Direction dir : Direction.values()) {
			BlockPos offsetPos = pos.relative(dir);
			BlockState offsetState = level.getBlockState(offsetPos);

			if (isActiveAndOwned(level, offsetPos, offsetState, door, dir, 1))
				return true;

			if (level.getSignal(offsetPos, dir) == 15 && !offsetState.isSignalSource()) {
				for (Direction dirOffset : Direction.values()) {
					if (dirOffset.getOpposite() == dir)
						continue;

					BlockPos newOffsetPos = offsetPos.relative(dirOffset);

					if (isActiveAndOwned(level, newOffsetPos, level.getBlockState(newOffsetPos), door, dirOffset, 2))
						return true;
				}
			}
		}

		return false;
	}

	private static boolean isActiveAndOwned(Level level, BlockPos pos, BlockState state, IOwnable door, Direction direction, int distance) {
		BlockEntity be = level.getBlockEntity(pos);

		return isPowering(state, be, direction, distance) && (!(be instanceof IOwnable ownable) || ownable.getOwner().owns(door));
	}

	private static boolean isPowering(BlockState state, BlockEntity be, Direction direction, int distance) {
		Block block = state.getBlock();

		if (block instanceof ReinforcedPressurePlateBlock)
			return state.getValue(BlockStateProperties.POWERED) && (distance < 2 || direction == Direction.UP);

		if (block == SCContent.REINFORCED_BY_NAME.get("reinforced_redstone_block"))
			return distance == 1;

		if (be instanceof InventoryScannerBlockEntity scanner)
			return scanner.isProvidingPower();

		if (!commonActivators().contains(block) && !(block instanceof ReinforcedButtonBlock) && !(block instanceof IDoorActivator))
			return false;

		if (!state.hasProperty(BlockStateProperties.POWERED) || !state.getValue(BlockStateProperties.POWERED))
			return false;

		if (distance == 2) {
			//checking that e.g. a lever/button is correctly attached to the block
			if (state.hasProperty(BlockStateProperties.ATTACH_FACE) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
				Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
				AttachFace attachFace = state.getValue(BlockStateProperties.ATTACH_FACE);

				switch (direction.getAxis()) {
					case X, Z:
						if (attachFace != AttachFace.WALL || direction != facing)
							return false;

						break;
					case Y:
						if ((direction == Direction.UP && attachFace != AttachFace.FLOOR) || (direction == Direction.DOWN && attachFace != AttachFace.CEILING))
							return false;

						break;
				}
			}
			else if (state.hasProperty(BlockStateProperties.FACING))
				return state.getValue(BlockStateProperties.FACING) == direction;
			else if (state.hasProperty(SecurityCameraBlock.FACING))
				return state.getValue(SecurityCameraBlock.FACING) == direction;
		}

		return true;
	}
}
