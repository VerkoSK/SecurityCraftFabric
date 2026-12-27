package net.geforcemods.securitycraft.misc;

import net.geforcemods.securitycraft.SecurityCraftClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum CameraRedstoneModuleState {
	NOT_INSTALLED((extractor, x, y) -> extractor.blitSprite(GuiPipeline.TEXTURED, SecurityCraftClient.REDSTONE_MODULE_NOT_PRESENT_SPRITE, x, y, 12, 12)),
	DEACTIVATED((extractor, x, y) -> extractor.blitSprite(GuiPipeline.TEXTURED, SecurityCraftClient.REDSTONE_MODULE_PRESENT_SPRITE, x, y, 12, 12)),
	ACTIVATED((extractor, x, y) -> extractor.item(SecurityCraftClient.REDSTONE.create(), x - 2, y - 2));

	@FunctionalInterface
	public interface RenderFunction {
		void accept(GuiGraphicsExtractor extractor, int x, int y);
	}

	private final RenderFunction renderer;

	CameraRedstoneModuleState(RenderFunction renderer) {
		this.renderer = renderer;
	}

	public void render(GuiGraphicsExtractor extractor, int x, int y) {
		renderer.accept(extractor, x, y);
	}
}
