package net.geforcemods.securitycraft.screen;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.PasscodeProtected;
import net.geforcemods.securitycraft.misc.StillValid;
import net.geforcemods.securitycraft.network.SetPasscodePayload;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The passcode-setting screen (owner sets/replaces the code). 1:1 with upstream SetPasscodeScreen. */
public class SetPasscodeScreen extends Screen implements StillValid {
	private static final ResourceLocation TEXTURE = SCContent.id("textures/gui/container/blank.png");
	private final int imageWidth = 176;
	private final int imageHeight = 166;
	private final BlockPos pos;
	private BlockEntity be;
	private final Component setup;
	private final MutableComponent combined;
	private int leftPos;
	private int topPos;
	private EditBox keycodeTextbox;
	private Button saveAndContinueButton;

	public SetPasscodeScreen(BlockPos pos, Component title) {
		super(title);
		this.pos = pos;
		setup = Utils.localize("gui.securitycraft:passcode.setup");
		combined = title.plainCopy().append(Component.literal(" ")).append(setup);
	}

	@Override
	public boolean stillValid(Player player) {
		//the block entity of a block that was just converted may arrive after the screen was opened
		if (be == null && player.level().getBlockEntity(pos) instanceof PasscodeProtected passcodeProtected)
			be = (BlockEntity) passcodeProtected;

		return be == null || Container.stillValidBlockEntity(be, player);
	}

	@Override
	protected void init() {
		super.init();
		leftPos = (width - imageWidth) / 2;
		topPos = (height - imageHeight) / 2;
		saveAndContinueButton = addRenderableWidget(Button.builder(Utils.localize("gui.securitycraft:passcode.save"), this::saveAndContinueButtonClicked).bounds(width / 2 - 48, height / 2 + 30 + 10, 100, 20).build());
		saveAndContinueButton.active = false;
		keycodeTextbox = addRenderableWidget(new EditBox(font, width / 2 - 37, height / 2 - 47, 77, 12, Component.empty()));
		keycodeTextbox.setMaxLength(Integer.MAX_VALUE);
		keycodeTextbox.setFilter(s -> s.matches("\\d*"));
		keycodeTextbox.setResponder(text -> saveAndContinueButton.active = !text.isEmpty());
		setInitialFocus(keycodeTextbox);
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.render(guiGraphics, mouseX, mouseY, partialTicks);
		guiGraphics.drawString(font, "CODE:", width / 2 - 67, height / 2 - 47 + 2, 0xFF404040, false);

		if (font.width(combined) < imageWidth - 10)
			guiGraphics.drawString(font, combined, width / 2 - font.width(combined) / 2, topPos + 6, 0xFF404040, false);
		else {
			guiGraphics.drawString(font, title, width / 2 - font.width(title) / 2, topPos + 6, 0xFF404040, false);
			guiGraphics.drawString(font, setup, width / 2 - font.width(setup) / 2, topPos + 16, 0xFF404040, false);
		}
	}

	@Override
	public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		renderTransparentBackground(guiGraphics);
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (minecraft.options.keyInventory.matches(keyCode, scanCode)) {
			onClose();
			return true;
		}
		else if (keyCode == InputConstants.KEY_NUMPADENTER || keyCode == InputConstants.KEY_RETURN && saveAndContinueButton.active)
			saveAndContinueButtonClicked(saveAndContinueButton);

		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void saveAndContinueButtonClicked(Button button) {
		ClientPlayNetworking.send(new SetPasscodePayload(pos, keycodeTextbox.getValue()));
		onClose();
	}
}
