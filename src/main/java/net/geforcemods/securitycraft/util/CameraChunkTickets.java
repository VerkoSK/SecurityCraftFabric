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
 * while viewing a camera can't leave chunks force-loaded forever, and each owner only ever removes its own tickets -
 * so leaving a camera can't unload chunks another viewer or a player's own /forceload still needs.
 * Tickets have no owner key on this version, so the per-viewer ones are reference-counted here instead.
 */
public final class CameraChunkTickets {
	private static final int TICKET_RADIUS = 2; //ticket level 31, the same level vanilla's /forceload uses
	public static final TicketType CAMERA_VIEW = new TicketType(TicketType.NO_TIMEOUT, TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION);
	//differs from CAMERA_VIEW by a flag: equal TicketType values would share one ticket slot per chunk
	public static final TicketType CAMERA_FRAME = new TicketType(TicketType.NO_TIMEOUT, TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION | TicketType.FLAG_CAN_EXPIRE_IF_UNLOADED);
	/** The viewers that currently keep each chunk loaded, per dimension. A chunk's ticket exists exactly while its set is non-empty. */
	private static final Map<ResourceKey<Level>, Map<Long, Set<UUID>>> VIEWERS_BY_CHUNK = new HashMap<>();

	private CameraChunkTickets() {}

	/** Registers both ticket types. Must be called during mod initialization, before the registries freeze. */
	public static void init() {
		Registry.register(BuiltInRegistries.TICKET_TYPE, SCContent.id("camera_view"), CAMERA_VIEW);
		Registry.register(BuiltInRegistries.TICKET_TYPE, SCContent.id("camera_frame"), CAMERA_FRAME);
		//tickets die with the server, so the reference counts must not survive it either
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> VIEWERS_BY_CHUNK.clear());
	}

	public static void force(ServerLevel level, UUID owner, int chunkX, int chunkZ) {
		ChunkPos chunkPos = new ChunkPos(chunkX, chunkZ);
		Set<UUID> owners = VIEWERS_BY_CHUNK.computeIfAbsent(level.dimension(), dimension -> new HashMap<>()).computeIfAbsent(chunkPos.toLong(), key -> new HashSet<>());

		if (owners.isEmpty())
			level.getChunkSource().addTicketWithRadius(CAMERA_VIEW, chunkPos, TICKET_RADIUS);

		owners.add(owner);
	}

	public static void release(ServerLevel level, UUID owner, int chunkX, int chunkZ) {
		ChunkPos chunkPos = new ChunkPos(chunkX, chunkZ);
		Map<Long, Set<UUID>> chunks = VIEWERS_BY_CHUNK.get(level.dimension());
		Set<UUID> owners = chunks == null ? null : chunks.get(chunkPos.toLong());

		if (owners == null || !owners.remove(owner))
			return;

		if (owners.isEmpty()) {
			chunks.remove(chunkPos.toLong());
			level.getChunkSource().removeTicketWithRadius(CAMERA_VIEW, chunkPos, TICKET_RADIUS);

			if (chunks.isEmpty())
				VIEWERS_BY_CHUNK.remove(level.dimension());
		}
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
