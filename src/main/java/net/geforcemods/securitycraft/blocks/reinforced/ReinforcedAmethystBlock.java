package net.geforcemods.securitycraft.blocks.reinforced;

import net.minecraft.world.level.block.AmethystSoundUtils;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Chimes when a projectile hits it. */
public class ReinforcedAmethystBlock extends BaseReinforcedBlock {
	public ReinforcedAmethystBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected void onProjectileHit(Level level, BlockState state, BlockHitResult hitResult, Projectile projectile) {
		AmethystSoundUtils.onProjectileHit(level, state, hitResult);
	}
}
