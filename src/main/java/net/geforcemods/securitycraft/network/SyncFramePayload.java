package net.geforcemods.securitycraft.network;

import java.util.Optional;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: a player switched/stopped the camera a frame shows, or removed a camera from it. */
public record SyncFramePayload(BlockPos pos, int requestedRenderDistance, Optional<GlobalPos> removedCamera, Optional<GlobalPos> currentCamera, boolean disableCurrentCamera) {
	public static final ResourceLocation CHANNEL = SCContent.id("sync_frame");

	public FriendlyByteBuf write() {
		FriendlyByteBuf buf = PacketByteBufs.create();

		buf.writeBlockPos(pos);
		buf.writeVarInt(requestedRenderDistance);
		buf.writeOptional(removedCamera, FriendlyByteBuf::writeGlobalPos);
		buf.writeOptional(currentCamera, FriendlyByteBuf::writeGlobalPos);
		buf.writeBoolean(disableCurrentCamera);
		return buf;
	}

	public static SyncFramePayload read(FriendlyByteBuf buf) {
		return new SyncFramePayload(buf.readBlockPos(), buf.readVarInt(), buf.readOptional(FriendlyByteBuf::readGlobalPos), buf.readOptional(FriendlyByteBuf::readGlobalPos), buf.readBoolean());
	}
}
