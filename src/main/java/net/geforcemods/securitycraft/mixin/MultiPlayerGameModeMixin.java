package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.util.DoorInteraction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(value = MultiPlayerGameMode.class, priority = 500)
public class MultiPlayerGameModeMixin {
	@Inject(method = "performUseItemOn", at = @At("HEAD"), cancellable = true)
	private void securitycraft$protectDoors(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		if (DoorInteraction.isCancelled(player.level(), hit.getBlockPos(), player.getItemInHand(hand)))
			cir.setReturnValue(InteractionResult.PASS);
	}

	@WrapOperation(method = "performUseItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"))
	private InteractionResult securitycraft$protectKeypadDoor(ItemStack stack, UseOnContext context, Operation<InteractionResult> original) {
		if (DoorInteraction.isItemUseDenied(context.getLevel(), context.getClickedPos(), stack))
			return InteractionResult.PASS;

		return original.call(stack, context);
	}

	@ModifyExpressionValue(method = "continueDestroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
	private SoundType securitycraft$disguisedHitSound(SoundType original, @Local(argsOnly = true) BlockPos pos) {
		return IDisguisable.getDisguisedSoundType(Minecraft.getInstance().level, pos, original);
	}
}
