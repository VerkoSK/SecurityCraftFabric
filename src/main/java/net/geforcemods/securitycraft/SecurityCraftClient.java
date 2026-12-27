package net.geforcemods.securitycraft;



import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;

import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

import net.geforcemods.securitycraft.misc.TintMode;

import net.geforcemods.securitycraft.network.OpenKeypadScreenPayload;

import net.geforcemods.securitycraft.screen.CheckPasscodeScreen;

import net.geforcemods.securitycraft.screen.SetPasscodeScreen;

import net.minecraft.client.Minecraft;

import net.minecraft.world.level.block.Block;

import net.minecraft.client.renderer.RenderType;



/** Client entrypoint: keypad screen packet + configurable reinforced-block tint (see {@link TintMode}). */

public class SecurityCraftClient implements ClientModInitializer {

	/** Opens the allow/deny-list editor for the given module stack (called client-side only). */

	public static void executeOnClient(Runnable runnable) {
		Minecraft.getInstance().execute(runnable);
	}

	public static void sendToServer(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
		ClientPlayNetworking.send(payload);
	}

	public static final net.geforcemods.securitycraft.util.BlockEntityRenderDelegate DISGUISED_BLOCK_RENDER_DELEGATE = new net.geforcemods.securitycraft.util.BlockEntityRenderDelegate();
	public static final net.geforcemods.securitycraft.util.BlockEntityRenderDelegate PROJECTOR_RENDER_DELEGATE = new net.geforcemods.securitycraft.util.BlockEntityRenderDelegate();

	public static void putDisguisedRenderDelegate(net.minecraft.world.level.block.entity.BlockEntity be, net.minecraft.world.level.block.state.BlockState state) {
		DISGUISED_BLOCK_RENDER_DELEGATE.putDelegateFor(be, state);
	}

	public static void removeDisguisedRenderDelegate(net.minecraft.world.level.block.entity.BlockEntity be) {
		DISGUISED_BLOCK_RENDER_DELEGATE.removeDelegateOf(be);
	}

	public static void putProjectorRenderDelegate(net.minecraft.world.level.block.entity.BlockEntity be, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.item.ItemStack stack) {
		PROJECTOR_RENDER_DELEGATE.putDelegateFor(be, state, stack);
	}

	public static void removeProjectorRenderDelegate(net.minecraft.world.level.block.entity.BlockEntity be) {
		PROJECTOR_RENDER_DELEGATE.removeDelegateOf(be);
	}

	public static void openEditModuleScreen(net.minecraft.world.item.ItemStack stack) {

		Minecraft.getInstance().setScreen(new net.geforcemods.securitycraft.screen.EditModuleScreen(stack));

	}



	/** Opens the SecurityCraft Manual (called client-side only). */

	public static void openManualScreen() {

		Minecraft.getInstance().setScreen(new net.geforcemods.securitycraft.screen.SCManualScreen());

	}



	/** Opens the mine remote access tool screen for the given stack (called client-side only). */

	public static void openMRATScreen(net.minecraft.world.item.ItemStack stack) {

		Minecraft.getInstance().setScreen(new net.geforcemods.securitycraft.screen.MineRemoteAccessToolScreen(stack));

	}



	public static final net.minecraft.client.model.geom.ModelLayerLocation SECURITY_CAMERA_LOCATION = new net.minecraft.client.model.geom.ModelLayerLocation(SCContent.id("security_camera"), "main");
	public static final net.minecraft.client.model.geom.ModelLayerLocation BULLET_LOCATION = new net.minecraft.client.model.geom.ModelLayerLocation(SCContent.id("bullet"), "main");
	public static final net.minecraft.client.model.geom.ModelLayerLocation SENTRY_LOCATION = new net.minecraft.client.model.geom.ModelLayerLocation(SCContent.id("sentry"), "main");

	public static final net.minecraft.resources.ResourceLocation BACKGROUND_SPRITE = SCContent.id("hud/camera/background");
	public static final net.minecraft.resources.ResourceLocation LIVE_SPRITE = SCContent.id("hud/camera/live");
	public static final net.minecraft.resources.ResourceLocation NIGHT_VISION_INACTIVE_SPRITE = SCContent.id("hud/camera/night_vision_inactive");
	public static final net.minecraft.resources.ResourceLocation REDSTONE_MODULE_NOT_PRESENT_SPRITE = SCContent.id("hud/camera/redstone_module_not_present");
	public static final net.minecraft.resources.ResourceLocation REDSTONE_MODULE_PRESENT_SPRITE = SCContent.id("hud/camera/redstone_module_present");
	public static final net.minecraft.resources.ResourceLocation NIGHT_VISION = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "textures/mob_effect/night_vision.png");
	public static final net.minecraft.world.item.ItemStack REDSTONE = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.REDSTONE);

	public static final float EMPTY_STATE = 0.0F, UNKNOWN_STATE = 0.25F, NOT_LINKED_STATE = 0.5F, LINKED_STATE = 0.75F;

	private static final net.minecraft.network.chat.Component REDSTONE_NOTE = net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:camera.toggleRedstoneNote");

	private static final net.minecraft.network.chat.Component SMART_MODULE_NOTE = net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:camera.smartModuleNote");

	private static final CameraKeyInfoEntry[] CAMERA_KEY_INFO_LIST = {

			new CameraKeyInfoEntry(() -> true, options -> net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:camera.lookAround", options.keyUp.getTranslatedKeyMessage(), options.keyLeft.getTranslatedKeyMessage(), options.keyDown.getTranslatedKeyMessage(), options.keyRight.getTranslatedKeyMessage()), $ -> true),

			new CameraKeyInfoEntry(() -> true, options -> net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:camera.exit", options.keyShift.getTranslatedKeyMessage()), $ -> true),

			new CameraKeyInfoEntry(() -> true, $ -> net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:camera.zoom", net.geforcemods.securitycraft.misc.KeyBindings.cameraZoomIn.getTranslatedKeyMessage(), net.geforcemods.securitycraft.misc.KeyBindings.cameraZoomOut.getTranslatedKeyMessage()), $ -> true),

			new CameraKeyInfoEntry(() -> ConfigHandler.allowCameraNightVision, $ -> net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:camera.activateNightVision", net.geforcemods.securitycraft.misc.KeyBindings.cameraActivateNightVision.getTranslatedKeyMessage()), $ -> true),

			new CameraKeyInfoEntry(() -> true, $ -> net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:camera.toggleRedstone", net.geforcemods.securitycraft.misc.KeyBindings.cameraEmitRedstone.getTranslatedKeyMessage()), be -> be.isModuleEnabled(net.geforcemods.securitycraft.misc.ModuleType.REDSTONE)),

			new CameraKeyInfoEntry(() -> true, $ -> REDSTONE_NOTE, be -> be.isModuleEnabled(net.geforcemods.securitycraft.misc.ModuleType.REDSTONE)),

			new CameraKeyInfoEntry(() -> true, $ -> net.geforcemods.securitycraft.util.Utils.localize("gui.securitycraft:camera.setDefaultViewingDirection", net.geforcemods.securitycraft.misc.KeyBindings.setDefaultViewingDirection.getTranslatedKeyMessage()), be -> be.isModuleEnabled(net.geforcemods.securitycraft.misc.ModuleType.SMART)),

			new CameraKeyInfoEntry(() -> true, $ -> SMART_MODULE_NOTE, be -> be.isModuleEnabled(net.geforcemods.securitycraft.misc.ModuleType.SMART))

	};

	/** The colour of the crystal quartz blocks. */
	private static final int CRYSTAL_QUARTZ_TINT = 0xFF15B3A2;

	private static float cameraInfoMessageTime;

	private static long cameraLastDayTime = -1;

	private static long cameraLastGameTime = -1;

	private static long cameraSimulatedOffset = 0;



	public static boolean isPlayerMountedOnCamera() {

		return Minecraft.getInstance().cameraEntity instanceof net.geforcemods.securitycraft.entity.camera.SecurityCamera;

	}



	public static void displayCameraMonitorScreen(net.minecraft.world.item.ItemStack stack) {

		Minecraft.getInstance().setScreen(new net.geforcemods.securitycraft.screen.CameraMonitorScreen(stack));

	}



	public static void resetCameraInfoMessageTime() {

		cameraInfoMessageTime = 200;

	}



	public record CameraKeyInfoEntry(java.util.function.Supplier<Boolean> enabled, java.util.function.Function<net.minecraft.client.Options, net.minecraft.network.chat.Component> text, java.util.function.Predicate<net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity> whiteText) {

		public void drawString(net.minecraft.client.Options options, net.minecraft.client.gui.GuiGraphics guiGraphics, net.minecraft.client.gui.Font font, int scaledWidth, int scaledHeight, int heightOffset, net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity be, int alpha) {

			net.minecraft.network.chat.Component message = text.apply(options);

			int textColor = (whiteText.test(be) ? 0xFFFFFF : 0xFF3377) | (alpha << 24);



			guiGraphics.drawString(font, message, scaledWidth - font.width(message) - 8, scaledHeight - heightOffset, textColor, true);

		}

	}



	private static void cameraOverlay(net.minecraft.client.gui.GuiGraphics guiGraphics, net.minecraft.client.DeltaTracker deltaTracker) {

		Minecraft mc = Minecraft.getInstance();

		net.minecraft.client.multiplayer.ClientLevel level = mc.level;

		net.minecraft.world.entity.player.Player player = mc.player;



		if (level == null || player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen())

			return;



		float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(true);

		com.mojang.blaze3d.platform.Window window = mc.getWindow();

		int scaledWidth = window.getGuiScaledWidth();

		int scaledHeight = window.getGuiScaledHeight();

		net.minecraft.core.BlockPos pos = mc.cameraEntity.blockPosition();



		if (!(level.getBlockEntity(pos) instanceof net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity be))

			return;



		net.minecraft.client.gui.Font font = mc.font;

		net.minecraft.client.Options options = mc.options;

		net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);

		long rawDayTime = level.getDayTime();

		long gameTime = level.getGameTime();

		long dayTime;



		if (rawDayTime < 0) {

			cameraLastDayTime = rawDayTime;

			cameraLastGameTime = gameTime;

			cameraSimulatedOffset = 0;

			dayTime = rawDayTime;

		}

		else {

			if (rawDayTime != cameraLastDayTime || gameTime < cameraLastGameTime || cameraLastGameTime == -1) {

				cameraLastDayTime = rawDayTime;

				cameraLastGameTime = gameTime;

				cameraSimulatedOffset = 0;

			}

			else {

				long elapsed = gameTime - cameraLastGameTime;



				if (elapsed > 0) {

					cameraSimulatedOffset += elapsed;

					cameraLastGameTime = gameTime;

				}

			}



			dayTime = rawDayTime + cameraSimulatedOffset;

		}



		long normalizedDayTime = Math.floorMod(dayTime, 24000L);

		int hours24 = (int) ((normalizedDayTime / 1000L + 6L) % 24L);

		int hours = hours24 % 12;

		int minutes = (int) ((normalizedDayTime % 1000L) * 60L / 1000L);

		String time = String.format("%02d:%02d %s", Integer.valueOf(hours < 1 ? 12 : hours), Integer.valueOf(minutes), hours24 < 12 ? "AM" : "PM");

		int timeY = 25;



		if (be.hasCustomName()) {

			net.minecraft.network.chat.Component cameraName = be.getCustomName();



			guiGraphics.drawString(font, cameraName, scaledWidth - font.width(cameraName) - 8, 25, 0xFFFFFF, true);

			timeY += 10;

		}



		guiGraphics.drawString(font, time, scaledWidth - font.width(time) - 4, timeY, 0xFFFFFF, true);



		if (cameraInfoMessageTime >= 0) {

			float fadeOutPartialTick = Math.max(cameraInfoMessageTime + 1.0F - partialTicks, 1.0F);

			int alpha = (int) Math.ceil(255.0F * Math.min(20.0F, fadeOutPartialTick) / 20.0F);

			int heightOffset = 10;



			for (int i = CAMERA_KEY_INFO_LIST.length - 1; i >= 0; i--) {

				CameraKeyInfoEntry entry = CAMERA_KEY_INFO_LIST[i];



				if (entry.enabled().get()) {

					entry.drawString(options, guiGraphics, font, scaledWidth, scaledHeight, heightOffset, be, alpha);

					heightOffset += 10;

				}

			}

		}



		com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		guiGraphics.blitSprite(RenderType::guiTextured, BACKGROUND_SPRITE, 5, 0, 90, 20);
		guiGraphics.blitSprite(RenderType::guiTextured, LIVE_SPRITE, window.getGuiScaledWidth() - 70, 5, 65, 16);

		if (mc.player != null && !mc.player.hasEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION))
			guiGraphics.blitSprite(RenderType::guiTextured, NIGHT_VISION_INACTIVE_SPRITE, 28, 4, 16, 9);
		else
			guiGraphics.blit(RenderType::guiTextured, NIGHT_VISION, 27, -1, 0, 0, 18, 18, 18, 18);



		if (state.hasProperty(net.geforcemods.securitycraft.blocks.SecurityCameraBlock.FACING) && state.getSignal(level, pos, state.getValue(net.geforcemods.securitycraft.blocks.SecurityCameraBlock.FACING)) == 0) {

			if (!be.isModuleEnabled(net.geforcemods.securitycraft.misc.ModuleType.REDSTONE))

				net.geforcemods.securitycraft.misc.CameraRedstoneModuleState.NOT_INSTALLED.render(guiGraphics, 12, 2);

			else

				net.geforcemods.securitycraft.misc.CameraRedstoneModuleState.DEACTIVATED.render(guiGraphics, 12, 2);

		}

		else

			net.geforcemods.securitycraft.misc.CameraRedstoneModuleState.ACTIVATED.render(guiGraphics, 12, 2);

	}



	/** The tint of a reinforced block or item. Without an ownable block entity (items) the configured colour always applies. */
	public static int mixWithReinforcedTintIfEnabled(int tint, net.geforcemods.securitycraft.api.IOwnable ownable) {
		if (ownable == null)
			return net.minecraft.util.ARGB.multiply(tint, 0xFF000000 | TintMode.color());

		return TintMode.tint(Minecraft.getInstance().player, tint, ownable);
	}

	/** The reinforced tint of the block at the given position, which depends on who owns it. */
	private static int reinforcedTint(int baseTint, net.minecraft.world.level.BlockAndTintGetter view, net.minecraft.core.BlockPos pos) {
		net.minecraft.world.level.block.entity.BlockEntity be = view != null && pos != null ? view.getBlockEntity(pos) : null;

		return mixWithReinforcedTintIfEnabled(baseTint, be instanceof net.geforcemods.securitycraft.api.IOwnable ownable ? ownable : null);
	}

	private static void registerReinforcedTint(int baseTint, Block... blocks) {
		ColorProviderRegistry.BLOCK.register((state, view, pos, tintIndex) -> tintIndex == 0 ? reinforcedTint(baseTint, view, pos) : -1, blocks);
	}

	/** A disguised block takes the colours (biome tint and the like) of the block it is shown as. */
	private static void registerDisguisableBlockColor() {
		java.util.Set<Block> disguisableBlocks = java.util.Set.of(SCContent.BLOCK_CHANGE_DETECTOR, SCContent.CAGE_TRAP, SCContent.FLOOR_TRAP, SCContent.INVENTORY_SCANNER, SCContent.KEYCARD_READER, SCContent.KEYPAD, SCContent.KEYPAD_BARREL, SCContent.KEYPAD_BLAST_FURNACE, SCContent.KEYPAD_CHEST, SCContent.KEYPAD_DOOR, SCContent.KEYPAD_FURNACE, SCContent.KEYPAD_SMOKER, SCContent.KEYPAD_TRAPDOOR, SCContent.LASER_BLOCK, SCContent.PROJECTOR, SCContent.PROTECTO, SCContent.REINFORCED_BY_NAME.get("reinforced_dispenser"), SCContent.REINFORCED_BY_NAME.get("reinforced_dropper"), SCContent.REINFORCED_BY_NAME.get("reinforced_hopper"), SCContent.REINFORCED_BY_NAME.get("reinforced_observer"), SCContent.RETINAL_SCANNER, SCContent.RIFT_STABILIZER, SCContent.SCANNER_DOOR, SCContent.SCANNER_TRAPDOOR, SCContent.SECURE_TRADING_STATION, SCContent.SECURITY_CAMERA, SCContent.SENTRY_DISGUISE, SCContent.TROPHY_SYSTEM, SCContent.USERNAME_LOGGER);

		ColorProviderRegistry.BLOCK.register((state, view, pos, tintIndex) -> {
			if (view != null && pos != null && ((net.fabricmc.fabric.api.blockview.v2.FabricBlockView) view).getBlockEntityRenderData(pos) instanceof net.minecraft.world.level.block.state.BlockState shownState) {
				net.minecraft.world.level.block.state.BlockState defaultState = shownState.getBlock().defaultBlockState();

				if (!defaultState.isAir() && !disguisableBlocks.contains(defaultState.getBlock()))
					return Minecraft.getInstance().getBlockColors().getColor(defaultState, view, pos, tintIndex);
			}

			return state.getBlock() instanceof net.geforcemods.securitycraft.api.IReinforcedBlock ? reinforcedTint(0xFFFFFFFF, view, pos) : 0xFFFFFFFF;
		}, disguisableBlocks.toArray(new Block[0]));
	}



	/** Colour of a laser beam: the dyed colour of the lens in the source laser for this beam's axis, or red. */

	private static int laserFieldColor(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockAndTintGetter view, net.minecraft.core.BlockPos pos, int tintIndex) {

		if (tintIndex != 0)

			return -1;



		if (view != null && pos != null) {

			net.minecraft.core.Direction axis = net.geforcemods.securitycraft.blocks.LaserFieldBlock.getFieldDirection(state);



			if (axis != null) {

				for (net.minecraft.core.Direction dir : new net.minecraft.core.Direction[] {

						axis, axis.getOpposite()

				}) {

					for (int i = 1; i <= ConfigHandler.laserBlockRange; i++) {

						net.minecraft.core.BlockPos offsetPos = pos.relative(dir, i);



						if (view.getBlockEntity(offsetPos) instanceof net.geforcemods.securitycraft.blockentities.LaserBlockBlockEntity laser) {

							net.minecraft.world.item.ItemStack lens = laser.getLensContainer().getItem(dir.getOpposite().ordinal());



							if (lens.has(net.minecraft.core.component.DataComponents.DYED_COLOR))

								return 0xFF000000 | lens.get(net.minecraft.core.component.DataComponents.DYED_COLOR).rgb();



							return 0xFFFFFFFF;

						}



						net.minecraft.world.level.block.state.BlockState offsetState = view.getBlockState(offsetPos);



						if (offsetState.getBlock() != SCContent.LASER_FIELD && !offsetState.isAir())

							break;

					}

				}

			}

		}



		return 0xFFFFFFFF;

	}



	/** Colour of an inventory scanner field: the dyed colour of the lens in the source scanner, or default. */
	private static int inventoryScannerFieldColor(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockAndTintGetter view, net.minecraft.core.BlockPos pos, int tintIndex) {
		if (tintIndex != 0)
			return -1;

		if (view != null && pos != null && state.hasProperty(net.geforcemods.securitycraft.blocks.InventoryScannerFieldBlock.FACING)) {
			net.minecraft.core.Direction axis = state.getValue(net.geforcemods.securitycraft.blocks.InventoryScannerFieldBlock.FACING);

			for (net.minecraft.core.Direction dir : new net.minecraft.core.Direction[] {
					axis, axis.getOpposite()
			}) {
				for (int i = 1; i <= ConfigHandler.inventoryScannerRange; i++) {
					net.minecraft.core.BlockPos offsetPos = pos.relative(dir, i);

					if (view.getBlockEntity(offsetPos) instanceof net.geforcemods.securitycraft.blockentities.InventoryScannerBlockEntity scanner) {
						net.minecraft.world.item.ItemStack lens = scanner.getLensContainer().getItem(0);

						if (lens.has(net.minecraft.core.component.DataComponents.DYED_COLOR))
							return 0xFF000000 | lens.get(net.minecraft.core.component.DataComponents.DYED_COLOR).rgb();

						return 0xFFFFFFFF;
					}

					net.minecraft.world.level.block.state.BlockState offsetState = view.getBlockState(offsetPos);

					if (offsetState.getBlock() != SCContent.INVENTORY_SCANNER_FIELD && !offsetState.isAir())
						break;
				}
			}
		}

		return 0xFFFFFFFF;
	}

	/**

	 * Vanilla's sign renderers are typed to the vanilla sign block entity, so a renderer extending one cannot also

	 * declare itself a renderer of the secret sign's own block entity. Upstream never has to say so, because Forge's

	 * registration is not generic; this is the cast that costs.

	 */

	@SuppressWarnings("unchecked")

	private static <T extends net.minecraft.world.level.block.entity.BlockEntity> void registerSignRenderer(net.minecraft.world.level.block.entity.BlockEntityType<T> type, java.util.function.Function<net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context, ? extends net.minecraft.client.renderer.blockentity.BlockEntityRenderer<?>> provider) {

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(type, ctx -> (net.minecraft.client.renderer.blockentity.BlockEntityRenderer<T>) provider.apply(ctx));

	}



	@Override

	public void onInitializeClient() {

		SCClientConfig.load();

		net.geforcemods.securitycraft.misc.UpdateChecker.run();

		net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {

			java.util.function.Consumer<net.minecraft.network.chat.Component> messageSink = message -> {

				if (client.player != null)

					client.player.displayClientMessage(message, false);

			};



			net.geforcemods.securitycraft.misc.WelcomeMessage.show(messageSink);

			net.geforcemods.securitycraft.misc.UpdateChecker.notify(messageSink);

		}));

		ClientPlayNetworking.registerGlobalReceiver(OpenKeypadScreenPayload.TYPE, (payload, context) -> context.client().execute(() -> {
			net.minecraft.network.chat.Component title;

			if (context.client().level != null) {
				net.minecraft.world.level.block.entity.BlockEntity be = context.client().level.getBlockEntity(payload.pos());

				title = be instanceof net.minecraft.world.Nameable nameable ? nameable.getDisplayName() : context.client().level.getBlockState(payload.pos()).getBlock().getName();
			}
			else
				title = net.minecraft.network.chat.Component.empty();

			context.client().setScreen(payload.setup() ? new SetPasscodeScreen(payload.pos(), title) : new CheckPasscodeScreen(payload.pos(), title));

		}));

		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.OpenKeyChangerScreenPayload.TYPE, (payload, context) -> context.client().execute(() -> context.client().setScreen(new net.geforcemods.securitycraft.screen.KeyChangerScreen(payload.pos()))));

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.BLOCK_REINFORCER_MENU, net.geforcemods.securitycraft.screen.BlockReinforcerScreen::new);

		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.SyncLockedContainersPayload.TYPE, (payload, context) -> context.client().execute(() -> {
			net.geforcemods.securitycraft.misc.ClientContainerLocks.handle(payload.clearExisting(), payload.locked(), payload.unlocked());
		}));

		net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> net.geforcemods.securitycraft.misc.ClientContainerLocks.clear());

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.LASER_BLOCK_MENU, net.geforcemods.securitycraft.screen.LaserBlockScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.DISGUISE_MODULE_MENU, net.geforcemods.securitycraft.screen.DisguiseModuleScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.CUSTOMIZE_BLOCK_MENU, net.geforcemods.securitycraft.screen.CustomizeBlockScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.REINFORCED_LECTERN_MENU, net.geforcemods.securitycraft.screen.ReinforcedLecternScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.KEYPAD_FURNACE_MENU, net.geforcemods.securitycraft.screen.KeypadFurnaceScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.KEYPAD_SMOKER_MENU, net.geforcemods.securitycraft.screen.KeypadSmokerScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.KEYPAD_BLAST_FURNACE_MENU, net.geforcemods.securitycraft.screen.KeypadBlastFurnaceScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.SINGLE_LENS_MENU, net.geforcemods.securitycraft.screen.SingleLensScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.KEYCARD_READER_MENU, net.geforcemods.securitycraft.screen.KeycardReaderScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.KEYCARD_HOLDER_MENU, net.geforcemods.securitycraft.screen.KeycardHolderScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.BLOCK_CHANGE_DETECTOR_MENU, net.geforcemods.securitycraft.screen.BlockChangeDetectorScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.PROJECTOR_MENU, net.geforcemods.securitycraft.screen.ProjectorScreen::new);

		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.SECURE_TRADING_STATION_MENU, net.geforcemods.securitycraft.screen.SecureTradingStationScreen::new);
		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.TROPHY_SYSTEM_MENU, net.geforcemods.securitycraft.screen.TrophySystemScreen::new);
		net.minecraft.client.gui.screens.MenuScreens.register(SCContent.INVENTORY_SCANNER_MENU, net.geforcemods.securitycraft.screen.InventoryScannerScreen::new);

		//Without these the claymore's lens slot draws nothing and, worse, spawning a bouncing betty or an IMS bomb

		//throws because Fabric has no renderer registered for their entity types.

		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(SCContent.BOUNCING_BETTY_ENTITY, net.geforcemods.securitycraft.renderers.BouncingBettyRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(SCContent.IMS_BOMB_ENTITY, net.geforcemods.securitycraft.renderers.IMSBombRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(net.geforcemods.securitycraft.renderers.IMSBombRenderer.IMS_BOMB_LOCATION, net.geforcemods.securitycraft.models.IMSBombModel::createLayer);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(BULLET_LOCATION, net.geforcemods.securitycraft.models.BulletModel::createLayer);
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(SCContent.BULLET_ENTITY, net.geforcemods.securitycraft.renderers.BulletRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(SENTRY_LOCATION, net.geforcemods.securitycraft.models.SentryModel::createLayer);
		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(SCContent.SENTRY_ENTITY, net.geforcemods.securitycraft.renderers.SentryRenderer::new);

		//the chest's block model is empty, so both the placed block and the item are drawn by its own renderer

		//the secret signs draw their text only for the players allowed to read it

		registerSignRenderer(SCContent.SECRET_SIGN_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.SecretSignRenderer::new);

		registerSignRenderer(SCContent.SECRET_HANGING_SIGN_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.SecretHangingSignRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.KEYPAD_CHEST_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.KeypadChestRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.FRAME_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.FrameBlockEntityRenderer::new);
		//Fabric has no shader registration event in 1.21.2+, so the program is added to the list vanilla compiles on every resource reload
		net.minecraft.client.renderer.CoreShaders.getProgramsToPreload().add(net.geforcemods.securitycraft.renderers.FrameBlockEntityRenderer.FRAME_FEED_SHADER);

		net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry.INSTANCE.register(SCContent.KEYPAD_CHEST, new net.geforcemods.securitycraft.renderers.KeypadChestItemRenderer());

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.CLAYMORE_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.ClaymoreRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.RETINAL_SCANNER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.RetinalScannerRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.REINFORCED_MOVING_PISTON_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.ReinforcedPistonHeadRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(SCContent.SECURITY_CAMERA_ENTITY, net.minecraft.client.renderer.entity.NoopRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(SECURITY_CAMERA_LOCATION, net.geforcemods.securitycraft.models.SecurityCameraModel::createLayer);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.SECURITY_CAMERA_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.SecurityCameraRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry.INSTANCE.register(SCContent.SECURITY_CAMERA_ITEM, new net.geforcemods.securitycraft.renderers.SecurityCameraItemRenderer());

		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, level) -> net.geforcemods.securitycraft.util.DisguiseUpdates.update(be));
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, level) -> {
			if (be instanceof net.geforcemods.securitycraft.blockentities.ProjectorBlockEntity projector)
				putProjectorRenderDelegate(projector, projector.getProjectedState(), projector.getStackInSlot(36));
		});
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((be, level) -> {
			net.geforcemods.securitycraft.util.DisguiseUpdates.remove(be);

			removeDisguisedRenderDelegate(be);
		});
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.KEYPAD_BARREL_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.KEYPAD_BLAST_FURNACE_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.KEYPAD_DOOR_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.KEYPAD_TRAPDOOR_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.KEYPAD_FURNACE_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.KEYPAD_SMOKER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.SCANNER_DOOR_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.SCANNER_TRAPDOOR_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register((net.minecraft.world.level.block.entity.BlockEntityType<net.minecraft.world.level.block.entity.LecternBlockEntity>) (net.minecraft.world.level.block.entity.BlockEntityType<?>) SCContent.REINFORCED_LECTERN_BLOCK_ENTITY, net.minecraft.client.renderer.blockentity.LecternRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.REINFORCED_DISPENSER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.REINFORCED_DROPPER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.REINFORCED_HOPPER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.REINFORCED_OBSERVER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.KEYPAD_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.LASER_BLOCK_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.KEYCARD_READER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.USERNAME_LOGGER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.BLOCK_CHANGE_DETECTOR_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.RIFT_STABILIZER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.CAGE_TRAP_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.FLOOR_TRAP_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.PROTECTO_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.INVENTORY_SCANNER_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.DISGUISABLE_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.DisguisableBlockEntityRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.PROJECTOR_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.ProjectorRenderer::new);

		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.SECURE_TRADING_STATION_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.SecureTradingStationRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(SCContent.TROPHY_SYSTEM_BLOCK_ENTITY, net.geforcemods.securitycraft.renderers.TrophySystemRenderer::new);
		net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry.getInstance().register(SCContent.FLOOR_TRAP_CLOUD, net.geforcemods.securitycraft.particle.FloorTrapCloudParticle.Provider::new);

		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.UpdateLaserColorsPayload.TYPE, (payload, context) -> context.client().execute(() -> {

			for (net.minecraft.core.BlockPos pos : payload.positions())

				context.client().levelRenderer.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());

		}));

		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.RefreshDisguisableModelPayload.TYPE, (payload, context) -> context.client().execute(() -> {

			Minecraft mc = context.client();

			if (mc.level != null)

				mc.levelRenderer.setBlocksDirty(payload.pos().getX(), payload.pos().getY(), payload.pos().getZ(), payload.pos().getX(), payload.pos().getY(), payload.pos().getZ());

		}));

		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.InteractWithFramePayload.TYPE, (payload, context) -> context.client().execute(() -> {
			Minecraft mc = context.client();

			if (mc.level != null && mc.level.getBlockEntity(payload.pos()) instanceof net.geforcemods.securitycraft.blockentities.FrameBlockEntity be) {
				if (!be.redstoneSignalDisabled() && !be.hasClientInteracted() && be.getCurrentCamera() != null)
					be.setCameraOnClientAndUpdate(be.getCurrentCamera());
				else
					mc.setScreen(new net.geforcemods.securitycraft.screen.FrameScreen(!payload.owner(), be));
			}
		}));

		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.SetCameraViewPayload.TYPE, (payload, context) -> context.client().execute(() -> {

			Minecraft mc = context.client();

			if (mc.level == null)
				return;

			net.minecraft.world.entity.Entity entity = mc.level.getEntity(payload.id());
			boolean isMountingCamera = entity instanceof net.geforcemods.securitycraft.entity.camera.SecurityCamera;

			if (isMountingCamera || entity instanceof net.minecraft.world.entity.player.Player) {
				mc.setCameraEntity(entity);

				if (isMountingCamera) {
					net.geforcemods.securitycraft.entity.camera.CameraController.setCameraMountedTimestamp();
					net.geforcemods.securitycraft.entity.camera.CameraController.previousCameraType = mc.options.getCameraType();
					mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
					mc.gui.setOverlayMessage(net.geforcemods.securitycraft.util.Utils.localize("mount.onboard", mc.options.keyShift.getTranslatedKeyMessage()), false);
					resetCameraInfoMessageTime();
				}
				else {
					if (net.geforcemods.securitycraft.entity.camera.CameraController.previousCameraType != null)
						mc.options.setCameraType(net.geforcemods.securitycraft.entity.camera.CameraController.previousCameraType);

					net.geforcemods.securitycraft.entity.camera.CameraController.resetOverlaysAfterDismount = true;
				}

				mc.levelRenderer.allChanged();
			}

		}));

		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.ToggleAlarmSoundPayload.TYPE, (payload, context) -> context.client().execute(() -> {
			Minecraft mc = context.client();
			if (mc.level != null)
				payload.handle(mc.level);
		}));
		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.OpenAlarmScreenPayload.TYPE, (payload, context) -> context.client().execute(() -> {
			Minecraft mc = context.client();
			if (mc.level != null && mc.level.getBlockEntity(payload.pos()) instanceof net.geforcemods.securitycraft.blockentities.AlarmBlockEntity be)
				mc.setScreen(new net.geforcemods.securitycraft.screen.AlarmScreen(be, be.getSound().location()));
		}));
		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.OpenUsernameLoggerScreenPayload.TYPE, (payload, context) -> context.client().execute(() -> {
			Minecraft mc = context.client();
			if (mc.level != null && mc.level.getBlockEntity(payload.pos()) instanceof net.geforcemods.securitycraft.blockentities.UsernameLoggerBlockEntity be)
				mc.setScreen(new net.geforcemods.securitycraft.screen.UsernameLoggerScreen(be));
		}));
		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.OpenRiftStabilizerScreenPayload.TYPE, (payload, context) -> context.client().execute(() -> {
			Minecraft mc = context.client();
			if (mc.level != null && mc.level.getBlockEntity(payload.pos()) instanceof net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity be)
				mc.setScreen(new net.geforcemods.securitycraft.screen.RiftStabilizerScreen(be));
		}));
		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.OpenSRATScreenPayload.TYPE, (payload, context) -> context.client().execute(() -> {
			Minecraft mc = context.client();

			if (mc.player != null) {
				net.minecraft.world.item.ItemStack stack = net.geforcemods.securitycraft.util.PlayerUtils.getItemStackFromAnyHand(mc.player, SCContent.REMOTE_ACCESS_SENTRY);

				if (!stack.isEmpty())
					mc.setScreen(new net.geforcemods.securitycraft.screen.SentryRemoteAccessToolScreen(stack));
			}
		}));
		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.SetTrophySystemTargetPayload.TYPE, (payload, context) -> context.client().execute(() -> {
			Minecraft mc = context.client();

			if (mc.level != null && mc.level.getBlockEntity(payload.pos()) instanceof net.geforcemods.securitycraft.blockentities.TrophySystemBlockEntity be) {
				net.minecraft.world.entity.Entity entity = mc.level.getEntity(payload.targetID());

				be.setTarget(entity instanceof net.minecraft.world.entity.projectile.Projectile projectile ? projectile : null);
			}
		}));

		ClientPlayNetworking.registerGlobalReceiver(net.geforcemods.securitycraft.network.UpdateLoggerPayload.TYPE, (payload, context) -> context.client().execute(() -> {

			Minecraft mc = context.client();

			if (mc.level != null && mc.level.getBlockEntity(payload.pos()) instanceof net.geforcemods.securitycraft.blockentities.UsernameLoggerBlockEntity be)

			{
				java.util.UUID uuid = null;
				try {
					uuid = java.util.UUID.fromString(payload.uuid());
				}
				catch (IllegalArgumentException ignored) {}
				be.getEntries()[payload.index()] = new net.geforcemods.securitycraft.blockentities.UsernameLoggerBlockEntity.UsernameLoggerEntry(payload.player(), uuid, payload.timestamp());
			}

		}));



		//the iron trapdoor has its own artwork, so upstream marks it hasReinforcedTint = false and leaves it untinted

		java.util.List<Block> tinted = new java.util.ArrayList<>(SCContent.REINFORCED_BLOCKS);



		tinted.remove(SCContent.REINFORCED_BY_NAME.get("reinforced_iron_trapdoor"));

		//the grass block gets its own providers below so the grass overlay stays biome-green

		tinted.remove(SCContent.REINFORCED_BY_NAME.get("reinforced_grass_block"));



		//the crystal quartz blocks reuse vanilla's quartz textures, so their colour comes from the tint alone
		java.util.List<Block> crystalQuartz = SCContent.REINFORCED_BY_NAME.entrySet().stream().filter(entry -> entry.getKey().contains("crystal_quartz")).map(java.util.Map.Entry::getValue).toList();

		tinted.removeAll(crystalQuartz);
		registerReinforcedTint(0xFFFFFFFF, tinted.toArray(new Block[0]));
		registerReinforcedTint(CRYSTAL_QUARTZ_TINT, crystalQuartz.toArray(new Block[0]));
		registerReinforcedTint(0xFFFFFFFF, SCContent.HORIZONTAL_REINFORCED_IRON_BARS, SCContent.REINFORCED_LAVA_CAULDRON, SCContent.REINFORCED_POWDER_SNOW_CAULDRON, SCContent.REINFORCED_PISTON_HEAD);
		//reinforced water cauldron: the water (tintindex 1) has the biome's colour
		ColorProviderRegistry.BLOCK.register((state, view, pos, tintIndex) -> {
			if (tintIndex == 1)
				return view != null && pos != null ? net.minecraft.client.renderer.BiomeColors.getAverageWaterColor(view, pos) : -1;

			return reinforcedTint(0xFFFFFFFF, view, pos);
		}, SCContent.REINFORCED_WATER_CAULDRON);

		//reinforced grass block: tint the grass overlay (tintindex 1) with the biome grass colour x the reinforced tint
		ColorProviderRegistry.BLOCK.register((state, view, pos, tintIndex) -> {
			if (tintIndex == 1 && !state.getValue(net.minecraft.world.level.block.SnowyDirtBlock.SNOWY)) {
				int grass = view != null && pos != null ? net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(view, pos) : net.minecraft.world.level.GrassColor.get(0.5D, 1.0D);

				return reinforcedTint(0xFF000000 | grass, view, pos);
			}

			return reinforcedTint(0xFFFFFFFF, view, pos);
		}, SCContent.REINFORCED_BY_NAME.get("reinforced_grass_block"));
		registerDisguisableBlockColor();

		// Glass panes use a flat (item/generated) icon; the grey tint on a translucent texture makes it near-invisible, so skip it for their items.

		java.util.List<Block> itemTinted = new java.util.ArrayList<>(tinted);

		itemTinted.removeAll(SCContent.GLASS_PANE_BLOCKS);

		ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? mixWithReinforcedTintIfEnabled(0xFFFFFFFF, null) : -1, itemTinted.toArray(new Block[0]));
		ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? mixWithReinforcedTintIfEnabled(CRYSTAL_QUARTZ_TINT, null) : -1, crystalQuartz.toArray(new Block[0]));

		Block[] plainCrystalQuartz = {
				SCContent.CRYSTAL_QUARTZ, SCContent.SMOOTH_CRYSTAL_QUARTZ, SCContent.CHISELED_CRYSTAL_QUARTZ, SCContent.CRYSTAL_QUARTZ_BRICKS, SCContent.CRYSTAL_QUARTZ_PILLAR, SCContent.CRYSTAL_QUARTZ_STAIRS, SCContent.CRYSTAL_QUARTZ_SLAB, SCContent.SMOOTH_CRYSTAL_QUARTZ_STAIRS, SCContent.SMOOTH_CRYSTAL_QUARTZ_SLAB
		};

		ColorProviderRegistry.BLOCK.register((state, view, pos, tintIndex) -> tintIndex == 0 ? CRYSTAL_QUARTZ_TINT : -1, plainCrystalQuartz);
		ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex == 0 ? CRYSTAL_QUARTZ_TINT : -1, plainCrystalQuartz);

		//reinforced grass block item: same grass-overlay tint, using the default grass colour

		ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {

			if (tintIndex == 1)

				return mixWithReinforcedTintIfEnabled(0xFF000000 | net.minecraft.world.level.GrassColor.get(0.5D, 1.0D), null);

			return tintIndex == 0 ? mixWithReinforcedTintIfEnabled(0xFFFFFFFF, null) : -1;

		}, SCContent.REINFORCED_BY_NAME.get("reinforced_grass_block"));

		for (Block glass : SCContent.GLASS_BLOCKS)

			BlockRenderLayerMap.INSTANCE.putBlock(glass, RenderType.translucent());
		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.REINFORCED_BY_NAME.get("reinforced_glass"), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.REINFORCED_BY_NAME.get("reinforced_glass_pane"), RenderType.cutoutMipped());



		for (Block cutout : SCContent.CUTOUT_BLOCKS)

			BlockRenderLayerMap.INSTANCE.putBlock(cutout, RenderType.cutout());

		//the original's models ask for these layers with NeoForge's render_type, which Fabric ignores
		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.PROTECTO, RenderType.cutout());
		for (String name : new String[] {"reinforced_copper_grate", "reinforced_exposed_copper_grate", "reinforced_weathered_copper_grate", "reinforced_oxidized_copper_grate"})
			BlockRenderLayerMap.INSTANCE.putBlock(SCContent.REINFORCED_BY_NAME.get(name), RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.HORIZONTAL_REINFORCED_IRON_BARS, RenderType.cutoutMipped());
		for (String name : new String[] {"reinforced_iron_bars", "reinforced_grass_block", "reinforced_chain", "reinforced_hopper", "reinforced_podzol", "reinforced_mycelium"})
			BlockRenderLayerMap.INSTANCE.putBlock(SCContent.REINFORCED_BY_NAME.get(name), RenderType.cutoutMipped());
		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.REINFORCED_BY_NAME.get("reinforced_ice"), RenderType.translucent());



		//the door model carries NeoForge's "render_type": "cutout" field, which Fabric ignores, so its window

		//pane would render solid black instead of see-through

		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.REINFORCED_DOOR, RenderType.cutout());

		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.SECURITY_CAMERA, RenderType.cutout());

		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.ALARM, RenderType.cutout());

		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.MOTION_ACTIVATED_LIGHT, RenderType.cutout());

		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.PROJECTOR, RenderType.cutout());

		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.SECURE_TRADING_STATION, RenderType.cutout());

		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.TRACK_MINE, RenderType.cutout());



		// Disguise: wrap the laser + keypad block models so they can render as the disguised block (from the disguise module).

		net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin.register(pluginContext -> pluginContext.modifyModelAfterBake().register((model, context) -> {

			net.minecraft.client.resources.model.ModelResourceLocation id = context.topLevelId();



			java.util.Set<String> disguisableModelPaths = java.util.Set.of("laser_block", "keypad", "keycard_reader", "retinal_scanner", "username_logger", "block_change_detector", "projector", "secure_trading_station", "security_camera", "keypad_furnace", "keypad_blast_furnace", "keypad_smoker", "reinforced_dispenser", "reinforced_dropper", "reinforced_hopper", "reinforced_observer", "keypad_door", "keypad_trapdoor", "scanner_trapdoor", "scanner_door", "keypad_barrel", "keypad_chest", "rift_stabilizer", "sentry_disguise", "trophy_system", "cage_trap", "floor_trap", "protecto", "inventory_scanner");

			if (id != null && "securitycraft".equals(id.id().getNamespace()) && disguisableModelPaths.contains(id.id().getPath()) && !"inventory".equals(id.variant()))

				return new net.geforcemods.securitycraft.models.DisguisableBakedModel(model);



			return model;

		}));



		// Laser beam: translucent animated texture, tinted at tintindex 0 by the lens colour (red default).

		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.LASER_FIELD, RenderType.translucent());
		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.FLOOR_TRAP, RenderType.translucent());

		ColorProviderRegistry.BLOCK.register(SecurityCraftClient::laserFieldColor, SCContent.LASER_FIELD);
		BlockRenderLayerMap.INSTANCE.putBlock(SCContent.INVENTORY_SCANNER_FIELD, RenderType.translucent());
		ColorProviderRegistry.BLOCK.register(SecurityCraftClient::inventoryScannerFieldColor, SCContent.INVENTORY_SCANNER_FIELD);



		//the fake liquids have no textures of their own: they borrow water's and lava's, which is what makes them

		//indistinguishable from the real thing until something walks into them

		net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry.INSTANCE.register(SCContent.FAKE_WATER, SCContent.FLOWING_FAKE_WATER, new net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler(net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler.WATER_STILL, net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler.WATER_FLOWING, net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler.WATER_OVERLAY, 0xFF3F76E4) {
			@Override
			public int getFluidColor(net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.FluidState state) {
				return level != null && pos != null ? 0xFF000000 | net.minecraft.client.renderer.BiomeColors.getAverageWaterColor(level, pos) : 0xFF3F76E4;
			}
		});

		net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry.INSTANCE.register(SCContent.FAKE_LAVA, SCContent.FLOWING_FAKE_LAVA, new net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler(net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/lava_still"), net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/lava_flow")));

		BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(), SCContent.FAKE_WATER, SCContent.FLOWING_FAKE_WATER);



		// Lens item: tinted by its dyed colour (uncolored lens stays untinted).

		ColorProviderRegistry.ITEM.register((stack, tintIndex) -> tintIndex > 0 ? -1 : net.minecraft.world.item.component.DyedItemColor.getOrDefault(stack, 0xFFFFFFFF), SCContent.LENS);



		net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(context -> {

			Minecraft mc = Minecraft.getInstance();

			net.minecraft.client.multiplayer.ClientLevel level = mc.level;



			if (level == null || mc.player == null)

				return;



			com.mojang.blaze3d.vertex.PoseStack pose = context.matrixStack();

			net.minecraft.world.phys.Vec3 camPos = context.camera().getPosition();



			for (net.minecraft.core.BlockPos bcdPos : net.geforcemods.securitycraft.misc.BlockEntityTracker.BLOCK_CHANGE_DETECTOR.getTrackedBlockEntities(level)) {

				net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(bcdPos);



				if (be instanceof net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity bcd && bcd.isShowingHighlights() && bcd.isOwnedBy(mc.player)) {

				int packedColor = bcd.getColor();

				float r = net.minecraft.util.ARGB.red(packedColor) / 255.0F;

				float g = net.minecraft.util.ARGB.green(packedColor) / 255.0F;

				float b = net.minecraft.util.ARGB.blue(packedColor) / 255.0F;

				com.mojang.blaze3d.vertex.VertexConsumer consumer = context.consumers() != null ? context.consumers().getBuffer(RenderType.lines()) : mc.renderBuffers().bufferSource().getBuffer(RenderType.lines());



				for (net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity.ChangeEntry changeEntry : bcd.getFilteredEntries()) {

					net.minecraft.core.BlockPos pos = changeEntry.pos();



					pose.pushPose();

					pose.translate(pos.getX() - camPos.x, pos.getY() - camPos.y, pos.getZ() - camPos.z);

					net.minecraft.client.renderer.ShapeRenderer.renderLineBox(pose, consumer, 0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D, r, g, b, 1.0F);

					pose.popPose();

				}

			}

		}



			mc.renderBuffers().bufferSource().endBatch();

		});



		net.geforcemods.securitycraft.items.properties.BlockLinked cameraProperty = new net.geforcemods.securitycraft.items.properties.BlockLinked(SCContent.BOUND_CAMERAS, net.geforcemods.securitycraft.items.properties.HitCheck.SECURITY_CAMERA);

		net.minecraft.client.renderer.item.ItemProperties.register(SCContent.CAMERA_MONITOR, SCContent.id("linking_state"), cameraProperty::get);
		net.minecraft.client.renderer.item.ItemProperties.register(SCContent.REMOTE_ACCESS_SENTRY, SCContent.id("linking_state"), net.geforcemods.securitycraft.items.properties.SentryLinked::get);



		net.geforcemods.securitycraft.items.properties.BlockLinked mineProperty = new net.geforcemods.securitycraft.items.properties.BlockLinked(SCContent.BOUND_MINES, net.geforcemods.securitycraft.items.properties.HitCheck.EXPLOSIVE_BLOCK);
		net.geforcemods.securitycraft.items.properties.CodebreakerState codebreakerProperty = new net.geforcemods.securitycraft.items.properties.CodebreakerState(net.geforcemods.securitycraft.items.properties.HitCheck.CODEBREAKABLE);

		net.minecraft.client.renderer.item.ItemProperties.register(SCContent.KEYCARD_HOLDER, SCContent.id("keycard_count"), (stack, level, entity, id) -> net.geforcemods.securitycraft.items.KeycardHolderItem.getCardCount(stack) / (float) net.geforcemods.securitycraft.items.KeycardHolderItem.SLOTS);

		net.minecraft.client.renderer.item.ItemProperties.register(SCContent.LENS, SCContent.id("colored"), (stack, level, entity, id) -> stack.has(net.minecraft.core.component.DataComponents.DYED_COLOR) ? 1.0F : 0.0F);

		net.minecraft.client.renderer.item.ItemProperties.register(SCContent.MINE_REMOTE_ACCESS_TOOL, SCContent.id("linking_state"), mineProperty::get);

		net.minecraft.client.renderer.item.ItemProperties.register(SCContent.CODEBREAKER, SCContent.id("codebreaker_state"), codebreakerProperty::get);

		net.geforcemods.securitycraft.misc.KeyBindings.init();

		net.geforcemods.securitycraft.entity.camera.CameraController.register();



		net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((guiGraphics, deltaTracker) -> {

			if (isPlayerMountedOnCamera())

				cameraOverlay(guiGraphics, deltaTracker);

		});



		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {

			if (cameraInfoMessageTime >= 0)

				cameraInfoMessageTime--;

			//screens that depend on a block or item close once that is gone or out of reach
			if (client.screen instanceof net.geforcemods.securitycraft.misc.StillValid screen && !screen.stillValid(client.player))
				client.setScreen(null);

			net.geforcemods.securitycraft.entity.camera.FrameFeedHandler.onClientTickPost();

		});



		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> {

			net.geforcemods.securitycraft.entity.camera.CameraViewAreaExtension.onChunkUnload(chunk.getPos().x, chunk.getPos().z);

		});

		net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {

			net.geforcemods.securitycraft.entity.camera.FrameFeedHandler.removeAllFeeds();

			net.geforcemods.securitycraft.entity.camera.CameraClientChunkCacheExtension.clear();

			net.geforcemods.securitycraft.entity.camera.CameraViewAreaExtension.clear();

		});

	}

}

