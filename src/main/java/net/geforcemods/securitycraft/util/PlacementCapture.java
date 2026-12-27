package net.geforcemods.securitycraft.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Remembers the first block that an item use changed, so uses that place or change a block without being a block item
 * (flint and steel, hoes, bone meal, ...) count as placements.
 */
public final class PlacementCapture {
	private static final ThreadLocal<PlacementCapture> CURRENT = new ThreadLocal<>();
	private final Level level;
	private BlockPos pos;

	private PlacementCapture(Level level) {
		this.level = level;
	}

	public static void start(Level level) {
		CURRENT.set(new PlacementCapture(level));
	}

	public static void onBlockChanged(Level level, BlockPos pos) {
		PlacementCapture capture = CURRENT.get();

		if (capture != null && capture.level == level && capture.pos == null)
			capture.pos = pos.immutable();
	}

	/** @return the first changed position, or {@code null} if nothing was captured or changed */
	public static BlockPos stop() {
		PlacementCapture capture = CURRENT.get();

		CURRENT.remove();
		return capture == null ? null : capture.pos;
	}
}
