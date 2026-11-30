package net.geforcemods.securitycraft.entity.camera;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.geforcemods.securitycraft.compat.ium.IumCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

// Taken and modified from Immersive Portals
// Modifications include simplifications, adaptation to Fabric, MC version porting-related changes, and removals of code unused by SecurityCraft
// https://github.com/iPortalTeam/ImmersivePortalsMod/blob/1.21/src/main/java/qouteall/imm_ptl/core/chunk_loading/ImmPtlClientChunkMap.java
public class CameraClientChunkCacheExtension {
	private static final Long2ObjectOpenHashMap<LevelChunk> CHUNK_MAP = new Long2ObjectOpenHashMap<>();
	private static final Long2ObjectOpenHashMap<LevelChunk> CHUNK_MAP_OTHER_THREADS = new Long2ObjectOpenHashMap<>();
	private static final LongOpenHashSet ADDED_LOADED_CHUNKS = new LongOpenHashSet();
	private static final LongOpenHashSet REMOVED_LOADED_CHUNKS = new LongOpenHashSet();

	private CameraClientChunkCacheExtension() {}

	public static void drop(ClientLevel level, ChunkPos chunkPos) {
		if (Minecraft.getInstance().isSameThread()) {
			long chunkPosLong = chunkPos.pack();
			LevelChunk chunk = CHUNK_MAP.get(chunkPosLong);

			if (chunk != null) {
				LevelChunk oldChunk = modifyChunkMaps(map -> map.remove(chunkPosLong));

				if (oldChunk != null)
					REMOVED_LOADED_CHUNKS.add(chunkPosLong);

				ClientChunkEvents.CHUNK_UNLOAD.invoker().onChunkUnload(level, chunk);
				level.unload(chunk);
				IumCompat.get().onChunkStatusRemoved(level, chunkPos.x(), chunkPos.z());
			}
		}
	}

	public static LevelChunk getChunk(int x, int z) {
		long chunkPos = ChunkPos.pack(x, z);

		if (Minecraft.getInstance().isSameThread())
			return CHUNK_MAP.get(chunkPos);
		else {
			synchronized (CHUNK_MAP_OTHER_THREADS) {
				return CHUNK_MAP_OTHER_THREADS.get(chunkPos);
			}
		}
	}

	public static LevelChunk replaceWithPacketData(ClientLevel level, int x, int z, FriendlyByteBuf packetData, Map<Heightmap.Types, long[]> heightmaps, Consumer<ClientboundLevelChunkPacketData.BlockEntityTagOutput> tagOutput) {
		if (!Minecraft.getInstance().isSameThread())
			throw new UnsupportedOperationException("replaceWithPacketData called off-thread, this shouldn't happen!");

		ChunkPos chunkPos = new ChunkPos(x, z);
		long longChunkPos = chunkPos.pack();
		LevelChunk chunk = CHUNK_MAP.get(longChunkPos);

		if (chunk == null) {
			LevelChunk newChunk = new LevelChunk(level, chunkPos);
			LevelChunk oldChunk;

			chunk = newChunk;
			chunk.replaceWithPacketData(packetData, heightmaps, tagOutput);
			oldChunk = modifyChunkMaps(map -> map.put(longChunkPos, newChunk));

			if (oldChunk != null)
				level.unload(oldChunk);
			else
				ADDED_LOADED_CHUNKS.add(longChunkPos);
		}

		level.onChunkLoaded(chunkPos);
		IumCompat.get().onChunkStatusAdded(level, x, z);
		ClientChunkEvents.CHUNK_LOAD.invoker().onChunkLoad(level, chunk);
		return chunk;
	}

	private static LevelChunk modifyChunkMaps(Function<Long2ObjectOpenHashMap<LevelChunk>, LevelChunk> operation) {
		LevelChunk oldChunk = operation.apply(CHUNK_MAP);

		synchronized (CHUNK_MAP_OTHER_THREADS) {
			operation.apply(CHUNK_MAP_OTHER_THREADS);
		}

		return oldChunk;
	}

	public static LongOpenHashSet cameraAddedLoadedChunks() {
		return ADDED_LOADED_CHUNKS;
	}

	public static LongOpenHashSet cameraRemovedLoadedChunks() {
		return REMOVED_LOADED_CHUNKS;
	}

	public static void clear() {
		CHUNK_MAP.clear();
		CHUNK_MAP_OTHER_THREADS.clear();
	}
}
