package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ReinforcedStainedGlassBlock extends ReinforcedGlassBlock implements BeaconBeamBlock {
	public ReinforcedStainedGlassBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public DyeColor getColor() {
		return getVanillaBlock() instanceof BeaconBeamBlock beaconBeamBlock ? beaconBeamBlock.getColor() : DyeColor.WHITE;
	}
}
