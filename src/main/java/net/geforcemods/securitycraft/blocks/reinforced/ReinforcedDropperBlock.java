package net.geforcemods.securitycraft.blocks.reinforced;

import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.geforcemods.securitycraft.blockentities.ReinforcedDropperBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The reinforced counterpart of vanilla's dropper. Like upstream's, it extends {@link ReinforcedDispenserBlock} and not
 * vanilla's {@code DropperBlock}, so inserting into the container it faces is reimplemented here.
 */
public class ReinforcedDropperBlock extends ReinforcedDispenserBlock {
	private static final DispenseItemBehavior DISPENSE_BEHAVIOUR = new DefaultDispenseItemBehavior();

	public ReinforcedDropperBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public DispenseItemBehavior getDispenseMethod(Level level, ItemStack stack) {
		return DISPENSE_BEHAVIOUR;
	}

	@Override
	protected void dispenseFrom(ServerLevel level, BlockState state, BlockPos pos) {
		if (level.getBlockEntity(pos) instanceof ReinforcedDropperBlockEntity be) {
			int randomSlot = be.getRandomSlot(level.getRandom());

			if (randomSlot < 0) {
				level.levelEvent(LevelEvent.SOUND_DISPENSER_FAIL, pos, 0);
				return;
			}

			ItemStack dispenseStack = be.getItem(randomSlot);
			Direction direction = be.getBlockState().getValue(FACING);
			Direction side = direction.getOpposite();
			BlockPos targetPos = pos.relative(direction);
			Container container = HopperBlockEntity.getContainerAt(level, targetPos);

			if (container != null) {
				if (HopperBlockEntity.addItem(be, container, dispenseStack.copyWithCount(1), side).isEmpty()) {
					ItemStack remainder = dispenseStack.copy();

					remainder.shrink(1);
					be.setItem(randomSlot, remainder);
				}

				return;
			}

			Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, targetPos, side);

			if (storage != null)
				StorageUtil.move(InventoryStorage.of(be, null).getSlot(randomSlot), storage, variant -> true, 1, null);
			else
				be.setItem(randomSlot, DISPENSE_BEHAVIOUR.dispense(new BlockSource(level, pos, state, be), dispenseStack));
		}
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ReinforcedDropperBlockEntity(pos, state);
	}

	@Override
	public Block getVanillaBlock() {
		return Blocks.DROPPER;
	}
}
