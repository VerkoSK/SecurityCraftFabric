package net.geforcemods.securitycraft.misc;

import java.util.Optional;

import net.fabricmc.loader.api.FabricLoader;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.blocks.mines.BaseFullMineBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/** Replaces what the F3 screen says about the targeted block and fluid, so that it does not give disguises away. */
public class F3Spoofer {
	private F3Spoofer() {}

	public static BlockState spoofBlockState(BlockState originalState, BlockPos pos) {
		if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
			Optional<BlockState> shownState = IDisguisable.getShownState(Minecraft.getInstance().level.getBlockEntity(pos));

			if (shownState.isPresent())
				return shownState.get();
			else if (originalState.getBlock() instanceof BaseFullMineBlock mine) //keeps the shared properties, as the default state could differ from what the mine looks like
				return mine.getBlockDisguisedAs().withPropertiesOf(originalState);
		}

		return originalState;
	}

	public static FluidState spoofFluidState(FluidState originalState) {
		Fluid originalFluid = originalState.getType();

		if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
			if (originalFluid == SCContent.FAKE_WATER)
				return Fluids.WATER.defaultFluidState().setValue(FlowingFluid.FALLING, originalState.getValue(FlowingFluid.FALLING));
			else if (originalFluid == SCContent.FLOWING_FAKE_WATER)
				return Fluids.FLOWING_WATER.defaultFluidState().setValue(FlowingFluid.FALLING, originalState.getValue(FlowingFluid.FALLING)).setValue(FlowingFluid.LEVEL, originalState.getValue(FlowingFluid.LEVEL));
			else if (originalFluid == SCContent.FAKE_LAVA)
				return Fluids.LAVA.defaultFluidState().setValue(FlowingFluid.FALLING, originalState.getValue(FlowingFluid.FALLING));
			else if (originalFluid == SCContent.FLOWING_FAKE_LAVA)
				return Fluids.FLOWING_LAVA.defaultFluidState().setValue(FlowingFluid.FALLING, originalState.getValue(FlowingFluid.FALLING)).setValue(FlowingFluid.LEVEL, originalState.getValue(FlowingFluid.LEVEL));
		}

		return originalState;
	}
}
