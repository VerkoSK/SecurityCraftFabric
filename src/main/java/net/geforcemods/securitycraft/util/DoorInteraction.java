package net.geforcemods.securitycraft.util;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SCTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Disallows using items on protected doors, so wrenches from other mods cannot switch their state. */
public class DoorInteraction {
	private DoorInteraction() {}

	/** Whether nothing at all may happen when the stack is used on the block at the given position. */
	public static boolean isCancelled(Level level, BlockPos pos, ItemStack stack) {
		if (!isRestricted(stack))
			return false;

		Block block = level.getBlockState(pos).getBlock();

		return block == SCContent.REINFORCED_DOOR || block == SCContent.REINFORCED_BY_NAME.get("reinforced_iron_trapdoor") || block == SCContent.SCANNER_DOOR;
	}

	/** Whether the block may be used, but the item's own use on it may not happen. */
	public static boolean isItemUseDenied(Level level, BlockPos pos, ItemStack stack) {
		return isRestricted(stack) && level.getBlockState(pos).getBlock() == SCContent.KEYPAD_DOOR;
	}

	private static boolean isRestricted(ItemStack stack) {
		return !stack.isEmpty() && !(stack.getItem() instanceof BlockItem) && !stack.is(SCTags.Items.CAN_INTERACT_WITH_DOORS);
	}
}
