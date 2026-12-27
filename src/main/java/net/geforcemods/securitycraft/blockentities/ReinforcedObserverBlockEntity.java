package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedObserverBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Stores the owner and the disguise module of a reinforced observer. */
public class ReinforcedObserverBlockEntity extends DisguisableBlockEntity {
	public ReinforcedObserverBlockEntity(BlockPos pos, BlockState state) {
		super(SCContent.REINFORCED_OBSERVER_BLOCK_ENTITY, pos, state);
	}

	//mirrors upstream's onOwnerChanged: reset POWERED to false whenever ownership changes, so a re-owned
	//observer doesn't keep pulsing for whatever the previous owner last validated
	@Override
	public void setOwner(String name, String uuid) {
		if (level != null && !level.isClientSide()) {
			BlockState state = getBlockState();

			if (state.hasProperty(ReinforcedObserverBlock.POWERED))
				level.setBlockAndUpdate(worldPosition, state.setValue(ReinforcedObserverBlock.POWERED, false));
		}

		super.setOwner(name, uuid);
	}

	@Override
	public boolean needsValidation() {
		return true;
	}
}
