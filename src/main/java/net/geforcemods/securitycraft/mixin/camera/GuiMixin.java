package net.geforcemods.securitycraft.mixin.camera;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.sugar.Local;

import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

@Mixin(value = Gui.class, priority = 1100)
public class GuiMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	/**
	 * Renders the camera tint if a lens is installed. This cannot be done in a standard overlay, as the tint needs to exist even
	 * when the GUI is hidden with F1
	 */
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void securitycraft$renderCameraTint(DeltaTracker deltaTracker, boolean shouldRenderLevel, boolean resourcesLoaded, CallbackInfo ci, @Local GuiGraphicsExtractor guiGraphics) {
		if (minecraft.getCameraEntity() instanceof SecurityCamera) {
			if (!(minecraft.level.getBlockEntity(minecraft.getCameraEntity().blockPosition()) instanceof SecurityCameraBlockEntity be))
				return;

			ItemStack lens = be.getLensContainer().getItem(0);

			if (lens.has(DataComponents.DYED_COLOR))
				guiGraphics.fill(0, 0, guiGraphics.guiWidth(), guiGraphics.guiHeight(), lens.get(DataComponents.DYED_COLOR).rgb() + (be.getOpacity() << 24));
		}
	}
}
