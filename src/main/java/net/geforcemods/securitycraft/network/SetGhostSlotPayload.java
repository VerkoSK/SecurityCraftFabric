package net.geforcemods.securitycraft.network;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.inventory.InventoryScannerMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record SetGhostSlotPayload(int slotIndex, ItemStack stack) implements CustomPacketPayload {
	public static final Type<SetGhostSlotPayload> TYPE = new Type<>(SCContent.id("set_ghost_slot"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SetGhostSlotPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, SetGhostSlotPayload::slotIndex,
			ItemStack.OPTIONAL_STREAM_CODEC, SetGhostSlotPayload::stack,
			SetGhostSlotPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public void handle(ServerPlayer player) {
		if (!player.isSpectator() && slotIndex >= 0 && slotIndex < 10 && player.containerMenu instanceof InventoryScannerMenu menu && menu.be.isOwnedBy(player)) {
			menu.be.getContents().set(slotIndex, stack.copyWithCount(1));
			menu.be.setChanged();
		}
	}
}
