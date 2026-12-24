package net.geforcemods.securitycraft.fluids;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;

public class FakeWaterFluid extends WaterFluid {
	public FakeWaterFluid(Properties properties) {
		super(properties);
	}

	@Override
	protected boolean canConvertToSource(ServerLevel level) {
		return false;
	}

	@Override
	public BlockState createLegacyBlock(FluidState state) {
		return SCContent.FAKE_WATER_BLOCK.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
	}
}
