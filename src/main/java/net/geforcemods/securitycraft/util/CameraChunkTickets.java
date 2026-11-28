package net.geforcemods.securitycraft.util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/**
 * Keeps chunks around a viewed security camera loaded through non-persistent chunk tickets, the Fabric equivalent of
 * upstream's {@code ForgeChunkManager.forceChunk(..., SecurityCraft.MODID, owner, ...)}. Unlike vanilla's
 * {@code ServerLevel#setChunkForced} (the /forceload mechanism), these tickets are never saved to disk, so a crash
 * while viewing a camera can't leave chunks force-loaded forever, and leaving a camera can't unload chunks another
 * viewer or a player's own /forceload still needs.
 * <p>
 * Tickets carry no owner key on this version, so the per-viewer tickets are reference-counted here: a chunk's ticket is
 * added when its first viewer arrives and removed when its last viewer leaves.
 */
public final class CameraChunkTickets {
	private static final int TICKET_RADIUS = 2; //ticket level 31, the same level vanilla's /forceload uses
	public static final TicketType CAMERA_VIEW = new TicketType(TicketType.NO_TIMEOUT, false, TicketType.TicketUse.LOADING_AND_SIMULATION);
	public static final TicketType CAMERA_FRAME = new TicketType(TicketType.NO_TIMEOUT, false, TicketType.TicketUse.LOADING_AND_SIMULATION);
	/** Viewers per chunk, per dimension. Only touched on the server thread. */
	private static final Map<ResourceKey<Level>, Map<Long, Set<UUID>>> VIEWERS = new HashMap<>();

	private CameraChunkTickets() {}

	public static void init() {
		Registry.register(BuiltInRegistries.TICKET_TYPE, SCContent.id("camera_view"), CAMERA_VIEW);
		Registry.register(BuiltInRegistries.TICKET_TYPE, SCContent.id("camera_frame"), CAMERA_FRAME);
		//the tickets die with the server, so the viewer bookkeeping has to die with it too
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> VIEWERS.clear());
	}

	public static void force(ServerLevel level, UUID owner, int chunkX, int chunkZ) {
		Map<Long, Set<UUID>> viewersByChunk = VIEWERS.computeIfAbsent(level.dimension(), dimension -> new HashMap<>());
		Set<UUID> viewers = viewersByChunk.computeIfAbsent(ChunkPos.asLong(chunkX, chunkZ), key -> new HashSet<>());

		if (viewers.isEmpty())
			level.getChunkSource().addTicketWithRadius(CAMERA_VIEW, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS);

		viewers.add(owner);
	}

	public static void release(ServerLevel level, UUID owner, int chunkX, int chunkZ) {
		Map<Long, Set<UUID>> viewersByChunk = VIEWERS.get(level.dimension());
		long key = ChunkPos.asLong(chunkX, chunkZ);
		Set<UUID> viewers = viewersByChunk == null ? null : viewersByChunk.get(key);

		if (viewers == null || !viewers.remove(owner) || !viewers.isEmpty())
			return;

		viewersByChunk.remove(key);
		level.getChunkSource().removeTicketWithRadius(CAMERA_VIEW, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS);
	}

	/**
	 * Frame-feed loading is reference-counted by the shared set in {@code SecurityCameraBlockEntity}, so it uses one
	 * shared ticket per chunk: whichever camera releases the chunk last removes it, whoever forced it first.
	 */
	public static void forceForFrames(ServerLevel level, int chunkX, int chunkZ) {
		level.getChunkSource().addTicketWithRadius(CAMERA_FRAME, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS);
	}

	public static void releaseForFrames(ServerLevel level, int chunkX, int chunkZ) {
		level.getChunkSource().removeTicketWithRadius(CAMERA_FRAME, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS);
	}
}
