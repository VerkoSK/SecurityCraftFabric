package net.geforcemods.securitycraft.blockentities;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.tuple.Pair;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.Option.DisabledOption;
import net.geforcemods.securitycraft.api.Option.IntOption;
import net.geforcemods.securitycraft.blocks.FrameBlock;
import net.geforcemods.securitycraft.entity.camera.FrameFeedHandler;
import net.geforcemods.securitycraft.items.CameraMonitorItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.network.SyncFramePayload;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Frame: shows the live feed of one of the security cameras bound to it with a Camera Monitor. The server keeps
 * the cameras' chunks loaded and sent to the viewing players, the client renders the feed (see FrameFeedHandler).
 * Port of upstream's class of the same name.
 */
public class FrameBlockEntity extends CustomizableBlockEntity implements ITickingBlockEntity {
	private final DisabledOption disabled = new DisabledOption(false);
	private final IntOption chunkLoadingDistance = new IntOption("chunkLoadingDistance", 16, 2, 32, 1);
	private List<Pair<GlobalPos, String>> cameraPositions = new ArrayList<>();
	private GlobalPos currentCameraPosition;
	private GlobalPos newCameraPosition;
	private boolean activatedByRedstone = false;
	private boolean clientInteracted;
	private boolean switchCamera;

	public FrameBlockEntity(BlockPos pos, BlockState state) {
		super(SCContent.FRAME_BLOCK_ENTITY, pos, state);
	}

	@Override
	public void tick(Level level, BlockPos pos, BlockState state) {
		if (activatedByRedstone) {
			boolean wasPowered = state.getValue(FrameBlock.POWERED);

			if (level.isClientSide && !wasPowered && clientInteracted)
				switchCameraOnClient(currentCameraPosition, true);
			else if (!level.isClientSide) {
				boolean hasNeighborSignal = level.hasNeighborSignal(pos);

				if (wasPowered && !hasNeighborSignal)
					disableCameraFeedOnServer(currentCameraPosition);

				if (wasPowered != hasNeighborSignal)
					level.setBlockAndUpdate(pos, state.setValue(FrameBlock.POWERED, hasNeighborSignal));
			}
		}

		if (switchCamera) { //Relevant on server and client: the server uses this to set up the play icon on world load, the client to update the frame when a remote client changes the feed
			switchCamera = false;

			if (!level.isClientSide)
				disableCameraFeedOnServer(newCameraPosition);
			else
				switchCameraOnClient(newCameraPosition, true);
		}
	}

	@Override
	public void setRemoved() {
		super.setRemoved();

		if (currentCameraPosition != null) { //Called on block break (server + client), clientside unload (client) and world leave (server)
			if (!level.isClientSide) { //Block break: unlink the camera; world leave: do nothing, so chunks don't get loaded again
				if (level.isLoaded(worldPosition))
					disableCameraFeedOnServer(currentCameraPosition);
			}
			else if (clientInteracted) { //Block break or unload: stop the feed here, and tell the server
				switchCameraOnClient(currentCameraPosition, true);
				sendToServer(new SyncFramePayload(getBlockPos(), FrameFeedHandler.getFrameFeedViewDistance(this), Optional.empty(), Optional.ofNullable(currentCameraPosition), true));
			}
		}
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);

		if (tag.contains("cameras")) {
			ListTag cameras = tag.getList("cameras", Tag.TAG_COMPOUND);

			cameraPositions.clear();

			for (int i = 0; i < cameras.size(); i++) {
				CompoundTag cameraTag = cameras.getCompound(i);
				Pair<GlobalPos, String> cameraEntry;

				if (cameraTag.isEmpty())
					cameraEntry = Pair.of(null, null);
				else {
					GlobalPos cameraPos = GlobalPos.CODEC.parse(NbtOps.INSTANCE, cameraTag.get("global_pos")).result().orElse(null);
					String name = cameraTag.contains("name") ? cameraTag.getString("name") : null;

					cameraEntry = Pair.of(cameraPos, name);
				}

				cameraPositions.add(cameraEntry);
			}
		}

		GlobalPos newCameraPos = tag.contains("current_camera") ? GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("current_camera")).result().orElse(null) : null;

		if ((currentCameraPosition == null && newCameraPos != null) || (currentCameraPosition != null && !currentCameraPosition.equals(newCameraPos))) {
			switchCamera = true;
			newCameraPosition = newCameraPos;
		}

		activatedByRedstone = isModuleEnabled(ModuleType.REDSTONE);
	}

	@Override
	public void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);

		ListTag camerasTag = new ListTag();

		for (Pair<GlobalPos, String> camera : cameraPositions) {
			CompoundTag cameraTag = new CompoundTag();

			if (camera != null) {
				GlobalPos pos = camera.getLeft();
				String name = camera.getRight();

				if (pos != null)
					GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, pos).result().ifPresent(t -> cameraTag.put("global_pos", t));

				if (name != null && !name.isEmpty())
					cameraTag.putString("name", name);
			}

			camerasTag.add(cameraTag);
		}

		tag.put("cameras", camerasTag);

		if (currentCameraPosition != null)
			GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, currentCameraPosition).result().ifPresent(t -> tag.put("current_camera", t));
	}

	public boolean applyCameraPositions(ItemStack cameraMonitor) {
		List<Pair<GlobalPos, String>> newCameraPositions = CameraMonitorItem.getCameraPositions(cameraMonitor.getOrCreateTag());

		if (!cameraPositions.equals(newCameraPositions)) {
			cameraPositions = new ArrayList<>(newCameraPositions);
			setChanged();
			level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
			return true;
		}

		return false;
	}

	public List<Pair<GlobalPos, String>> getCameraPositions() {
		return cameraPositions;
	}

	public void removeCameraOnClient(int camID) {
		Pair<GlobalPos, String> cameraEntry = cameraPositions.get(camID - 1);

		if (cameraEntry != null) {
			GlobalPos cameraPos = cameraEntry.getLeft();

			if (cameraPos != null) {
				removeCamera(cameraPos);

				if (cameraPos.equals(currentCameraPosition)) {
					FrameFeedHandler.removeFrameLink(currentCameraPosition, this);
					currentCameraPosition = null;
				}

				sendToServer(new SyncFramePayload(getBlockPos(), FrameFeedHandler.getFrameFeedViewDistance(this), Optional.of(cameraPos), Optional.ofNullable(currentCameraPosition), false));
			}
		}
	}

	public void removeCamera(GlobalPos cameraPos) {
		for (int i = 0; i < cameraPositions.size(); i++) {
			Pair<GlobalPos, String> entry = cameraPositions.get(i);

			if (entry != null && cameraPos.equals(entry.getLeft())) {
				cameraPositions.set(i, null);
				break;
			}
		}

		if (cameraPositions.stream().allMatch(pair -> pair == null || pair.getLeft() == null))
			cameraPositions = new ArrayList<>();

		setChanged();
		level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
	}

	public void setCameraOnClientAndUpdate(GlobalPos camera) {
		switchCameraOnClient(camera, false);
		sendToServer(new SyncFramePayload(getBlockPos(), FrameFeedHandler.getFrameFeedViewDistance(this), Optional.empty(), Optional.ofNullable(currentCameraPosition), false));
	}

	public void disableCameraFeedOnServer(GlobalPos newCameraPos) {
		switchCameraOnServer(newCameraPos, null, 0, true);
	}

	public void unsetCurrentCameraOnServer() {
		switchCameraOnServer(null, null, 0, false);
	}

	public void switchCameraOnServer(GlobalPos newCameraPos, Player player, int requestedRenderDistance, boolean disableNewCamera) {
		if (!level.isClientSide) { //Nearby clients are updated through the block entity's update tag
			GlobalPos previousCameraPos = getCurrentCamera();

			setCurrentCamera(newCameraPos);

			if (previousCameraPos != null && level.getBlockEntity(previousCameraPos.pos()) instanceof SecurityCameraBlockEntity previousCamera) {
				if (!previousCameraPos.equals(newCameraPos) || (player == null && disableNewCamera))
					previousCamera.unlinkFrameForAllPlayers(worldPosition);
				else if (disableNewCamera)
					previousCamera.unlinkFrameForPlayer(player.getUUID(), worldPosition);
			}

			if (player instanceof ServerPlayer serverPlayer && !disableNewCamera && newCameraPos != null) { //Camera links are always per player
				if (level.dimension() != newCameraPos.dimension() || !(level.getBlockEntity(newCameraPos.pos()) instanceof SecurityCameraBlockEntity newCamera))
					PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.FRAME.getDescriptionId()), Utils.localize("messages.securitycraft:cameraMonitor.cameraNotAvailable", newCameraPos.pos()), ChatFormatting.RED);
				else if (!newCameraPos.equals(previousCameraPos) || !newCamera.isFrameLinked(player, worldPosition)) {
					//a Camera Monitor's camera list can be edited by a creative client, so the camera itself must allow this: it
					//belongs to the frame's owner, or the viewer may access it anyway
					if (!newCamera.getOwner().owns(this) && !newCamera.isOwnedBy(player) && !newCamera.isAllowed(player))
						PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.FRAME.getDescriptionId()), Utils.localize("messages.securitycraft:cameraMonitor.cameraNotAvailable", newCameraPos.pos()), ChatFormatting.RED);
					else if (redstoneSignalDisabled())
						PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.FRAME.getDescriptionId()), Utils.localize("messages.securitycraft:frame.noRedstoneSignal", newCameraPos.pos()), ChatFormatting.RED);
					else
						newCamera.linkFrameForPlayer(serverPlayer, worldPosition, Mth.clamp(requestedRenderDistance, 2, Math.min(getChunkLoadingDistanceOption(), Math.min(ConfigHandler.frameFeedViewDistance, serverPlayer.server.getPlayerList().getViewDistance()))));
				}
			}

			setChanged();
			level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
		}
	}

	public void switchCameraOnClient(GlobalPos newCameraPos, boolean disableNewCamera) {
		if (level.isClientSide) {
			GlobalPos previousCameraPos = getCurrentCamera();

			setCurrentCamera(newCameraPos);

			if (previousCameraPos != null)
				FrameFeedHandler.removeFrameLink(previousCameraPos, this);

			if (newCameraPos != null && !disableNewCamera) {
				FrameFeedHandler.addFrameLink(this, newCameraPos);
				clientInteracted = true;
			}
			else if (disableNewCamera)
				clientInteracted = false;
		}
	}

	/** Client only. A frame can be unloaded while leaving the world, when there is no connection to send on anymore. */
	private static void sendToServer(SyncFramePayload payload) {
		if (net.minecraft.client.Minecraft.getInstance().getConnection() != null)
			ClientPlayNetworking.send(SyncFramePayload.CHANNEL, payload.write());
	}

	public boolean hasClientInteracted() {
		return clientInteracted;
	}

	public void setCurrentCamera(GlobalPos camera) {
		currentCameraPosition = camera;
		setChanged();
	}

	public GlobalPos getCurrentCamera() {
		return currentCameraPosition;
	}

	public boolean isDisabled() {
		return disabled.get();
	}

	public int getChunkLoadingDistanceOption() {
		return chunkLoadingDistance.get();
	}

	public boolean redstoneSignalDisabled() {
		return activatedByRedstone && !getBlockState().getValue(FrameBlock.POWERED);
	}

	@Override
	public Option<?>[] customOptions() {
		return new Option[] {
				disabled, chunkLoadingDistance
		};
	}

	@Override
	public <T> void onOptionChanged(Option<T> option) {
		if (!level.isClientSide && ((option.getName().equals(disabled.getName()) && disabled.get()) || option.getName().equals(chunkLoadingDistance.getName())))
			unsetCurrentCameraOnServer();
	}

	@Override
	public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
		super.onModuleInserted(stack, module, toggled);

		if (module == ModuleType.REDSTONE) {
			activatedByRedstone = true;
			level.setBlockAndUpdate(worldPosition, getBlockState().setValue(FrameBlock.POWERED, true)); //Lets the frame disable properly when a redstone module is inserted while active
			setChanged();
		}
	}

	@Override
	public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
		super.onModuleRemoved(stack, module, toggled);

		if (module == ModuleType.ALLOWLIST && !level.isClientSide)
			unsetCurrentCameraOnServer(); //Serverside frames don't know which players are viewing them, so the feed is disabled for everyone; clients are updated automatically
		else if (module == ModuleType.REDSTONE) {
			activatedByRedstone = false;
			level.setBlockAndUpdate(worldPosition, getBlockState().setValue(FrameBlock.POWERED, false));
			setChanged();
		}
	}

	@Override
	public ModuleType[] acceptedModules() {
		return new ModuleType[] {
				ModuleType.ALLOWLIST, ModuleType.REDSTONE
		};
	}
}
