package net.geforcemods.securitycraft.misc;

import net.geforcemods.securitycraft.SecurityCraftClient;
import net.minecraft.client.gui.GuiGraphics;

public enum CameraRedstoneModuleState {
	NOT_INSTALLED((guiGraphics, x, y) -> guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, SecurityCraftClient.REDSTONE_MODULE_NOT_PRESENT_SPRITE, x, y, 12, 12)),
	DEACTIVATED((guiGraphics, x, y) -> guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, SecurityCraftClient.REDSTONE_MODULE_PRESENT_SPRITE, x, y, 12, 12)),
	ACTIVATED((guiGraphics, x, y) -> guiGraphics.renderItem(SecurityCraftClient.REDSTONE, x - 2, y - 2));

	@FunctionalInterface
	public interface RenderFunction {
		void accept(GuiGraphics guiGraphics, int x, int y);
	}

	private final RenderFunction renderer;

	CameraRedstoneModuleState(RenderFunction renderer) {
		this.renderer = renderer;
	}

	public void render(GuiGraphics guiGraphics, int x, int y) {
		renderer.accept(guiGraphics, x, y);
	}
}
