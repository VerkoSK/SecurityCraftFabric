package net.geforcemods.securitycraft.mixin.camera;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import net.geforcemods.securitycraft.SecurityCraftClient;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.contextualbar.ContextualBarRenderer;

@Mixin(Gui.class)
public class GuiCameraMixin {
	@WrapWithCondition(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
	private boolean securitycraft$suppressContextualBarBackground(ContextualBarRenderer renderer, GuiGraphics guiGraphics, net.minecraft.client.DeltaTracker deltaTracker) {
		return !SecurityCraftClient.isPlayerMountedOnCamera();
	}

	@WrapWithCondition(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
	private boolean securitycraft$suppressContextualBar(ContextualBarRenderer renderer, GuiGraphics guiGraphics, net.minecraft.client.DeltaTracker deltaTracker) {
		return !SecurityCraftClient.isPlayerMountedOnCamera();
	}

	@WrapWithCondition(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderExperienceLevel(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;I)V"))
	private boolean securitycraft$suppressExperienceLevel(GuiGraphics guiGraphics, net.minecraft.client.gui.Font font, int level) {
		return !SecurityCraftClient.isPlayerMountedOnCamera();
	}

	@Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
	private void securitycraft$suppressEffects(GuiGraphics guiGraphics, net.minecraft.client.DeltaTracker deltaTracker, CallbackInfo ci) {
		if (SecurityCraftClient.isPlayerMountedOnCamera())
			ci.cancel();
	}
}
