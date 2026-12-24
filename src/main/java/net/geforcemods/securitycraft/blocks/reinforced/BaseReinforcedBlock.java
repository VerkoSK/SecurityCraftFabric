package net.geforcemods.securitycraft.blocks.reinforced;

import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A blast-resistant ("reinforced") version of a vanilla block. Reinforced blocks look identical to their
 * vanilla counterparts, are effectively immune to explosions, and — through {@link OwnableBlock} — can only be
 * mined by the player who placed them.
 */
public class BaseReinforcedBlock extends OwnableBlock implements IReinforcedBlock {
	public BaseReinforcedBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
		if (getVanillaBlock() instanceof HalfTransparentBlock)
			return adjacentBlockState.getBlock() == this || super.skipRendering(state, adjacentBlockState, side);

		return false;
	}
}
