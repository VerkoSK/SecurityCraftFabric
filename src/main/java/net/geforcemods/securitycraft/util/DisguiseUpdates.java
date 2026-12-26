package net.geforcemods.securitycraft.util;

import net.geforcemods.securitycraft.blockentities.ReinforcedHopperBlockEntity;
import net.geforcemods.securitycraft.blockentities.ReinforcedDispenserBlockEntity;
import net.geforcemods.securitycraft.SecurityCraftClient;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps track of the light that disguised blocks emit, which a block state alone cannot tell. */
public class DisguiseUpdates {
	//read by the light engine, which may run on its own thread
	private static final Map<BlockGetter, Map<Long, Integer>> LIGHT = Collections.synchronizedMap(new WeakHashMap<>());

	private DisguiseUpdates() {}

	/** The light emitted by the disguise at the given position, or 0. */
	public static int getLight(BlockGetter level, long pos) {
		Map<Long, Integer> lights = LIGHT.get(level);

		return lights == null ? 0 : lights.getOrDefault(pos, 0);
	}

	public static void update(BlockEntity be) {
		Level level = be.getLevel();

		if (level == null || !(be instanceof IModuleInventory))
			return;

		BlockPos pos = be.getBlockPos();
		int light = IDisguisable.getDisguisedBlockState(be).map(BlockState::getLightEmission).orElse(0);

		set(level, pos, light);

		//disguisable block entities take care of this themselves
		if (level.isClientSide && (be instanceof ReinforcedDispenserBlockEntity || be instanceof ReinforcedHopperBlockEntity))
			SecurityCraftClient.putDisguisedRenderDelegate(be, IDisguisable.getDisguisedBlockState(be).orElse(null));
	}

	public static void remove(BlockEntity be) {
		if (be.getLevel() != null && be instanceof IModuleInventory)
			set(be.getLevel(), be.getBlockPos(), 0);
	}

	private static void set(Level level, BlockPos pos, int light) {
		if (light == getLight(level, pos.asLong()))
			return;

		if (light > 0)
			LIGHT.computeIfAbsent(level, l -> new ConcurrentHashMap<>()).put(pos.asLong(), light);
		else
			LIGHT.get(level).remove(pos.asLong());

		level.getChunkSource().getLightEngine().checkBlock(pos);
	}
}
