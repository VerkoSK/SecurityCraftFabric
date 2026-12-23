package net.geforcemods.securitycraft.network;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity.TeleportationType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncRiftStabilizerPayload(BlockPos pos, TeleportationType teleportationType, boolean allowed) implements CustomPacketPayload {
	public static final Type<SyncRiftStabilizerPayload> TYPE = new Type<>(SCContent.id("sync_rift_stabilizer"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SyncRiftStabilizerPayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, SyncRiftStabilizerPayload::pos,
			ByteBufCodecs.idMapper(i -> TeleportationType.values()[i], TeleportationType::ordinal), SyncRiftStabilizerPayload::teleportationType,
			ByteBufCodecs.BOOL, SyncRiftStabilizerPayload::allowed,
			SyncRiftStabilizerPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
