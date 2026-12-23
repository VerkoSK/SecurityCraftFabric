package net.geforcemods.securitycraft.network;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncTrophySystemPayload(BlockPos pos, ResourceLocation projectileType, boolean allowed) implements CustomPacketPayload {
	public static final Type<SyncTrophySystemPayload> TYPE = new Type<>(SCContent.id("sync_trophy_system"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SyncTrophySystemPayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, SyncTrophySystemPayload::pos,
			ResourceLocation.STREAM_CODEC, SyncTrophySystemPayload::projectileType,
			ByteBufCodecs.BOOL, SyncTrophySystemPayload::allowed,
			SyncTrophySystemPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
