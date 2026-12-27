package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ReinforcedTintedGlassBlock extends ReinforcedGlassBlock {
	public ReinforcedTintedGlassBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state) {
		return false;
	}

	@Override
	protected int getLightDampening(BlockState state) {
		return 15;
	}
}
