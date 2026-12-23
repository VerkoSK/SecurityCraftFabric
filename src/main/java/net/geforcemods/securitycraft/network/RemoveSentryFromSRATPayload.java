package net.geforcemods.securitycraft.network;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RemoveSentryFromSRATPayload(GlobalPos pos) implements CustomPacketPayload {
	public static final Type<RemoveSentryFromSRATPayload> TYPE = new Type<>(SCContent.id("remove_sentry_from_srat"));
	public static final StreamCodec<RegistryFriendlyByteBuf, RemoveSentryFromSRATPayload> CODEC = StreamCodec.composite(
			GlobalPos.STREAM_CODEC, RemoveSentryFromSRATPayload::pos,
			RemoveSentryFromSRATPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
