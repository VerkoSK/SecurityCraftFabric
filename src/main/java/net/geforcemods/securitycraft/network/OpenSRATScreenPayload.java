package net.geforcemods.securitycraft.network;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OpenSRATScreenPayload() implements CustomPacketPayload {
	public static final Type<OpenSRATScreenPayload> TYPE = new Type<>(SCContent.id("open_srat_screen"));
	public static final StreamCodec<RegistryFriendlyByteBuf, OpenSRATScreenPayload> CODEC = StreamCodec.unit(new OpenSRATScreenPayload());

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
