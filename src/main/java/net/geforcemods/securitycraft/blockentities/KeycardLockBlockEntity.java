package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Option.BooleanOption;
import net.geforcemods.securitycraft.items.KeycardItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class KeycardLockBlockEntity extends KeycardReaderBlockEntity {
	protected BooleanOption exactLevel = new BooleanOption("exactLevel", true);
	private boolean setUp = false;

	public KeycardLockBlockEntity(BlockPos pos, BlockState state) {
		super(SCContent.KEYCARD_LOCK_BLOCK_ENTITY, pos, state);
	}

	@Override
	public ItemInteractionResult onRightClickWithActionItem(ItemStack stack, InteractionHand hand, Player player, boolean isCodebreaker, boolean isKeycardHolder) {
		if (!isSetUp() && isOwnedBy(player)) {
			if (stack.getItem() instanceof KeycardItem item) {
				boolean[] levels = {
						false, false, false, false, false
				};
				String keySuffix;

				if (exactLevel.get()) {
					levels[item.getLevel()] = true;
					keySuffix = "exact";
				}
				else {
					for (int i = item.getLevel(); i < 5; i++) {
						levels[i] = true;
					}

					keySuffix = "above";
				}

				setUp = true;
				setAcceptedLevels(levels);
				setSignature(KeycardItem.getSignature(stack));
				PlayerUtils.sendMessageToPlayer(player, Utils.localize(getBlockState().getBlock().getDescriptionId()), Utils.localize("messages.securitycraft:keycard_lock.setup_successful." + keySuffix, item.getLevel() + 1), ChatFormatting.GREEN);
				return ItemInteractionResult.SUCCESS;
			}
			else {
				PlayerUtils.sendMessageToPlayer(player, Utils.localize(getBlockState().getBlock().getDescriptionId()), Utils.localize("messages.securitycraft:keycard_lock.not_set_up"), ChatFormatting.RED);
				return ItemInteractionResult.FAIL;
			}
		}

		return super.onRightClickWithActionItem(stack, hand, player, isCodebreaker, isKeycardHolder);
	}

	public boolean isSetUp() {
		return setUp;
	}

	@Override
	public void reset() {
		super.reset();
		setUp = false;
		acceptedLevels = new boolean[] {
				false, false, false, false, false
		};
	}

	@Override
	public <T> void onOptionChanged(Option<T> option) {
		if (option == exactLevel) {
			boolean[] acceptedLevels = getAcceptedLevels();
			boolean swap = false;

			for (int i = 0; i < acceptedLevels.length; i++) {
				if (swap)
					acceptedLevels[i] = !acceptedLevels[i];
				else if (acceptedLevels[i])
					swap = true;
			}
		}

		super.onOptionChanged(option);
	}

	@Override
	public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		tag.putBoolean("set_up", setUp);
	}

	@Override
	public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		if (tag.contains("set_up"))
			setUp = tag.getBoolean("set_up");
		else {
			//locks saved before the setup state was stored: set up if anything differs from the defaults
			boolean[] levels = getAcceptedLevels();

			setUp = getSignature() != 0 || !levels[0] || levels[1] || levels[2] || levels[3] || levels[4];
		}
	}

	@Override
	public ModuleType[] acceptedModules() {
		return new ModuleType[] {
				ModuleType.DENYLIST
		};
	}

	@Override
	public Option<?>[] customOptions() {
		return new Option[] {
				sendDenylistMessage, signalLength, disabled, exactLevel
		};
	}
}
