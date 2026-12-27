package net.geforcemods.securitycraft.blockentities;

import java.util.Optional;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Codebreakable;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Option.DisabledOption;
import net.geforcemods.securitycraft.api.Option.SendDenylistMessageOption;
import net.geforcemods.securitycraft.api.Option.SignalLengthOption;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.components.KeycardHolderData;
import net.geforcemods.securitycraft.items.KeycardItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.TeamUtils;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Programmable reader: right-click with a keycard to open its link screen (owner) or to try using an already-linked
 * card, right-click with a Keycard Holder to try every card inside it, right-click with a Codebreaker to try to hack
 * it. A correct card/hack pulses redstone. Ported from upstream's {@code KeycardReaderBlockEntity}, minus the
 * disguise module and the Sonic Security System lock (not ported).
 */
public class KeycardReaderBlockEntity extends CustomizableBlockEntity implements MenuProvider, ExtendedMenuProvider<BlockPos>, Codebreakable, ITickingBlockEntity, net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity {
	protected boolean[] acceptedLevels = {
			true, false, false, false, false
	};
	protected int signature = 0;
	protected SendDenylistMessageOption sendDenylistMessage = new SendDenylistMessageOption(true);
	protected SignalLengthOption signalLength = new SignalLengthOption(60);
	protected DisabledOption disabled = new DisabledOption(false);
	/** Ticks left until the signal is turned back off; driven by this block entity's own tick, not a scheduled block tick. */
	private int powerTicksLeft = 0;

	public KeycardReaderBlockEntity(BlockPos pos, BlockState state) {
		this(SCContent.KEYCARD_READER_BLOCK_ENTITY, pos, state);
	}

	public KeycardReaderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);

		for (int i = 0; i < 5; i++) {
			output.putBoolean("lvl" + (i + 1), acceptedLevels[i]);
		}

		output.putInt("signature", signature);

		if (powerTicksLeft > 0)
			output.putInt("powerTicksLeft", powerTicksLeft);
	}

	@Override
	public void loadAdditional(ValueInput input) {
		super.loadAdditional(input);

		for (int i = 0; i < 5; i++) {
			acceptedLevels[i] = input.getBooleanOr("lvl" + (i + 1), false);
		}

		signature = input.getIntOr("signature", 0);
		powerTicksLeft = input.getIntOr("powerTicksLeft", 0);
	}

	@Override
	public boolean shouldAttemptCodebreak(Player player) {
		if (isDisabled()) {
			if (player instanceof ServerPlayer serverPlayer) serverPlayer.sendSystemMessage(net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:scManual.disabled"), true);
			return false;
		}

		return !getBlockState().getValue(BlockStateProperties.POWERED);
	}

	@Override
	public void useCodebreaker(Player player) {
		if (level != null && !level.isClientSide())
			activate();
	}

	/** Handles clicking this reader/lock with a keycard, keycard holder, or codebreaker. */
	public net.minecraft.world.InteractionResult onRightClickWithActionItem(ItemStack stack, net.minecraft.world.InteractionHand hand, Player player, boolean isCodebreaker, boolean isKeycardHolder) {
		if (isCodebreaker)
			handleCodebreaking(player, hand);
		else {
			MutableComponent feedback = isKeycardHolder ? insertHolder(stack, player) : insertCard(stack, player);

			if (feedback != null)
				net.geforcemods.securitycraft.util.PlayerUtils.sendMessageToPlayer(player, Component.translatable(getBlockState().getBlock().getDescriptionId()), feedback, net.minecraft.ChatFormatting.RED);
		}

		return net.minecraft.world.InteractionResult.SUCCESS;
	}

	/** Tries every keycard in {@code holder}, stopping at the first that works. */
	public MutableComponent insertHolder(ItemStack holder, Player player) {
		MutableComponent feedback = null;
		KeycardHolderData data = holder.getOrDefault(SCContent.KEYCARD_HOLDER_DATA, KeycardHolderData.sized(net.geforcemods.securitycraft.items.KeycardHolderItem.SLOTS));
		java.util.List<ItemStack> cards = new java.util.ArrayList<>(data.cards());

		for (int i = 0; i < cards.size(); i++) {
			ItemStack keycard = cards.get(i).copy();

			if (keycard.getItem() instanceof KeycardItem && KeycardItem.isLinked(keycard)) {
				feedback = insertCard(keycard, player);

				if (feedback == null) {
					cards.set(i, keycard);
					holder.set(SCContent.KEYCARD_HOLDER_DATA, new KeycardHolderData(cards));
					return null;
				}
			}
		}

		return feedback == null ? Component.translatable("messages.securitycraft:keycard_holder.no_keycards") : Component.translatable("messages.securitycraft:keycard_holder.fail");
	}

	/** @return null on success, or a translated failure message */
	public MutableComponent insertCard(ItemStack stack, Player player) {
		Owner keycardOwner = new Owner(KeycardItem.getOwnerName(stack), KeycardItem.getOwnerUUID(stack));

		if (!TeamUtils.areOnSameTeam(getOwner(), keycardOwner) || !getOwner().getUUID().equals(keycardOwner.getUUID()))
			return Component.translatable("messages.securitycraft:keycard_acceptor.different_owner");

		Optional<String> usableBy = KeycardItem.getUsableBy(stack);

		if (usableBy.isPresent() && !usableBy.get().equals(player.getGameProfile().name()))
			return Component.translatable("messages.securitycraft:keycard_acceptor.cant_use");

		if (getSignature() != KeycardItem.getSignature(stack))
			return Component.translatable("messages.securitycraft:keycard_acceptor.wrong_signature");

		int keycardLevel = ((KeycardItem) stack.getItem()).getLevel();

		if (!getAcceptedLevels()[keycardLevel])
			return Component.translatable("messages.securitycraft:keycard_acceptor.wrong_level", keycardLevel + 1);

		//don't consider the reader powered if the signal length is 0: it needs to be toggle-able
		boolean powered = getBlockState().getValue(BlockStateProperties.POWERED) && getSignalLength() > 0;

		if (!powered) {
			if (KeycardItem.isLimited(stack)) {
				int usesLeft = KeycardItem.getUsesLeft(stack);

				if (usesLeft <= 0)
					return Component.translatable("messages.securitycraft:keycard_acceptor.no_uses");

				if (!player.isCreative())
					KeycardItem.setUsesLeft(stack, usesLeft - 1);
			}

			activate();
		}

		return null;
	}

	public void activate() {
		level.setBlockAndUpdate(worldPosition, getBlockState().cycle(BlockStateProperties.POWERED));
		BlockUtils.updateIndirectNeighbors(level, worldPosition, getBlockState().getBlock());
		powerTicksLeft = getSignalLength();
	}

	@Override
	public void tick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state) {
		if (state.getValue(BlockStateProperties.POWERED)) {
			if (powerTicksLeft > 0) {
				if (--powerTicksLeft == 0) {
					level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.POWERED, false));
					BlockUtils.updateIndirectNeighbors(level, pos, state.getBlock());
				}
			}
			else if (getSignalLength() > 0) {
				level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.POWERED, false));
				BlockUtils.updateIndirectNeighbors(level, pos, state.getBlock());
			}
		}
	}

	@Override
	public BlockPos getScreenOpeningData(ServerPlayer player) {
		return worldPosition;
	}

	@Override
	public <T> void onOptionChanged(Option<T> option) {
		if (option == signalLength && level != null) {
			powerTicksLeft = 0;
			level.setBlockAndUpdate(worldPosition, getBlockState().setValue(BlockStateProperties.POWERED, false));
			BlockUtils.updateIndirectNeighbors(level, worldPosition, getBlockState().getBlock());
		}

		super.onOptionChanged(option);
	}

	public void setAcceptedLevels(boolean[] acceptedLevels) {
		this.acceptedLevels = acceptedLevels;
		setChanged();
	}

	public boolean[] getAcceptedLevels() {
		return acceptedLevels;
	}

	public void setSignature(int signature) {
		this.signature = signature;
		setChanged();
	}

	public int getSignature() {
		return signature;
	}

	@Override
	public void onOwnerChanged(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
		reset();
		powerTicksLeft = 0;
		level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.POWERED, false));
		BlockUtils.updateIndirectNeighbors(level, pos, state.getBlock());
		super.onOwnerChanged(state, level, pos, player, oldOwner, newOwner);
	}

	public void reset() {
		acceptedLevels = new boolean[] {
				true, false, false, false, false
		};
		signature = 0;
		setChanged();
	}

	@Override
	public Object getRenderData() {
		return net.geforcemods.securitycraft.api.IDisguisable.getDisguisedBlockState(this).filter(disguisedState -> disguisedState.getBlock() != getBlockState().getBlock()).orElse(null);
	}

	@Override
	public ModuleType[] acceptedModules() {
		return new ModuleType[] {
				ModuleType.ALLOWLIST, ModuleType.DENYLIST, ModuleType.SMART, ModuleType.DISGUISE
		};
	}

	@Override
	public Option<?>[] customOptions() {
		return new Option[] {
				sendDenylistMessage, signalLength, disabled
		};
	}

	public boolean sendsDenylistMessage() {
		return sendDenylistMessage.get();
	}

	public int getSignalLength() {
		return signalLength.get();
	}

	public boolean isDisabled() {
		return disabled.get();
	}

	@Override
	public AbstractContainerMenu createMenu(int windowId, Inventory inv, Player player) {
		return new net.geforcemods.securitycraft.inventory.KeycardReaderMenu(windowId, level, worldPosition, inv);
	}

	@Override
	public Component getDisplayName() {
		return super.getDisplayName();
	}
}
