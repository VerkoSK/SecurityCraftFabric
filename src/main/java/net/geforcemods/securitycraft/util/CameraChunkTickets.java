package net.geforcemods.securitycraft.util;

import java.util.Comparator;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

/**
 * Keeps chunks around a viewed security camera loaded through owner-keyed chunk tickets, the Fabric equivalent of
 * upstream's {@code ForgeChunkManager.forceChunk(..., SecurityCraft.MODID, owner, ...)}. Unlike vanilla's
 * {@code ServerLevel#setChunkForced} (the /forceload mechanism), these tickets are never saved to disk, so a crash
 * while viewing a camera can't leave chunks force-loaded forever, and each owner only ever removes its own tickets -
 * so leaving a camera can't unload chunks another viewer or a player's own /forceload still needs.
 */
public final class CameraChunkTickets {
	private static final int TICKET_RADIUS = 2; //ticket level 31, the same level vanilla's /forceload uses
	public static final TicketType<UUID> CAMERA_VIEW = TicketType.create("securitycraft:camera_view", UUID::compareTo);
	public static final TicketType<BlockPos> CAMERA_FRAME = TicketType.create("securitycraft:camera_frame", Comparator.comparingLong(BlockPos::asLong));

	private CameraChunkTickets() {}

	public static void force(ServerLevel level, UUID owner, int chunkX, int chunkZ) {
		level.getChunkSource().addRegionTicket(CAMERA_VIEW, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS, owner);
	}

	public static void release(ServerLevel level, UUID owner, int chunkX, int chunkZ) {
		level.getChunkSource().removeRegionTicket(CAMERA_VIEW, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS, owner);
	}

	/**
	 * Frame-feed loading is reference-counted by the shared set in {@code SecurityCameraBlockEntity}, so it uses one
	 * shared ticket per chunk: whichever camera releases the chunk last removes it, whoever forced it first.
	 */
	public static void forceForFrames(ServerLevel level, int chunkX, int chunkZ) {
		level.getChunkSource().addRegionTicket(CAMERA_FRAME, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS, BlockPos.ZERO);
	}

	public static void releaseForFrames(ServerLevel level, int chunkX, int chunkZ) {
		level.getChunkSource().removeRegionTicket(CAMERA_FRAME, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS, BlockPos.ZERO);
	}
}
