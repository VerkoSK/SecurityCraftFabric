package net.geforcemods.securitycraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity.DetectionMode;
import net.geforcemods.securitycraft.misc.BlockEntityTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(BlockItem.class)
public class BlockItemMixin {
	@Inject(method = "place", at = @At("RETURN"))
	private void securitycraft$onBlockPlace(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
		if (cir.getReturnValue().consumesAction()) {
			Player player = context.getPlayer();

			if (player != null) {
				Level level = context.getLevel();

				if (!level.isClientSide()) {
					BlockPos pos = context.getClickedPos();
					BlockState state = level.getBlockState(pos);

					BlockEntityTracker.BLOCK_CHANGE_DETECTOR.getBlockEntitiesInRange(level, pos).forEach(detector -> detector.log(player, DetectionMode.PLACE, pos, state));
				}
			}
		}
	}

	//place sounds of blocks that are already disguised when they are placed
	@ModifyExpressionValue(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"))
	private BlockSoundSet securitycraft$disguisedPlaceSound(BlockSoundSet original, @Local(argsOnly = true) BlockPlaceContext context) {
		return IDisguisable.getDisguisedSounds(context.getLevel(), context.getClickedPos(), original);
	}
}
