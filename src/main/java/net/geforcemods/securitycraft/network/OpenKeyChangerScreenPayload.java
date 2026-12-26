package net.geforcemods.securitycraft.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Server -> client: open the Universal Key Changer screen for the passcode-protected block at {@code pos}. */
public record OpenKeyChangerScreenPayload(BlockPos pos) {
	public static final ResourceLocation CHANNEL = SCContent.id("open_key_changer_screen");

	public FriendlyByteBuf write() {
		FriendlyByteBuf buf = PacketByteBufs.create();

		buf.writeBlockPos(pos);
		return buf;
	}

	public static OpenKeyChangerScreenPayload read(FriendlyByteBuf buf) {
		return new OpenKeyChangerScreenPayload(buf.readBlockPos());
	}
}
