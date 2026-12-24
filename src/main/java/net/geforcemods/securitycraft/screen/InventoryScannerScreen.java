package net.geforcemods.securitycraft.screen;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.InventoryScannerBlockEntity;
import net.geforcemods.securitycraft.inventory.InventoryScannerMenu;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.ClientUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class InventoryScannerScreen extends AbstractContainerScreen<InventoryScannerMenu> {
	private static final Identifier REGULAR_INVENTORY = SecurityCraft.resLoc("textures/gui/container/inventory_scanner_gui.png");
	private static final Identifier ENHANCED_INVENTORY = SecurityCraft.resLoc("textures/gui/container/inventory_scanner_enhanced_gui.png");
	private static final Identifier LENS_SLOT = SecurityCraft.resLoc("slot/lens");
	public final InventoryScannerBlockEntity be;
	private boolean owns = false;
	private boolean hasRedstoneModule = false, hasStorageModule = false;
	private final Component infoStringRedstone, infoStringStorage;
	private static final Style UNDERLINE = Style.EMPTY.applyFormat(ChatFormatting.UNDERLINE);
	private final Component prohibitedItems = Utils.localize("gui.securitycraft:invScan.prohibitedItems");
	private final Component adminMode = Utils.localize("gui.securitycraft:invScan.mode.admin").setStyle(UNDERLINE);
	private final Component viewMode = Utils.localize("gui.securitycraft:invScan.mode.view").setStyle(UNDERLINE);
	private final Component storage = Utils.localize("gui.securitycraft:invScan.storage");
	private Component redstoneModuleTooltip = null;
	private Component storageModuleTooltip = null;

	public InventoryScannerScreen(InventoryScannerMenu menu, Inventory inv, Component title) {
		super(menu, inv, title, menu.be.isModuleEnabled(ModuleType.STORAGE) ? 246 : 190, 196);
		be = menu.be;
		owns = be.isOwnedBy(inv.player);
		hasRedstoneModule = be.isModuleEnabled(ModuleType.REDSTONE);
		hasStorageModule = be.isModuleEnabled(ModuleType.STORAGE);
		infoStringRedstone = Utils.localize("gui.securitycraft:invScan.emit_redstone", Utils.localize("gui.securitycraft:invScan." + (hasRedstoneModule ? "yes" : "no")));
		infoStringStorage = Utils.localize("gui.securitycraft:invScan.check_inv", Utils.localize("gui.securitycraft:invScan." + (hasStorageModule ? "yes" : "no")));

		if (!hasRedstoneModule)
			redstoneModuleTooltip = Utils.localize("gui.securitycraft:invScan.notInstalled", Utils.localize(SCContent.REDSTONE_MODULE.getDescriptionId()));

		if (!hasStorageModule)
			storageModuleTooltip = Utils.localize("gui.securitycraft:invScan.notInstalled", Utils.localize(SCContent.STORAGE_MODULE.getDescriptionId()));
	}

	public int getLeftPos() {
		return leftPos;
	}

	public int getTopPos() {
		return topPos;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTicks) {
		super.extractRenderState(extractor, mouseX, mouseY, partialTicks);

		extractor.textWithWordWrap(font, infoStringRedstone, leftPos + 28, topPos + 45, 150, 0xFF404040, false);
		extractor.textWithWordWrap(font, infoStringStorage, leftPos + 28, topPos + 75, 150, 0xFF404040, false);
		ClientUtils.renderModuleInfo(extractor, font, ModuleType.REDSTONE, redstoneModuleTooltip, hasRedstoneModule, leftPos + 8, topPos + 45, mouseX, mouseY);
		ClientUtils.renderModuleInfo(extractor, font, ModuleType.STORAGE, storageModuleTooltip, hasStorageModule, leftPos + 8, topPos + 75, mouseX, mouseY);
		extractTooltip(extractor, mouseX, mouseY);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
		extractor.text(font, prohibitedItems, 8, 6, 0xFF404040, false);
		extractor.text(font, be.isOwnedBy(minecraft.player) ? adminMode : viewMode, 112, 6, 0xFF404040, false);

		if (hasStorageModule && owns)
			extractor.text(font, storage, 188, 18, 0xFF404040, false);

		extractor.text(font, Utils.INVENTORY_TEXT, 15, imageHeight - 93, 0xFF404040, false);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTicks) {
		super.extractBackground(extractor, mouseX, mouseY, partialTicks);
		extractor.blit(RenderPipelines.GUI_TEXTURED, hasStorageModule && owns ? ENHANCED_INVENTORY : REGULAR_INVENTORY, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight + 30, 256, 256);

		if (be.getLensContainer().getItem(0).isEmpty())
			extractor.blitSprite(RenderPipelines.GUI_TEXTURED, LENS_SLOT, leftPos + 159, topPos + 89, 16, 16);
	}
}
