package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.WitherRoseBlock;
import net.minecraft.world.level.block.LilyPadBlock;
import net.minecraft.world.level.block.NetherRootsBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.NetherSproutsBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.NetherFungusBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.geforcemods.securitycraft.SCTags;
import net.geforcemods.securitycraft.SCContent;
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


	@Override
	public Boolean canSustainPlant(BlockState soilState, BlockGetter level, BlockPos soilPos, BlockState plant) {
		Block plantable = plant.getBlock();

		if (plant.is(Blocks.CACTUS))
			return soilState.is(SCTags.Blocks.REINFORCED_SAND);
		else if (plantable instanceof VegetationBlock) {
			boolean condition = false;

			if (plantable instanceof AzaleaBlock || plantable instanceof MangrovePropaguleBlock)
				condition = isReinforced(soilState, Blocks.CLAY) || soilState.is(SCTags.Blocks.REINFORCED_DIRT);
			else if (plantable instanceof NetherFungusBlock || plantable instanceof NetherSproutsBlock || plantable instanceof NetherRootsBlock)
				condition = isReinforced(soilState, Blocks.SOUL_SOIL) || soilState.is(SCTags.Blocks.REINFORCED_DIRT);
			else if (plantable instanceof LilyPadBlock)
				condition = (level.getFluidState(soilPos).getType() == SCContent.FAKE_WATER || isReinforced(soilState, Blocks.ICE)) && level.getFluidState(soilPos.above()).getType() == Fluids.EMPTY;
			else if (plantable instanceof WitherRoseBlock)
				condition = isReinforced(soilState, Blocks.NETHERRACK) || isReinforced(soilState, Blocks.SOUL_SAND) || isReinforced(soilState, Blocks.SOUL_SOIL) || soilState.is(SCTags.Blocks.REINFORCED_DIRT);
			else if (plantable instanceof NetherWartBlock)
				condition = isReinforced(soilState, Blocks.SOUL_SAND);

			if (condition)
				return true;
		}
		else if (plant.is(Blocks.SUGAR_CANE)) {
			boolean isBeach = soilState.is(SCTags.Blocks.REINFORCED_DIRT) || soilState.is(SCTags.Blocks.REINFORCED_SAND);
			boolean hasWater = false;

			for (Direction face : Direction.Plane.HORIZONTAL) {
				BlockState blockState = level.getBlockState(soilPos.relative(face));
				FluidState fluidState = level.getFluidState(soilPos.relative(face));

				hasWater |= blockState.is(Blocks.FROSTED_ICE);
				hasWater |= fluidState.is(FluidTags.WATER);

				if (hasWater)
					break; //No point continuing.
			}

			return isBeach && hasWater;
		}

		return null;
	}

	private static boolean isReinforced(BlockState state, Block vanilla) {
		return state.getBlock() instanceof IReinforcedBlock reinforced && reinforced.getVanillaBlock() == vanilla;
	}

	@Override
	public boolean preventsTreeDirt() {
		return true;
	}
}
