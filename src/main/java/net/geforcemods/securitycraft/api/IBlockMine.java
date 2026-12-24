package net.geforcemods.securitycraft.api;

import net.minecraft.world.level.block.Block;

/** Block mines, which expose the block they are disguised as. */
public interface IBlockMine {
	public Block getBlockDisguisedAs();
}
