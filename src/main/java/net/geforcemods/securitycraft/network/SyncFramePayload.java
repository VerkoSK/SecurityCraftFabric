package net.geforcemods.securitycraft.network;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client -> server: a player switched/stopped the camera a frame shows, or removed a camera from it. */
public record SyncFramePayload(BlockPos pos, int requestedRenderDistance, Optional<GlobalPos> removedCamera, Optional<GlobalPos> currentCamera, boolean disableCurrentCamera) implements CustomPacketPayload {
	public static final Type<SyncFramePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("securitycraft", "sync_frame"));
	//@formatter:off
	public static final StreamCodec<RegistryFriendlyByteBuf, SyncFramePayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, SyncFramePayload::pos,
			ByteBufCodecs.VAR_INT, SyncFramePayload::requestedRenderDistance,
			ByteBufCodecs.optional(GlobalPos.STREAM_CODEC), SyncFramePayload::removedCamera,
			ByteBufCodecs.optional(GlobalPos.STREAM_CODEC), SyncFramePayload::currentCamera,
			ByteBufCodecs.BOOL, SyncFramePayload::disableCurrentCamera,
			SyncFramePayload::new);
	//@formatter:on

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
