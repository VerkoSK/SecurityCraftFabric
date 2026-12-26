package net.geforcemods.securitycraft.blockentities;

import java.util.List;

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
import net.geforcemods.securitycraft.blocks.ScannerDoorBlock;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Lower-half block entity for the {@link ScannerDoorBlock}: owner, allowlist module and the view-scan logic. */
public class ScannerDoorBlockEntity extends CustomizableBlockEntity implements IViewActivated, ITickingBlockEntity, net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity {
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
	/** Ticks left until the door closes again; driven by this block entity's own tick, not a scheduled block tick. */
	private int closeTicksLeft = 0;

	public ScannerDoorBlockEntity(BlockPos pos, BlockState state) {
		super(SCContent.SCANNER_DOOR_BLOCK_ENTITY, pos, state);
	}

	@Override
	public void tick(Level level, BlockPos pos, BlockState state) {
		checkView(level, pos);

		if (state.getBlock() instanceof ScannerDoorBlock block && state.getValue(DoorBlock.OPEN)) {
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
	public void checkView(Level level, BlockPos pos) {
		if (getViewCooldown() > 0) {
			setViewCooldown(getViewCooldown() - 1);
			return;
		}

		double maximumDistance = getMaximumDistance();
		List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(maximumDistance), e -> e.canBeSeenByAnyone() && !isConsideredInvisible(e) && (!activatedOnlyByPlayer() || e instanceof Player));

		for (LivingEntity entity : entities) {
			double eyeHeight = entity.getEyeHeight();
			Vec3 lookVec = new Vec3(entity.getX() + (entity.getLookAngle().x * maximumDistance), (eyeHeight + entity.getY()) + (entity.getLookAngle().y * maximumDistance), entity.getZ() + (entity.getLookAngle().z * maximumDistance));
			BlockHitResult hitResult = level.clip(new ClipContext(new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ()), lookVec, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, entity));

			if (hitResult != null && hitResult.getBlockPos().getX() == pos.getX() && hitResult.getBlockPos().getZ() == pos.getZ() && hitResult.getBlockPos().getY() == pos.getY() + 1 && onEntityViewed(entity, hitResult)) {
				setViewCooldown(getDefaultViewCooldown());
				break;
			}
		}
	}

	@Override
	public boolean onEntityViewed(LivingEntity entity, BlockHitResult hitResult) {
		if (isConsideredInvisible(entity))
			return false;

		BlockState state = getBlockState();

		if (!(state.getBlock() instanceof ScannerDoorBlock block))
			return false;

		if (!(entity instanceof Player player) || (!isModuleEnabled(ModuleType.DISGUISE) && hitResult.getDirection().getAxis() != net.geforcemods.securitycraft.blocks.ScannerDoorBlock.getFacingAxis(state)))
			return false;

		if (isDisabled()) {
			player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
			return true;
		}

		Owner viewer = ConfigHandler.SERVER.trickScannersWithPlayerHeads.get() && player.getItemBySlot(EquipmentSlot.HEAD).getItem() == Items.PLAYER_HEAD ? PlayerUtils.getSkullOwner(player) : new Owner(player);

		if (!isOwnedBy(viewer) && !isAllowed(viewer.getName())) {
			if (sendMessage.get())
				PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.SCANNER_DOOR.getDescriptionId()), Utils.localize("messages.securitycraft:retinalScanner.notOwner", PlayerUtils.getOwnerComponent(getOwner())), ChatFormatting.RED);

			return true;
		}

		boolean willOpen = !state.getValue(DoorBlock.OPEN);

		block.activate(level, worldPosition, player);

		if (willOpen) {
			if (sendMessage.get())
				PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.SCANNER_DOOR.getDescriptionId()), Utils.localize("messages.securitycraft:retinalScanner.hello", viewer.getName()), ChatFormatting.GREEN);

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
	public Object getRenderData() {
		return net.geforcemods.securitycraft.api.IDisguisable.getDisguisedBlockState(this).filter(disguisedState -> disguisedState.getBlock() != getBlockState().getBlock()).orElse(null);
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
}
