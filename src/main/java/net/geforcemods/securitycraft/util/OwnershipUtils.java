package net.geforcemods.securitycraft.util;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The ownership behaviour shared by every owned block.
 *
 * <p>Upstream puts this on a common {@code OwnableBlock} superclass, which forces each reinforced shape to
 * reimplement the whole vanilla block it mirrors — its stairs class alone is close to 300 lines. Java allows
 * only one superclass, so this port keeps the vanilla shape as the superclass and pulls the ownership bits in
 * from here instead, which leaves the vanilla logic untouched and each reinforced shape a few lines long.
 */
public final class OwnershipUtils {
	private OwnershipUtils() {}

	/**
	 * Hands the real destroy time back to whoever is allowed to mine the block. Owned blocks are registered with
	 * a destroy time of -1, so vanilla would report them as unbreakable for everybody.
	 *
	 * <p>Upstream reaches into the block state and swaps its {@code destroySpeed} around the vanilla call. Block
	 * states are shared, immutable and read from several threads, so this instead reproduces vanilla's own
	 * formula against the stored destroy time, which needs no mutation.
	 */
	public static float getDestroyProgress(float destroyTimeForOwner, BlockState state, Player player, BlockGetter level, BlockPos pos) {
		if (destroyTimeForOwner == -1.0F)
			return 0.0F;

		boolean isBlockMine = state.getBlock() instanceof net.geforcemods.securitycraft.api.IBlockMine;

		if (!ConfigHandler.vanillaToolBlockBreaking && !isBlockMine)
			return 0.0F;

		//A block with no owner data at all - anything placed before this became ownable - stays breakable, so old
		//worlds do not end up full of bedrock. Once the data is there, only the owner may break it. Note that the
		//owner's UUID is the placeholder one whenever the Universal Owner Changer names a player who is offline,
		//so this must not test Owner#owns: isOwnedBy falls back to matching the name in exactly that case.
		boolean owned = !(level.getBlockEntity(pos) instanceof IOwnable ownable) || ownable.isOwnedBy(player);

		if (!owned && !isBlockMine && !ConfigHandler.allowBreakingNonOwnedBlocks)
			return 0.0F;

		int toolFactor = player.hasCorrectToolForDrops(state) ? 30 : 100;
		float progress = player.getDestroySpeed(state) / destroyTimeForOwner / toolFactor;

		if (isBlockMine)
			return progress;

		double slowdown = owned ? ConfigHandler.ownedBreakingSlowdown : ConfigHandler.nonOwnedBreakingSlowdown;

		return progress / (float) slowdown;
	}

	/** As above, but {@code ignoreOwnership} lets block mines stay breakable by trespassers so they can detonate. */
	public static float getDestroyProgress(float destroyTimeForOwner, BlockState state, Player player, BlockGetter level, BlockPos pos, boolean ignoreOwnership) {
		if (destroyTimeForOwner == -1.0F)
			return 0.0F;

		if (!ignoreOwnership)
			return getDestroyProgress(destroyTimeForOwner, state, player, level, pos);

		int toolFactor = player.hasCorrectToolForDrops(state) ? 30 : 100;

		return player.getDestroySpeed(state) / destroyTimeForOwner / toolFactor;
	}

	/** Makes the placing player the owner of the block that was just placed. */
	public static void setPlacedBy(Level level, BlockPos pos, LivingEntity placer) {
		if (placer instanceof Player player && level.getBlockEntity(pos) instanceof IOwnable ownable)
			ownable.setOwner(player.getGameProfile().getName(), player.getUUID().toString());
	}

	/** The block entity every owned block carries, which is what actually stores the owner. */
	/**
	 * Whether {@code player} may use the reinforced button, lever or pressure plate at {@code pos}: its owner and the
	 * players on its Allowlist Module, like upstream's {@code isAllowedToPress}. Blocks with no owner data stay usable.
	 */
	public static boolean isAllowedToPress(BlockGetter level, BlockPos pos, Player player) {
		BlockEntity be = level.getBlockEntity(pos);

		if (be instanceof net.geforcemods.securitycraft.blockentities.AllowlistOnlyBlockEntity allowlistOnly)
			return allowlistOnly.isAllowedToPress(player);

		return !(be instanceof IOwnable ownable) || ownable.isOwnedBy(player);
	}

	/** Shared break handling of the reinforced buttons, levers and pressure plates: their Allowlist Module drops. */
	public static void dropModulesOnRemove(BlockState state, Level level, BlockPos pos, BlockState newState) {
		if (!state.is(newState.getBlock()) && !ConfigHandler.vanillaToolBlockBreaking && level.getBlockEntity(pos) instanceof net.geforcemods.securitycraft.api.IModuleInventory inv)
			inv.dropAllModules();
	}

	/** Creative breaking must not drop the modules on top of the creative player's own copy. */
	public static void clearModulesInCreative(Level level, BlockPos pos, Player player) {
		if (player.isCreative() && level.getBlockEntity(pos) instanceof net.geforcemods.securitycraft.api.IModuleInventory inv)
			inv.getInventory().clear();
	}

	public static BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new OwnableBlockEntity(SCContent.ABSTRACT_BLOCK_ENTITY, pos, state);
	}
}
