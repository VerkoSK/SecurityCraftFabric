package net.geforcemods.securitycraft.blocks;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.core.Direction;
import java.util.function.Supplier;

import net.geforcemods.securitycraft.misc.CustomDamageSources;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/** Looks exactly like water and hurts anything that swims in it. 1:1 with upstream's block of the same name. */
public class FakeWaterBlock extends LiquidBlock {
	public FakeWaterBlock(BlockBehaviour.Properties properties, Supplier<? extends FlowingFluid> fluid) {
		super(fluid.get(), properties);
	}

	@Override
	public net.minecraft.network.chat.MutableComponent getName() {
		//the whole point is that it cannot be told apart from real water, so it borrows water's name everywhere it shows (JEI, tooltips)
		return net.minecraft.world.level.block.Blocks.WATER.getName();
	}

	@Override
	public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean stillInside) {
		if (!level.isClientSide() && !(entity instanceof ItemEntity) && !(entity instanceof Boat) && (!(entity instanceof Player player) || (!player.isCreative() && !(player.getVehicle() instanceof Boat))))
			entity.hurt(CustomDamageSources.fakeWater(level.registryAccess()), 4F);
	}

	@Override
	public BlockState getAppearance(BlockState state, BlockAndLightGetter level, BlockPos pos, Direction side, BlockState queryState, BlockPos queryPos) {
		return Blocks.WATER.defaultBlockState().setValue(LEVEL, state.getValue(LEVEL));
	}
}
