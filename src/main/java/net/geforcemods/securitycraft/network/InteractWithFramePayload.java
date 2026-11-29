package net.geforcemods.securitycraft.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Server -> client: a player right-clicked a frame they may view; resume its feed or open the camera selection. */
public record InteractWithFramePayload(BlockPos pos, boolean owner) {
	public static final ResourceLocation CHANNEL = SCContent.id("interact_with_frame");

	public FriendlyByteBuf write() {
		FriendlyByteBuf buf = PacketByteBufs.create();

		buf.writeBlockPos(pos);
		buf.writeBoolean(owner);
		return buf;
	}

	public static InteractWithFramePayload read(FriendlyByteBuf buf) {
		return new InteractWithFramePayload(buf.readBlockPos(), buf.readBoolean());
	}
}
