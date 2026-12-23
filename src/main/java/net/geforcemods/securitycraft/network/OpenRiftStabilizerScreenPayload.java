package net.geforcemods.securitycraft.network;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OpenRiftStabilizerScreenPayload(BlockPos pos) implements CustomPacketPayload {
	public static final Type<OpenRiftStabilizerScreenPayload> TYPE = new Type<>(SCContent.id("open_rift_stabilizer_screen"));
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenRiftStabilizerScreenPayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, OpenRiftStabilizerScreenPayload::pos,
			OpenRiftStabilizerScreenPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
