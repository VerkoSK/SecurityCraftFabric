package net.geforcemods.securitycraft.util;

import net.minecraft.core.BlockPos;

/** A block entity that has to prepare itself before a reinforced piston moves it. */
public interface IPistonMoveListener {
	void prePistonPushSideEffects(BlockPos pos);
}
