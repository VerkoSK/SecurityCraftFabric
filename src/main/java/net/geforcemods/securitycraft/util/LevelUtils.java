package net.geforcemods.securitycraft.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class LevelUtils {
	private LevelUtils() {}

	public static LightningBolt createLightning(Level level, Vec3 pos, boolean effectOnly) {
		LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);

		lightning.snapTo(pos);
		lightning.setVisualOnly(effectOnly);
		return lightning;
	}

	@SuppressWarnings("unchecked")
	public static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(BlockEntityType<A> serverType, BlockEntityType<E> clientType, BlockEntityTicker<? super E> ticker) {
		return clientType == serverType ? (BlockEntityTicker<A>) ticker : null;
	}

	public static <T extends BlockEntity> void blockEntityTicker(Level level, BlockPos pos, BlockState state, T be) {
		if (be instanceof ITickingBlockEntity ticking)
			ticking.tick(level, pos, state);
	}

	/** Runs {@code runnable} on the client's or the server's main thread, whichever owns {@code level}. */
	public static void addScheduledTask(LevelAccessor level, Runnable runnable) {
		if (level instanceof ServerLevel serverLevel)
			serverLevel.getServer().execute(runnable);
		else if (level.isClientSide())
			net.geforcemods.securitycraft.SecurityCraftClient.executeOnClient(runnable);
		else
			runnable.run();
	}
}
