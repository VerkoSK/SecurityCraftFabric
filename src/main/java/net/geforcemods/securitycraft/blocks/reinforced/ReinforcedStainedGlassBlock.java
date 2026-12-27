package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.util.CommonColors;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ReinforcedStainedGlassBlock extends ReinforcedGlassBlock implements BeaconBeamBlock {
	public ReinforcedStainedGlassBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public int getColor() {
		return getVanillaBlock() instanceof BeaconBeamBlock beaconBeamBlock ? beaconBeamBlock.getColor() : CommonColors.TEXTURE_TINT_COLORS.white();
	}
}
