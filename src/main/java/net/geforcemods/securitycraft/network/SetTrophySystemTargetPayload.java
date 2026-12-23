package net.geforcemods.securitycraft.network;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SetTrophySystemTargetPayload(BlockPos pos, int targetID) implements CustomPacketPayload {
	public static final Type<SetTrophySystemTargetPayload> TYPE = new Type<>(SCContent.id("set_trophy_system_target"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SetTrophySystemTargetPayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, SetTrophySystemTargetPayload::pos,
			ByteBufCodecs.VAR_INT, SetTrophySystemTargetPayload::targetID,
			SetTrophySystemTargetPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
