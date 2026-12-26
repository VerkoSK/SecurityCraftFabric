package net.geforcemods.securitycraft.blockentities;

import java.util.Optional;

import com.mojang.authlib.properties.PropertyMap;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.IViewActivated;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Option.BooleanOption;
import net.geforcemods.securitycraft.api.Option.DisabledOption;
import net.geforcemods.securitycraft.api.Option.DoubleOption;
import net.geforcemods.securitycraft.api.Option.RespectInvisibilityOption;
import net.geforcemods.securitycraft.api.Option.SignalLengthOption;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.RetinalScannerBlock;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RetinalScannerBlockEntity extends CustomizableBlockEntity implements IViewActivated, ITickingBlockEntity, net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity {
	private BooleanOption activatedByEntities = new BooleanOption("activatedByEntities", false);
	private BooleanOption sendMessage = new BooleanOption("sendMessage", true);
	private SignalLengthOption signalLength = new SignalLengthOption(60);
	private DoubleOption maximumDistance = new DoubleOption("maximumDistance", 5.0D, 0.1D, 25.0D, 0.1D) {
		@Override
		public String getKey(String denotation) {
			return "option.generic.viewActivated.maximumDistance";
		}
	};
	private DisabledOption disabled = new DisabledOption(false);
	private RespectInvisibilityOption respectInvisibility = new RespectInvisibilityOption();
	private ResolvableProfile ownerProfile;
	private int viewCooldown = 0;
	/** Ticks left until the signal is turned back off; driven by this block entity's own tick, not a scheduled block tick. */
	private int powerTicksLeft = 0;

	public RetinalScannerBlockEntity(BlockPos pos, BlockState state) {
		super(SCContent.RETINAL_SCANNER_BLOCK_ENTITY, pos, state);
	}

	@Override
	public void tick(Level level, BlockPos pos, BlockState state) {
		checkView(level, pos);

		if (state.getValue(RetinalScannerBlock.POWERED)) {
			if (powerTicksLeft > 0) {
				if (--powerTicksLeft == 0) {
					level.setBlockAndUpdate(pos, state.setValue(RetinalScannerBlock.POWERED, false));
					BlockUtils.updateIndirectNeighbors(level, pos, state.getBlock());
				}
			}
			else if (getSignalLength() > 0) {
				level.setBlockAndUpdate(pos, state.setValue(RetinalScannerBlock.POWERED, false));
				BlockUtils.updateIndirectNeighbors(level, pos, state.getBlock());
			}
		}
	}

	@Override
	public boolean onEntityViewed(LivingEntity entity, BlockHitResult hitResult) {
		if (isDisabled()) {
			if (entity instanceof Player player) {
				player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
				return true;
			}

			return false;
		}

		BlockState state = getBlockState();

		if (state.getValue(RetinalScannerBlock.FACING) != hitResult.getDirection())
			return false;

		int length = getSignalLength();

		if ((state.getValue(RetinalScannerBlock.POWERED) && length != 0) || isConsideredInvisible(entity))
			return false;

		if (entity instanceof Player player) {
			Owner viewingPlayer = ConfigHandler.SERVER.trickScannersWithPlayerHeads.get() && player.getItemBySlot(EquipmentSlot.HEAD).getItem() == Items.PLAYER_HEAD ? PlayerUtils.getSkullOwner(player) : new Owner(player);

			if (!isOwnedBy(viewingPlayer) && !isAllowed(viewingPlayer.getName())) {
				if (sendMessage.get())
					PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.RETINAL_SCANNER.getDescriptionId()), Utils.localize("messages.securitycraft:retinalScanner.notOwner", PlayerUtils.getOwnerComponent(getOwner())), ChatFormatting.RED);

				return true;
			}

			if (sendMessage.get())
				PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.RETINAL_SCANNER.getDescriptionId()), Utils.localize("messages.securitycraft:retinalScanner.hello", viewingPlayer.getName()), ChatFormatting.GREEN);
		}
		else if (activatedOnlyByPlayer())
			return false;

		boolean newPowered = length == 0 ? !state.getValue(RetinalScannerBlock.POWERED) : true;
		level.setBlockAndUpdate(worldPosition, state.setValue(RetinalScannerBlock.POWERED, newPowered));
		BlockUtils.updateIndirectNeighbors(level, worldPosition, SCContent.RETINAL_SCANNER);
		powerTicksLeft = newPowered ? length : 0;

		return true;
	}

	@Override
	public <T> void onOptionChanged(Option<T> option) {
		if (option == signalLength && level != null) {
			powerTicksLeft = 0;
			level.setBlockAndUpdate(worldPosition, getBlockState().setValue(RetinalScannerBlock.POWERED, false));
			BlockUtils.updateIndirectNeighbors(level, worldPosition, getBlockState().getBlock());
		}

		super.onOptionChanged(option);
	}

	@Override
	public int getDefaultViewCooldown() {
		return getSignalLength() + 30;
	}

	@Override
	public int getViewCooldown() {
		return viewCooldown;
	}

	@Override
	public void setViewCooldown(int viewCooldown) {
		//not persisted (see load/saveAdditional), so this must not call setChanged() - doing so every tick while the
		//cooldown counts down needlessly marks the chunk dirty and re-fires the neighbour signal update every tick
		this.viewCooldown = viewCooldown;
	}

	@Override
	public boolean activatedOnlyByPlayer() {
		return !activatedByEntities.get();
	}

	public int getSignalLength() {
		return signalLength.get();
	}

	public boolean isDisabled() {
		return disabled.get();
	}

	@Override
	public double getMaximumDistance() {
		return maximumDistance.get();
	}

	@Override
	public ModuleType[] acceptedModules() {
		return new ModuleType[] {
				ModuleType.ALLOWLIST, ModuleType.DISGUISE
		};
	}

	@Override
	public Option<?>[] customOptions() {
		return new Option[] {
				activatedByEntities, sendMessage, signalLength, disabled, maximumDistance, respectInvisibility
		};
	}

	@Override
	public void setOwner(String name, String uuid) {
		super.setOwner(name, uuid);

		if (name != null && !name.isEmpty() && !name.equals("owner")) {
			setOwnerProfile(new ResolvableProfile(Optional.of(name), Optional.empty(), new PropertyMap()));
		}
	}

	public void setOwnerProfile(ResolvableProfile ownerProfile) {
		this.ownerProfile = ownerProfile;
		updateOwnerProfile();
	}

	private void updateOwnerProfile() {
		if (ownerProfile != null && !ownerProfile.isResolved()) {
			ownerProfile.resolve().thenAcceptAsync(ownerProfile -> {
				this.ownerProfile = ownerProfile;
				setChanged();
				sync();
			}, SkullBlockEntity.CHECKED_MAIN_THREAD_EXECUTOR);
		}
		else {
			setChanged();
			sync();
		}
	}

	public ResolvableProfile getPlayerProfile() {
		return ownerProfile;
	}

	@Override
	public void saveAdditional(CompoundTag tag, HolderLookup.Provider lookupProvider) {
		super.saveAdditional(tag, lookupProvider);

		if (powerTicksLeft > 0)
			tag.putInt("powerTicksLeft", powerTicksLeft);

		if (!StringUtil.isNullOrEmpty(getOwner().getName()) && !getOwner().getName().equals("owner") && ownerProfile != null)
			tag.put("ownerProfile", ResolvableProfile.CODEC.encodeStart(NbtOps.INSTANCE, ownerProfile).getOrThrow());
	}

	@Override
	public void loadAdditional(CompoundTag tag, HolderLookup.Provider lookupProvider) {
		super.loadAdditional(tag, lookupProvider);

		if (tag.contains("powerTicksLeft"))
			powerTicksLeft = tag.getInt("powerTicksLeft");

		if (tag.contains("ownerProfile")) {
			CompoundTag ownerProfileTag = tag.getCompound("ownerProfile");

			if (ownerProfileTag.contains("Name"))
				ownerProfileTag.putString("name", ownerProfileTag.getString("Name"));

			ResolvableProfile.CODEC.parse(NbtOps.INSTANCE, ownerProfileTag).resultOrPartial(name -> net.geforcemods.securitycraft.SecurityCraft.LOGGER.error("Failed to load profile from player head: {}", name)).ifPresent(this::setOwnerProfile);
		}
		else if (!StringUtil.isNullOrEmpty(getOwner().getName()) && !getOwner().getName().equals("owner")) {
			setOwnerProfile(new ResolvableProfile(Optional.of(getOwner().getName()), Optional.empty(), new PropertyMap()));
		}
	}

	@Override
	public boolean isConsideredInvisible(LivingEntity entity) {
		return respectInvisibility.isConsideredInvisible(entity);
	}
	@Override
	public Object getRenderData() {
		BlockState disguised = net.geforcemods.securitycraft.api.IDisguisable.getDisguisedBlockState(this).orElse(null);

		return disguised != null && disguised.getBlock() != SCContent.RETINAL_SCANNER ? disguised : null;
	}
}
