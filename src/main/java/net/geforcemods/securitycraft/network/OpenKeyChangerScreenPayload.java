package net.geforcemods.securitycraft.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server -> client: open the Universal Key Changer screen for the passcode-protected block at {@code pos}. */
public record OpenKeyChangerScreenPayload(BlockPos pos) implements CustomPacketPayload {
	public static final Type<OpenKeyChangerScreenPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("securitycraft", "open_key_changer_screen"));
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenKeyChangerScreenPayload> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, OpenKeyChangerScreenPayload::pos, OpenKeyChangerScreenPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
