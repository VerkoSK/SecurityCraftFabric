package net.geforcemods.securitycraft.network;

import java.util.List;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SetSentryModePayload(List<Info> sentries) implements CustomPacketPayload {
	public static final Type<SetSentryModePayload> TYPE = new Type<>(SCContent.id("set_sentry_mode"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SetSentryModePayload> CODEC = StreamCodec.composite(
			Info.STREAM_CODEC.apply(ByteBufCodecs.list()), SetSentryModePayload::sentries,
			SetSentryModePayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public record Info(BlockPos pos, int mode) {
		public static final StreamCodec<RegistryFriendlyByteBuf, Info> STREAM_CODEC = StreamCodec.composite(
				BlockPos.STREAM_CODEC, Info::pos,
				ByteBufCodecs.VAR_INT, Info::mode,
				Info::new);
	}
}
