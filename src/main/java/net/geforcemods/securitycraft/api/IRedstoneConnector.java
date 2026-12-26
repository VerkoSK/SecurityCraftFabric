package net.geforcemods.securitycraft.api;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** A block that decides itself from which sides redstone dust connects to it. */
public interface IRedstoneConnector {
	/** The level and position are {@code null} when redstone dust asks, so they must not be used. */
	boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction side);
}
