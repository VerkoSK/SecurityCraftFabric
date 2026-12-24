package net.geforcemods.securitycraft.misc;

import com.mojang.serialization.MapCodec;

import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedDispenserBlock;
import net.geforcemods.securitycraft.items.BlockReinforcerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Lets a Universal Block Reinforcer in a Reinforced Dispenser convert the block in front of it. */
public class ReinforceBlockDispenseBehavior implements DispenseBehavior {
	public static final ReinforceBlockDispenseBehavior INSTANCE = new ReinforceBlockDispenseBehavior();
	public static final MapCodec<ReinforceBlockDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

	private ReinforceBlockDispenseBehavior() {}

	@Override
	public DispenseResult execute(BlockSource source, ItemStack dispensed) {
		BlockState state = source.state();

		if (state.getBlock() instanceof ReinforcedDispenserBlock && dispensed.getItem() instanceof BlockReinforcerItem reinforcer) {
			ServerLevel level = source.level();
			BlockPos pos = source.pos().relative(state.getValue(DispenserBlock.FACING));

			if (reinforcer.convertBlock(level, pos, dispensed, ((IOwnable) source.blockEntity()).getOwner())) {
				dispensed.hurtAndBreak(1, level, null, i -> {});
				return DispenseResult.success(dispensed);
			}

			return DispenseResult.stoppingFailure(); //do not drop the reinforcer when there is no block to convert
		}

		return DispenseResult.failure();
	}

	@Override
	public MapCodec<ReinforceBlockDispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
