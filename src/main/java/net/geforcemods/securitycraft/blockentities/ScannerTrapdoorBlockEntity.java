package net.geforcemods.securitycraft.blockentities;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.IViewActivated;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Option.BooleanOption;
import net.geforcemods.securitycraft.api.Option.DisabledOption;
import net.geforcemods.securitycraft.api.Option.DoubleOption;
import net.geforcemods.securitycraft.api.Option.IntOption;
import net.geforcemods.securitycraft.api.Option.RespectInvisibilityOption;
import net.geforcemods.securitycraft.api.Option.SignalLengthOption;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.ScannerTrapdoorBlock;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Block entity for the {@link ScannerTrapdoorBlock}: owner, allowlist module and the view-scan logic. */
public class ScannerTrapdoorBlockEntity extends CustomizableBlockEntity implements IViewActivated, ITickingBlockEntity, net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity {
	private BooleanOption sendMessage = new BooleanOption("sendMessage", true);
	//upstream defaults this to 0 (no auto-close, pure toggle-on-view) unlike RetinalScannerBlockEntity's redstone
	//signal, which does default to 60; SignalLengthOption's 0-400 range still lets the owner opt into a timed close
	private SignalLengthOption signalLength = new SignalLengthOption(0);
	private DoubleOption maximumDistance = new DoubleOption("maximumDistance", 5.0D, 0.1D, 25.0D, 0.1D) {
		@Override
		public String getKey(String denotation) {
			return "option.generic.viewActivated.maximumDistance";
		}
	};
	private DisabledOption disabled = new DisabledOption(false);
	private RespectInvisibilityOption respectInvisibility = new RespectInvisibilityOption();
	private int viewCooldown = 0;
	/** Ticks left until the trapdoor closes again; driven by this block entity's own tick, not a scheduled block tick. */
	private int closeTicksLeft = 0;

	public ScannerTrapdoorBlockEntity(BlockPos pos, BlockState state) {
		super(SCContent.SCANNER_TRAPDOOR_BLOCK_ENTITY, pos, state);
	}

	@Override
	public void tick(Level level, BlockPos pos, BlockState state) {
		checkView(level, pos);

		if (state.getBlock() instanceof ScannerTrapdoorBlock block && state.getValue(TrapDoorBlock.OPEN)) {
			if (closeTicksLeft > 0) {
				if (--closeTicksLeft == 0)
					block.activate(level, worldPosition);
			}
			else if (signalLength.get() > 0) {
				block.activate(level, worldPosition);
			}
		}
	}

	@Override
	public boolean onEntityViewed(LivingEntity entity, BlockHitResult hitResult) {
		if (isConsideredInvisible(entity))
			return false;

		BlockState state = getBlockState();

		if (!(state.getBlock() instanceof ScannerTrapdoorBlock block) || !(entity instanceof Player player))
			return false;

		//a disguised trapdoor can be looked at from any side
		boolean correctFace = isModuleEnabled(ModuleType.DISGUISE) || (state.getValue(TrapDoorBlock.OPEN) ? hitResult.getDirection().getAxis() == state.getValue(HorizontalDirectionalBlock.FACING).getAxis() : hitResult.getDirection().getAxis() == Direction.Axis.Y);

		if (!correctFace)
			return false;

		if (isDisabled()) {
			player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
			return true;
		}

		Owner viewer = ConfigHandler.SERVER.trickScannersWithPlayerHeads.get() && player.getItemBySlot(EquipmentSlot.HEAD).getItem() == Items.PLAYER_HEAD ? PlayerUtils.getSkullOwner(player) : new Owner(player);

		if (!isOwnedBy(viewer) && !isAllowed(viewer.getName())) {
			if (sendMessage.get())
				PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.SCANNER_TRAPDOOR.getDescriptionId()), Utils.localize("messages.securitycraft:retinalScanner.notOwner", PlayerUtils.getOwnerComponent(getOwner())), ChatFormatting.RED);

			return true;
		}

		boolean willOpen = !state.getValue(TrapDoorBlock.OPEN);

		block.activate(level, worldPosition);

		if (willOpen) {
			if (sendMessage.get())
				PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.SCANNER_TRAPDOOR.getDescriptionId()), Utils.localize("messages.securitycraft:retinalScanner.hello", viewer.getName()), ChatFormatting.GREEN);

			//matches upstream: a signal length of 0 means no scheduled auto-close at all, only another look toggles it
			if (signalLength.get() > 0)
				closeTicksLeft = signalLength.get();
		}
		else
			closeTicksLeft = 0;

		return true;
	}

	@Override
	public int getViewCooldown() {
		return viewCooldown;
	}

	@Override
	public void setViewCooldown(int viewCooldown) {
		//not persisted, so this must not call setChanged() every tick during the countdown (see RetinalScannerBlockEntity)
		this.viewCooldown = viewCooldown;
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
				sendMessage, signalLength, disabled, maximumDistance, respectInvisibility
		};
	}

	@Override
	public boolean isConsideredInvisible(LivingEntity entity) {
		return respectInvisibility.isConsideredInvisible(entity);
	}

	@Override
	public void saveAdditional(CompoundTag tag, HolderLookup.Provider lookupProvider) {
		super.saveAdditional(tag, lookupProvider);

		if (closeTicksLeft > 0)
			tag.putInt("closeTicksLeft", closeTicksLeft);
	}

	@Override
	public void loadAdditional(CompoundTag tag, HolderLookup.Provider lookupProvider) {
		super.loadAdditional(tag, lookupProvider);

		if (tag.contains("closeTicksLeft"))
			closeTicksLeft = tag.getInt("closeTicksLeft");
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
