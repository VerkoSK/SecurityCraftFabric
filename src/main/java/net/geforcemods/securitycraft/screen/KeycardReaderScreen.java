package net.geforcemods.securitycraft.screen;

import java.util.Arrays;
import java.util.Optional;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.KeycardReaderBlockEntity;
import net.geforcemods.securitycraft.components.KeycardData;
import net.geforcemods.securitycraft.inventory.KeycardReaderMenu;
import net.geforcemods.securitycraft.items.KeycardItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.SCSounds;
import net.geforcemods.securitycraft.network.SetKeycardUsesPayload;
import net.geforcemods.securitycraft.network.SyncKeycardSettingsPayload;
import net.geforcemods.securitycraft.screen.components.ActiveBasedTextureButton;
import net.geforcemods.securitycraft.screen.components.TextHoverChecker;
import net.geforcemods.securitycraft.screen.components.TogglePictureButton;
import net.geforcemods.securitycraft.util.ClientUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * The keycard reader/lock's programming screen: put an unlinked (or your own already-linked) keycard in the slot,
 * pick which levels it should open, optionally restrict it to one player's name, then Link. Laid out to match
 * upstream's screen 1:1 (signature field + stepper row, level toggles, usable-by field, uses field + return
 * button, link button, a top-left Smart Module indicator). Matches upstream's Smart Module gate too: without one
 * installed, level toggling is restricted to "exactly this level" (default) or "this level and every one above it"
 * (the "=" / ">=" button, upstream-style); with one installed, each level toggles independently and that button
 * disappears. The level toggle icons are this port's own (1.20.1 predates the per-sprite gui/sprites/...
 * convention vanilla's beacon confirm/cancel icon would need, so copying it by UV offset from the old spritesheet
 * wasn't worth the risk of getting the offset wrong).
 */
public class KeycardReaderScreen extends AbstractContainerScreen<KeycardReaderMenu> {
	private static final Identifier TEXTURE = SCContent.id("textures/gui/container/keycard_reader.png");
	private static final Identifier LEVEL_CONFIRM_SPRITE = SCContent.id("widget/level_confirm");
	private static final Identifier LEVEL_CANCEL_SPRITE = SCContent.id("widget/level_cancel");
	private static final Identifier RANDOM_SPRITE = SCContent.id("widget/random");
	private static final Identifier RANDOM_INACTIVE_SPRITE = SCContent.id("widget/random_inactive");
	private static final Identifier RESET_SPRITE = SCContent.id("widget/reset");
	private static final Identifier RESET_INACTIVE_SPRITE = SCContent.id("widget/reset_inactive");
	private static final Identifier RETURN_SPRITE = SCContent.id("widget/return");
	private static final Identifier RETURN_INACTIVE_SPRITE = SCContent.id("widget/return_inactive");
	private static final Identifier WARNING_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("world_list/warning_highlighted");
	private static final Component EQUALS = Component.literal("=");
	private static final Component GREATER_EQUALS = Component.literal(">=");
	private static final int MAX_SIGNATURE = 99999;
	private static final java.util.Random RANDOM = new java.util.Random();

	private final Component signatureText = Utils.localize("gui.securitycraft:keycard_reader.signature");
	private final Component levelMismatchInfo = Utils.localize("gui.securitycraft:keycard_reader.level_mismatch");
	private final Component limitedInfo = Utils.localize("tooltip.securitycraft:keycard.limited_info");
	private final KeycardReaderBlockEntity be;
	private final boolean isOwner;
	private final boolean hasSmartModule;
	private final Component smartModuleTooltip;
	private boolean[] acceptedLevels;
	private boolean isExactLevel = true;
	private int signature;
	private int previousSignature;
	private int signatureTextLength;
	private int signatureTextStartX;
	private final TogglePictureButton[] levelBoxes = new TogglePictureButton[5];
	private EditBox signatureField, usableByField, usesField;
	private TextHoverChecker usesHoverChecker;
	private Button minusThree, minusTwo, minusOne, reset, plusOne, plusTwo, plusThree, randomize;
	private Button linkButton;
	private ActiveBasedTextureButton setUsesButton;
	private boolean firstTick = true;

	public KeycardReaderScreen(KeycardReaderMenu menu, Inventory inv, Component title) {
		super(menu, inv, title);
		be = menu.be;
		acceptedLevels = be.getAcceptedLevels().clone();
		previousSignature = signature = Mth.clamp(be.getSignature(), 0, MAX_SIGNATURE);
		isOwner = be.isOwnedBy(inv.player);
		hasSmartModule = be.isModuleEnabled(ModuleType.SMART);
		smartModuleTooltip = Utils.localize(hasSmartModule ? "gui.securitycraft:keycard_reader.smartModule" : "gui.securitycraft:keycard_reader.noSmartModule");
		imageWidth = 176;
		imageHeight = 249;
	}

	@Override
	public void init() {
		super.init();

		signatureTextLength = font.width(signatureText);
		signatureTextStartX = imageWidth / 2 - signatureTextLength + 5;

		int buttonY = topPos + 35;
		int activeButtons = 0;
		int firstActiveButton = -1;

		signatureField = addRenderableWidget(new EditBox(font, leftPos + 96, topPos + 21, 40, 12, Component.empty()));
		signatureField.setValue(leftPaddedSignature());
		signatureField.setFilter(s -> s.matches("\\d{0,5}"));
		signatureField.setMaxLength(5);
		signatureField.setEditable(isOwner);
		signatureField.setResponder(this::changeSignatureFromField);

		minusThree = addRenderableWidget(Button.builder(Component.literal("---"), b -> changeSignature(signature - 100)).bounds(leftPos + 22, buttonY, 24, 13).build());
		minusTwo = addRenderableWidget(Button.builder(Component.literal("--"), b -> changeSignature(signature - 10)).bounds(leftPos + 48, buttonY, 18, 13).build());
		minusOne = addRenderableWidget(Button.builder(Component.literal("-"), b -> changeSignature(signature - 1)).bounds(leftPos + 68, buttonY, 12, 13).build());
		reset = addRenderableWidget(new ActiveBasedTextureButton(leftPos + 82, buttonY, 12, 13, RESET_SPRITE, RESET_INACTIVE_SPRITE, 1, 1, 10, 10, b -> changeSignature(previousSignature)));
		plusOne = addRenderableWidget(Button.builder(Component.literal("+"), b -> changeSignature(signature + 1)).bounds(leftPos + 96, buttonY, 12, 13).build());
		plusTwo = addRenderableWidget(Button.builder(Component.literal("++"), b -> changeSignature(signature + 10)).bounds(leftPos + 110, buttonY, 18, 13).build());
		plusThree = addRenderableWidget(Button.builder(Component.literal("+++"), b -> changeSignature(signature + 100)).bounds(leftPos + 130, buttonY, 24, 13).build());
		randomize = addRenderableWidget(new ActiveBasedTextureButton(leftPos + 156, buttonY, 12, 13, RANDOM_SPRITE, RANDOM_INACTIVE_SPRITE, 1, 1, 10, 10, b -> changeSignature(RANDOM.nextInt(MAX_SIGNATURE))));
		randomize.setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:keycard_reader.randomize_signature")));

		for (Button b : new Button[] {
				minusThree, minusTwo, minusOne, reset, plusOne, plusTwo, plusThree, randomize
		}) {
			b.active = isOwner;
		}

		for (int i = 0; i < 5; i++) {
			int index = i;
			int y = topPos + 50 + (i + 1) * 17;

			levelBoxes[i] = addRenderableWidget(new TogglePictureButton(leftPos + 100, y, 15, 15, 2, 2, 11, 11, LEVEL_CANCEL_SPRITE, LEVEL_CONFIRM_SPRITE, acceptedLevels[i], selected -> onLevelToggled(index, selected)));
			levelBoxes[i].active = isOwner;

			if (!hasSmartModule && acceptedLevels[i]) {
				if (firstActiveButton == -1)
					firstActiveButton = i;

				activeButtons++;
			}
		}

		//only meaningful without a Smart Module: with one, every level toggles independently and there is no mode to pick
		if (!hasSmartModule) {
			if (activeButtons == 1)
				isExactLevel = true;
			else if (activeButtons == 0) {
				isExactLevel = true;
				setLevelState(0, true);
			}
			else {
				boolean active = false;

				isExactLevel = false;

				for (int i = 0; i < 5; i++) {
					if (i == firstActiveButton)
						active = true;

					setLevelState(i, active);
				}
			}

			Button exactLevelButton = addRenderableWidget(Button.builder(isExactLevel ? EQUALS : GREATER_EQUALS, b -> {
				boolean change = false;

				isExactLevel = !isExactLevel;

				for (int i = 0; i < 5; i++) {
					if (change)
						setLevelState(i, !isExactLevel);
					else
						change = acceptedLevels[i];
				}

				b.setMessage(isExactLevel ? EQUALS : GREATER_EQUALS);
			}).bounds(leftPos + 135, topPos + 67, 18, 18).build());
			exactLevelButton.active = isOwner;
		}

		usableByField = addRenderableWidget(new EditBox(font, leftPos + 8, topPos + 66, 70, 15, Component.empty()));
		usableByField.setTooltip(Tooltip.create(Utils.localize("gui.securitycraft:keycard_reader.usable_by.tooltip")));
		usableByField.setHint(Utils.localize("gui.securitycraft:keycard_reader.usable_by.hint"));
		usableByField.setMaxLength(16);

		linkButton = addRenderableWidget(Button.builder(Utils.localize("gui.securitycraft:keycard_reader.link"), b -> {
			previousSignature = signature;
			changeSignature(signature);
			ClientPlayNetworking.send(new SyncKeycardSettingsPayload(be.getBlockPos(), acceptedLevels, signature, true, getUsableBy()));

			if (menu.keycardSlot.getItem().getHoverName().getString().equalsIgnoreCase("Zelda"))
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SCSounds.GET_ITEM.event, 1.0F, 1.25F));
		}).bounds(leftPos + 8, topPos + 126, 70, 20).build());
		linkButton.active = false;

		usesField = addRenderableWidget(new EditBox(font, leftPos + 28, topPos + 107, 30, 15, Component.empty()));
		usesField.setFilter(s -> s.matches("\\d*"));
		usesField.setMaxLength(3);
		usesHoverChecker = new TextHoverChecker(topPos + 107, topPos + 122, leftPos + 28, leftPos + 58, limitedInfo);

		setUsesButton = addRenderableWidget(new ActiveBasedTextureButton(leftPos + 62, topPos + 106, 16, 17, RETURN_SPRITE, RETURN_INACTIVE_SPRITE, 2, 2, 14, 14, b -> {
			if (!usesField.getValue().isEmpty())
				ClientPlayNetworking.send(new SetKeycardUsesPayload(be.getBlockPos(), Integer.parseInt(usesField.getValue())));
		}));
		setUsesButton.active = false;

		//set the correct active/inactive state for the stepper buttons up front, instead of only after the first click
		changeSignature(signature);
	}

	/**
	 * With a Smart Module installed, each level is an independent on/off toggle. Without one, upstream restricts it
	 * to either "=" (exactly this level - clicking one unchecks every other) or ">=" (this level and every one
	 * above it), picked with the button next to the list.
	 */
	private void onLevelToggled(int index, boolean selected) {
		if (hasSmartModule) {
			setLevelState(index, selected);
			return;
		}

		for (int i = 0; i < 5; i++) {
			setLevelState(i, isExactLevel ? i == index : i >= index);
		}
	}

	private void setLevelState(int index, boolean active) {
		acceptedLevels[index] = active;
		levelBoxes[index].setCurrentIndex(active ? 1 : 0);
	}

	private void changeSignatureFromField(String value) {
		if (!value.isEmpty())
			changeSignature(Integer.parseInt(value), true);
	}

	private void changeSignature(int newSignature) {
		changeSignature(newSignature, false);
	}

	private void changeSignature(int newSignature, boolean throughField) {
		if (!isOwner)
			return;

		signature = Mth.clamp(newSignature, 0, MAX_SIGNATURE);
		minusThree.active = minusTwo.active = minusOne.active = signature != 0;
		plusOne.active = plusTwo.active = plusThree.active = signature != MAX_SIGNATURE;
		reset.active = signature != previousSignature;

		if (!throughField)
			signatureField.setValue(leftPaddedSignature());
	}

	private String leftPaddedSignature() {
		return String.format("%05d", signature);
	}

	private Optional<String> getUsableBy() {
		String value = usableByField.getValue();

		return value == null || value.isBlank() ? Optional.empty() : Optional.of(value);
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
		guiGraphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2, 6, 0xFF404040, false);
		guiGraphics.drawString(font, signatureText, signatureTextStartX, 23, 0xFF404040, false);

		Component keycardLevels = Utils.localize("gui.securitycraft:keycard_reader.keycard_levels");

		guiGraphics.drawString(font, keycardLevels, 170 - font.width(keycardLevels), 56, 0xFF404040, false);

		for (int i = 1; i <= 5; i++) {
			guiGraphics.drawString(font, "" + i, 91, 55 + 17 * i, 0xFF404040, false);
		}

		guiGraphics.drawString(font, playerInventoryTitle, 8, imageHeight - 93, 0xFF404040, false);
	}

	@Override
	public void containerTick() {
		super.containerTick();

		ItemStack stack = menu.keycardSlot.getItem();
		boolean isEmpty = stack.isEmpty();
		boolean wasActive = usesField.active;
		KeycardData keycardData = stack.get(SCContent.KEYCARD_DATA);
		boolean hasData = keycardData != null;
		boolean enabled = !isEmpty && hasData && keycardData.limited();
		int cardSignature = hasData && keycardData.linked() ? keycardData.signature() : -1;
		String cardUsableBy = hasData ? keycardData.usableBy() : "";

		usesField.setEditable(enabled);
		usesField.active = enabled;

		if (!wasActive && enabled)
			usesField.setValue("" + keycardData.usesLeft());
		else if (wasActive && !enabled)
			usesField.setValue("");

		if (firstTick) {
			linkButton.active = false;
			setUsesButton.active = false;
			firstTick = false;
			return;
		}

		setUsesButton.active = enabled && usesField.getValue() != null && !usesField.getValue().isEmpty() && !("" + keycardData.usesLeft()).equals(usesField.getValue());
		linkButton.active = !isEmpty && (cardSignature != signature || !cardUsableBy.equals(usableByField.getValue()));
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.render(guiGraphics, mouseX, mouseY, partialTicks);

		ItemStack stack = menu.keycardSlot.getItem();

		if (!stack.isEmpty() && stack.getItem() instanceof KeycardItem keycard && !acceptedLevels[keycard.getLevel()]) {
			int left = leftPos + 18;
			int top = topPos + 82;

			guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, WARNING_HIGHLIGHTED_SPRITE, left, top, 24, 24);

			if (mouseX >= left && mouseX <= left + 12 && mouseY >= top && mouseY <= top + 22)
				guiGraphics.setComponentTooltipForNextFrame(font, Arrays.asList(levelMismatchInfo), mouseX, mouseY);
		}

		if (!usesField.active && !stack.isEmpty() && usesHoverChecker.checkHover(mouseX, mouseY))
			guiGraphics.setComponentTooltipForNextFrame(font, usesHoverChecker.getLines(), mouseX, mouseY);

		renderTooltip(guiGraphics, mouseX, mouseY);
		ClientUtils.renderModuleInfo(guiGraphics, font, ModuleType.SMART, smartModuleTooltip, hasSmartModule, leftPos + 5, topPos + 5, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
		guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (minecraft.player.isSpectator())
			return false;

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (isOwner && mouseX >= leftPos + signatureTextStartX && mouseY >= topPos + 23 && mouseX <= leftPos + signatureTextStartX + signatureTextLength + 42 && mouseY <= topPos + 43)
			changeSignature(signature + (int) Math.signum(scrollY));

		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (usableByField.isFocused()) {
			if (minecraft.options.keyInventory.matches(event) || minecraft.options.keySwapOffhand.matches(event) || minecraft.options.keyPickItem.matches(event))
				return false;
		}

		return super.keyPressed(event);
	}

	@Override
	public void removed() {
		super.removed();

		if (isOwner) {
			be.setAcceptedLevels(acceptedLevels);
			be.setSignature(signature);
			ClientPlayNetworking.send(new SyncKeycardSettingsPayload(be.getBlockPos(), acceptedLevels, signature, false, getUsableBy()));
		}
	}
}
