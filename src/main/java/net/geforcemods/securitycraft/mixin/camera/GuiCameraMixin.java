package net.geforcemods.securitycraft.mixin.camera;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.geforcemods.securitycraft.SecurityCraftClient;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.contextualbar.ContextualBarRenderer;

@Mixin(Gui.class)
public class GuiCameraMixin {
	@WrapOperation(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
	private void securitycraft$suppressContextualBarBackground(ContextualBarRenderer renderer, GuiGraphics guiGraphics, DeltaTracker deltaTracker, Operation<Void> original) {
		if (!SecurityCraftClient.isPlayerMountedOnCamera())
			original.call(renderer, guiGraphics, deltaTracker);
	}

	@WrapOperation(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderExperienceLevel(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;I)V"))
	private void securitycraft$suppressExperienceLevel(GuiGraphics guiGraphics, Font font, int experienceLevel, Operation<Void> original) {
		if (!SecurityCraftClient.isPlayerMountedOnCamera())
			original.call(guiGraphics, font, experienceLevel);
	}

	@WrapOperation(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
	private void securitycraft$suppressContextualBar(ContextualBarRenderer renderer, GuiGraphics guiGraphics, DeltaTracker deltaTracker, Operation<Void> original) {
		if (!SecurityCraftClient.isPlayerMountedOnCamera())
			original.call(renderer, guiGraphics, deltaTracker);
	}

	@Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
	private void securitycraft$suppressEffects(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (SecurityCraftClient.isPlayerMountedOnCamera())
			ci.cancel();
	}
}
