package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity.DetectionMode;
import net.geforcemods.securitycraft.misc.BlockEntityTracker;
import net.geforcemods.securitycraft.util.PlacementCapture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Block change detectors also count blocks changed by using an item. Block items are handled in {@link BlockItemMixin}. */
@Mixin(ItemStack.class)
public class ItemStackMixin {
	@Inject(method = "useOn", at = @At("HEAD"))
	private void securitycraft$startCapture(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		ItemStack stack = (ItemStack) (Object) this;

		if (!context.getLevel().isClientSide() && context.getPlayer() != null && !(stack.getItem() instanceof BlockItem) && !(stack.getItem() instanceof BucketItem))
			PlacementCapture.start(context.getLevel());
	}

	@Inject(method = "useOn", at = @At("RETURN"))
	private void securitycraft$logPlacement(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		BlockPos pos = PlacementCapture.stop();

		if (pos != null && cir.getReturnValue().consumesAction()) {
			Level level = context.getLevel();
			Player player = context.getPlayer();
			BlockState state = level.getBlockState(pos);

			BlockEntityTracker.BLOCK_CHANGE_DETECTOR.getBlockEntitiesInRange(level, pos).forEach(detector -> detector.log(player, DetectionMode.PLACE, pos, state));
		}
	}
}
