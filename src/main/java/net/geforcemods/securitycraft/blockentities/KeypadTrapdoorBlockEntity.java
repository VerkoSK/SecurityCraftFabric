package net.geforcemods.securitycraft.blockentities;

import java.util.UUID;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Option.DisabledOption;
import net.geforcemods.securitycraft.api.Option.SendAllowlistMessageOption;
import net.geforcemods.securitycraft.api.Option.SendDenylistMessageOption;
import net.geforcemods.securitycraft.api.Option.SignalLengthOption;
import net.geforcemods.securitycraft.api.Option.SmartModuleCooldownOption;
import net.geforcemods.securitycraft.api.PasscodeProtected;
import net.geforcemods.securitycraft.blocks.KeypadTrapdoorBlock;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.PasscodeUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The keypad trapdoor's block entity: owner + salted passcode + the module/option system (allowlist, denylist,
 * smart, harming, disguise). A correct code toggles the trapdoor open instead of pulsing redstone.
 */
public class KeypadTrapdoorBlockEntity extends CustomizableBlockEntity implements PasscodeProtected, net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity {
	private DisabledOption disabled = new DisabledOption(false);
	private SendAllowlistMessageOption sendAllowlistMessage = new SendAllowlistMessageOption(false);
	private SendDenylistMessageOption sendDenylistMessage = new SendDenylistMessageOption(true);
	private SmartModuleCooldownOption smartModuleCooldown = new SmartModuleCooldownOption();
	private SignalLengthOption signalLength = new SignalLengthOption(60);
	private long cooldownEnd = 0;
	private String salt = UUID.randomUUID().toString();
	private String passcodeHash = null;

	public KeypadTrapdoorBlockEntity(BlockPos pos, BlockState state) {
		super(SCContent.KEYPAD_TRAPDOOR_BLOCK_ENTITY, pos, state);
	}

	@Override
	public boolean hasPasscode() {
		return passcodeHash != null;
	}

	@Override
	public void setPasscode(String passcode) {
		salt = UUID.randomUUID().toString();
		passcodeHash = PasscodeUtils.hash(passcode, salt);
		setChanged();
		sync();
	}

	@Override
	public boolean checkPasscode(String attempt) {
		return hasPasscode() && PasscodeUtils.matches(passcodeHash, PasscodeUtils.hash(attempt, salt));
	}

	@Override
	public void activate(ServerLevel level) {
		if (getBlockState().getBlock() instanceof KeypadTrapdoorBlock block)
			block.activate(level, worldPosition, getSignalLength());
	}

	@Override
	public boolean shouldAttemptCodebreak(net.minecraft.world.entity.player.Player player) {
		if (isDisabled()) {
			player.sendOverlayMessage(net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:scManual.disabled"));
			return false;
		}

		return !getBlockState().getValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN) && PasscodeProtected.super.shouldAttemptCodebreak(player);
	}

	@Override
	public <T> void onOptionChanged(Option<T> option) {
		if ((option == disabled && disabled.get() || option == signalLength) && getBlockState().getValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN)) {
			level.setBlockAndUpdate(worldPosition, getBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, false));
			level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
		}

		super.onOptionChanged(option);
	}

	public int getSignalLength() {
		return signalLength.get();
	}

	@Override
	public void startCooldown() {
		if (!isOnCooldown()) {
			cooldownEnd = System.currentTimeMillis() + smartModuleCooldown.get() * 50L;
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
			setChanged();
		}
	}

	@Override
	public long getCooldownEnd() {
		return cooldownEnd;
	}

	@Override
	public boolean isOnCooldown() {
		return System.currentTimeMillis() < getCooldownEnd();
	}

	public boolean isDisabled() {
		return disabled.get();
	}

	public boolean sendsAllowlistMessage() {
		return sendAllowlistMessage.get();
	}

	public boolean sendsDenylistMessage() {
		return sendDenylistMessage.get();
	}

	@Override
	public ModuleType[] acceptedModules() {
		return new ModuleType[] {
				ModuleType.ALLOWLIST, ModuleType.DENYLIST, ModuleType.SMART, ModuleType.HARMING, ModuleType.DISGUISE
		};
	}

	@Override
	public Option<?>[] customOptions() {
		return new Option[] {
				sendAllowlistMessage, sendDenylistMessage, disabled, smartModuleCooldown, signalLength
		};
	}

	@Override
	public void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);

		long cooldownLeft = getCooldownEnd() - System.currentTimeMillis();

		output.putString("salt", salt);
		output.putLong("cooldownLeft", cooldownLeft <= 0 ? -1 : cooldownLeft);

		if (passcodeHash != null)
			output.putString("passcodeHash", passcodeHash);
	}

	@Override
	public void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		salt = input.getStringOr("salt", salt);
		cooldownEnd = System.currentTimeMillis() + input.getLongOr("cooldownLeft", 0L);
		passcodeHash = input.getString("passcodeHash").orElse(null);
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		CompoundTag tag = super.getUpdateTag(registries);

		tag.remove("passcodeHash");
		tag.remove("salt");
		return tag;
	}
	@Override
	public Object getRenderData() {
		BlockState selfState = getBlockState();
		BlockState disguised = net.geforcemods.securitycraft.api.IDisguisable.getDisguisedBlockState(this).orElse(null);

		if (disguised == null || disguised.getBlock() == selfState.getBlock())
			return null;

		if (disguised.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock && selfState.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock) {
			disguised = disguised
					.setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, selfState.getValue(net.minecraft.world.level.block.TrapDoorBlock.FACING))
					.setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, selfState.getValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN))
					.setValue(net.minecraft.world.level.block.TrapDoorBlock.HALF, selfState.getValue(net.minecraft.world.level.block.TrapDoorBlock.HALF));
		}

		return disguised;
	}
}
