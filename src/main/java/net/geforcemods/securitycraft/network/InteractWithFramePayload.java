package net.geforcemods.securitycraft.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server -> client: a player right-clicked a frame they may view; resume its feed or open the camera selection. */
public record InteractWithFramePayload(BlockPos pos, boolean owner) implements CustomPacketPayload {
	public static final Type<InteractWithFramePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("securitycraft", "interact_with_frame"));
	//@formatter:off
	public static final StreamCodec<RegistryFriendlyByteBuf, InteractWithFramePayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, InteractWithFramePayload::pos,
			ByteBufCodecs.BOOL, InteractWithFramePayload::owner,
			InteractWithFramePayload::new);
	//@formatter:on

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
