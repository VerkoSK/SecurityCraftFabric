package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Block entity of the reinforced buttons, levers and pressure plates: only the owner and players on an inserted
 * Allowlist Module may use them. Port of upstream's class of the same name. It keeps the "abstract" block entity type
 * these blocks had before (see SCContent), so blocks placed by an older build load into it with their owner intact.
 */
public class AllowlistOnlyBlockEntity extends CustomizableBlockEntity {
	public AllowlistOnlyBlockEntity(BlockPos pos, BlockState state) {
		super(SCContent.ABSTRACT_BLOCK_ENTITY, pos, state);
	}

	public boolean isAllowedToPress(Player player) {
		return isOwnedBy(player) || isAllowed(player);
	}

	@Override
	public ModuleType[] acceptedModules() {
		return new ModuleType[] {
				ModuleType.ALLOWLIST
		};
	}

	@Override
	public Option<?>[] customOptions() {
		return new Option[0];
	}

	@Override
	public String getModuleDescriptionId(String denotation, ModuleType module) {
		if (denotation.contains("pressure"))
			return super.getModuleDescriptionId("generic.reinforced_pressure_plate", module);
		else if (denotation.contains("button"))
			return super.getModuleDescriptionId("generic.reinforced_button", module);
		else if (denotation.contains("fence_gate"))
			return super.getModuleDescriptionId("generic.reinforced_fence_gate", module);
		else
			return super.getModuleDescriptionId(denotation, module);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		dropAllModules();
		super.preRemoveSideEffects(pos, state);
	}

	@Override
	public void onOwnerChanged(BlockState state, Level level, BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
		//the new owner gets the block switched off, so it can't keep a door open the previous owner had opened
		if (state.hasProperty(BlockStateProperties.POWERED)) {
			Block block = state.getBlock();

			level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.POWERED, false));
			level.updateNeighborsAt(pos, block);

			if (block instanceof FaceAttachedHorizontalDirectionalBlock)
				level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), block);
			else
				level.updateNeighborsAt(pos.below(), block);
		}

		super.onOwnerChanged(state, level, pos, player, oldOwner, newOwner);
	}

	private static Direction getConnectedDirection(BlockState state) {
		return switch (state.getValue(BlockStateProperties.ATTACH_FACE)) {
			case CEILING -> Direction.DOWN;
			case FLOOR -> Direction.UP;
			default -> state.getValue(BlockStateProperties.HORIZONTAL_FACING);
		};
	}
}
