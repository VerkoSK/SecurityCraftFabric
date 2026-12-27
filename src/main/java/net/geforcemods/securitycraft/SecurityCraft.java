package net.geforcemods.securitycraft;

import net.geforcemods.securitycraft.util.DisguiseUpdates;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import java.util.List;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.FilteringStorage;
import net.fabricmc.loader.api.FabricLoader;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.blockentities.KeypadChestBlockEntity;
import net.geforcemods.securitycraft.commands.SCCommand;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.network.NetworkHandler;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Common entrypoint. Registers content, networking and the command on both client and server. */
public class SecurityCraft implements ModInitializer {
	public static final String MODID = "securitycraft";
	public static final String PORT_AUTHOR = "VerkoSK";
	public static final String PORT_REPO = "https://github.com/VerkoSK/SecurityCraftFabric";
	public static final String VERSION = FabricLoader.getInstance().getModContainer(MODID).map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("0.8");
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
	public static final net.minecraft.util.RandomSource RANDOM = net.minecraft.util.RandomSource.create();
	/** The currently running server, or null when none is running. Fabric replacement for NeoForge's {@code ServerLifecycleHooks.getCurrentServer()}. */
	public static MinecraftServer SERVER;

	public static String getVersion() {
		return "v" + VERSION;
	}

	public static ResourceLocation resLoc(String name) {
		return ResourceLocation.fromNamespaceAndPath(MODID, name);
	}

	public static ResourceLocation mcResLoc(String name) {
		return ResourceLocation.withDefaultNamespace(name);
	}

	public static final net.minecraft.world.level.GameRules.Key<net.minecraft.world.level.GameRules.BooleanValue> RULE_FAKE_WATER_SOURCE_CONVERSION = net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry.register("fakeWaterSourceConversion", net.minecraft.world.level.GameRules.Category.UPDATES, net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory.createBooleanRule(true));
	public static final net.minecraft.world.level.GameRules.Key<net.minecraft.world.level.GameRules.BooleanValue> RULE_FAKE_LAVA_SOURCE_CONVERSION = net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry.register("fakeLavaSourceConversion", net.minecraft.world.level.GameRules.Category.UPDATES, net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory.createBooleanRule(false));

	@Override
	public void onInitialize() {
		ConfigHandler.load();
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.START_SERVER_TICK.register(server -> net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity.resetForceLoadingCounter());
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.START_SERVER_TICK.register(net.geforcemods.securitycraft.commands.OwnerCommand::resendTints);
		//a player who leaves a level (disconnect, dimension change, respawn) stops viewing cameras and frame feeds
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
			if (entity instanceof net.minecraft.server.level.ServerPlayer player)
				onPlayerLeaveLevel(player, level);
		});
		registerVanillaCreativeTabEntries();
		//frame feed links are per player and keep the camera's chunks loaded, so they must not outlive the player's session
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			net.minecraft.server.level.ServerPlayer player = handler.getPlayer();

			for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
				for (net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity camera : net.geforcemods.securitycraft.misc.BlockEntityTracker.FRAME_VIEWED_SECURITY_CAMERAS.getBlockEntitiesWithCondition(level, be -> be.hasPlayerFrameLink(player))) {
					camera.unlinkFrameForPlayer(player.getUUID(), null);
				}
			}
		});
		SCContent.init();
		net.geforcemods.securitycraft.util.CameraChunkTickets.init();
		net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCauldronBlock.IReinforcedCauldronInteraction.bootStrap();
		for (String oxidation : new String[] {"", "exposed_", "weathered_", "oxidized_"}) {
			net.minecraft.world.level.block.Block reinforcedLightningRod = SCContent.REINFORCED_BY_NAME.get("reinforced_" + oxidation + "lightning_rod");

			net.geforcemods.securitycraft.mixin.PoiTypesAccessor.securitycraft$registerBlockStates(net.minecraft.core.registries.BuiltInRegistries.POINT_OF_INTEREST_TYPE.getOrThrow(net.minecraft.world.entity.ai.village.poi.PoiTypes.LIGHTNING_ROD), java.util.Set.copyOf(reinforcedLightningRod.getStateDefinition().getPossibleStates()));
		}

		net.fabricmc.fabric.api.registry.FuelRegistryEvents.EXCLUSIONS.register((builder, context) -> builder.remove(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, SCContent.id("reinforced/wool_carpets"))));
		registerItemStorages();
		net.geforcemods.securitycraft.api.SecurityCraftAPI.registerExtractionBlock(new net.geforcemods.securitycraft.blocks.reinforced.ReinforcedHopperBlock.ExtractionBlock());
		net.geforcemods.securitycraft.api.SecurityCraftAPI.registerExtractionBlock(new net.geforcemods.securitycraft.blocks.mines.IMSBlock.ExtractionBlock());
		net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(SCContent.SENTRY_ENTITY, net.minecraft.world.entity.Mob.createMobAttributes());
		NetworkHandler.registerPayloads();
		NetworkHandler.registerServerReceivers();
		net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry.registerArgumentType(SCContent.id("single_game_profile"), net.geforcemods.securitycraft.commands.SingleGameProfileArgument.class, net.minecraft.commands.synchronization.SingletonArgumentInfo.contextFree(net.geforcemods.securitycraft.commands.SingleGameProfileArgument::singleGameProfile));
		registerLowercasedEnumArgumentType();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> SCCommand.register(dispatcher));
		//disguised blocks and block mines give the disguise item when picked by non-owner survival players
		net.fabricmc.fabric.api.event.player.PlayerPickItemEvents.BLOCK.register((player, pos, state, requestIncludeData) -> {
			net.minecraft.world.level.block.Block block = state.getBlock();

			if (block instanceof net.geforcemods.securitycraft.api.IDisguisable disguisable) {
				if (net.geforcemods.securitycraft.api.IDisguisable.shouldPickBlockDisguise(player.level(), net.geforcemods.securitycraft.api.IDisguisable.getDisguisePos(state, pos), player))
					return disguisable.getDisguisedStack(player.level(), pos);

				return null;
			}

			if (block instanceof net.geforcemods.securitycraft.api.IBlockMine mine) {
				if (net.geforcemods.securitycraft.api.IDisguisable.shouldPickBlockDisguise(player.level(), pos, player))
					return new net.minecraft.world.item.ItemStack(mine.getBlockDisguisedAs());

				return new net.minecraft.world.item.ItemStack(block);
			}

			return null;
		});
		//a player viewing a camera cannot use items
		net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((player, level, hand) -> {
			net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);

			if (net.geforcemods.securitycraft.util.PlayerUtils.isPlayerMountedOnCamera(player) && stack.getItem() != SCContent.CAMERA_MONITOR)
				return net.minecraft.world.InteractionResult.FAIL;

			return net.minecraft.world.InteractionResult.PASS;
		});
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (net.geforcemods.securitycraft.util.PlayerUtils.isPlayerMountedOnCamera(player))
				return net.minecraft.world.InteractionResult.FAIL;

			if (player.isSpectator())
				return net.minecraft.world.InteractionResult.PASS;

			net.minecraft.core.BlockPos pos = hitResult.getBlockPos();
			net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);

			if (be instanceof net.geforcemods.securitycraft.api.IOwnable ownable) {
				net.geforcemods.securitycraft.api.Owner owner = ownable.getOwner();

				if (!owner.isValidated()) {
					net.minecraft.world.level.block.Block block = level.getBlockState(pos).getBlock();

					if (ownable.isOwnedBy(player)) {
						owner.setValidated(true);
						ownable.onValidate();
						be.setChanged();
						if (!level.isClientSide())
							level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
						net.geforcemods.securitycraft.util.PlayerUtils.sendMessageToPlayer(player, net.geforcemods.securitycraft.util.Utils.localize(block.getDescriptionId()), net.minecraft.network.chat.Component.translatable("messages.securitycraft:ownable.validate"), net.minecraft.ChatFormatting.GREEN);
					}
					else
						net.geforcemods.securitycraft.util.PlayerUtils.sendMessageToPlayer(player, net.geforcemods.securitycraft.util.Utils.localize(block.getDescriptionId()), net.minecraft.network.chat.Component.translatable("messages.securitycraft:ownable.ownerNotValidated"), net.minecraft.ChatFormatting.RED);

					return net.minecraft.world.InteractionResult.SUCCESS;
				}
			}

			//right-clicking a shut down block with redstone dust reactivates it
			if (!level.isClientSide() && player.getItemInHand(hand).is(net.minecraft.world.item.Items.REDSTONE) && be instanceof net.geforcemods.securitycraft.api.IEMPAffected empAffected && empAffected.isShutDown()) {
				empAffected.reactivate();

				if (!player.isCreative())
					player.getItemInHand(hand).shrink(1);

				player.swing(hand);
				return net.minecraft.world.InteractionResult.SUCCESS;
			}

			return net.minecraft.world.InteractionResult.PASS;
		});
		net.geforcemods.securitycraft.items.MineRemoteAccessToolItem.registerBindingCallback();
		net.geforcemods.securitycraft.items.UniversalOwnerChangerItem.registerUseCallback();
		net.geforcemods.securitycraft.items.UniversalBlockRemoverItem.registerUseCallback();
		net.geforcemods.securitycraft.items.BlockReinforcerItem.registerAttackCallback();
		net.geforcemods.securitycraft.items.BlockReinforcerItem.registerEnchantmentRestriction();
		net.geforcemods.securitycraft.items.UniversalKeyChangerItem.registerUseCallback();
		net.geforcemods.securitycraft.items.CodebreakerItem.registerUseCallback();
		net.geforcemods.securitycraft.misc.ContainerLockEnforcement.register();
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel) handler.player.level();
			net.geforcemods.securitycraft.misc.ContainerLockData data = net.geforcemods.securitycraft.misc.ContainerLockData.get(level);
			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(handler.player, new net.geforcemods.securitycraft.network.SyncLockedContainersPayload(true, data.getAllLockedPositions(), java.util.List.of()));
		});
		net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
			net.geforcemods.securitycraft.misc.ContainerLockData data = net.geforcemods.securitycraft.misc.ContainerLockData.get(destination);
			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new net.geforcemods.securitycraft.network.SyncLockedContainersPayload(true, data.getAllLockedPositions(), java.util.List.of()));
		});
		net.geforcemods.securitycraft.items.UniversalBlockModifierItem.registerUseCallback();
		net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (player.isSpectator())
				return net.minecraft.world.InteractionResult.PASS;

			java.util.List<net.geforcemods.securitycraft.entity.sentry.Sentry> sentries = level.getEntitiesOfClass(net.geforcemods.securitycraft.entity.sentry.Sentry.class, new net.minecraft.world.phys.AABB(hitResult.getBlockPos()));

			if (!sentries.isEmpty() && sentries.get(0).mobInteract(player, hand) == net.minecraft.world.InteractionResult.SUCCESS)
				return net.minecraft.world.InteractionResult.SUCCESS;

			return net.minecraft.world.InteractionResult.PASS;
		});
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
			if (player.isCreative() && !level.getEntitiesOfClass(net.geforcemods.securitycraft.entity.sentry.Sentry.class, new net.minecraft.world.phys.AABB(pos)).isEmpty())
				return false;

			//the block is still in place here, so paired blocks can tell whether their other half keeps the modules
			if (blockEntity instanceof net.geforcemods.securitycraft.api.IModuleInventory inv && inv.shouldDropModules()) {
				java.util.List<net.minecraft.world.item.ItemStack> modules = java.util.List.copyOf(inv.getInventory());

				//drop before notifying: paired blocks take the module out of both halves when notified
				inv.dropAllModules();

				for (net.minecraft.world.item.ItemStack stack : modules) {
					if (stack.getItem() instanceof net.geforcemods.securitycraft.items.ModuleItem module) {
						inv.onModuleRemoved(stack, module.getModuleType(), false);

						if (inv instanceof net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity) {
							net.minecraft.world.level.block.state.BlockState camState = level.getBlockState(pos);

							level.updateNeighborsAt(pos.relative(camState.getValue(net.geforcemods.securitycraft.blocks.SecurityCameraBlock.FACING), -1), camState.getBlock());
						}
					}
				}
			}

			return true;
		});
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, damageSource, amount) -> {
			if (entity instanceof net.minecraft.server.level.ServerPlayer player) {
				net.minecraft.server.level.ServerLevel level = player.level();

				if (!player.isCreative() && damageSource.equals(level.damageSources().inWall()) && !player.isInvulnerableTo(level, damageSource) && BlockUtils.isInsideUnownedReinforcedBlocks(level, player, player.getEyePosition(), player.getBbWidth())) {
					int reinforcedSuffocationDamage = ConfigHandler.reinforcedSuffocationDamage;

					if (reinforcedSuffocationDamage != -1) {
						player.hurtServer(level, net.geforcemods.securitycraft.misc.CustomDamageSources.inReinforcedWall(level.registryAccess()), reinforcedSuffocationDamage);
						return false;
					}
				}
			}

			return true;
		});
		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!level.isClientSide())
				net.geforcemods.securitycraft.misc.BlockEntityTracker.BLOCK_CHANGE_DETECTOR.getBlockEntitiesInRange(level, pos).forEach(detector -> detector.log(player, net.geforcemods.securitycraft.blockentities.BlockChangeDetectorBlockEntity.DetectionMode.BREAK, pos, state));
		});
		ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((be, level) -> DisguiseUpdates.update(be));
		ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((be, level) -> DisguiseUpdates.remove(be));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> SERVER = server);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> SERVER = null);
		//1.21.2+ only syncs unlocked recipes to the client, and the manual's recipe grid reads the client recipe book,
		//so unlock every SecurityCraft recipe on join - the manual would otherwise show empty grids on every page
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			java.util.List<net.minecraft.world.item.crafting.RecipeHolder<?>> scRecipes = server.getRecipeManager().getRecipes().stream().filter(recipe -> recipe.id().location().getNamespace().equals(MODID)).toList();

			if (!scRecipes.isEmpty())
				handler.player.awardRecipes(scRecipes);
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> net.geforcemods.securitycraft.misc.BlockEntityTracker.FRAME_VIEWED_SECURITY_CAMERAS.clear());
		LOGGER.info("==================================================================");
		LOGGER.info(" SecurityCraft (Fabric port by {}) v{} initialized", PORT_AUTHOR, VERSION);
		LOGGER.info(" Repository: {}", PORT_REPO);
		LOGGER.info(" Original Forge mod by Geforce, bl4ckscor3, Redstone_Dubstep, ChainmailPickaxe");
		LOGGER.info("==================================================================");
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void onPlayerLeaveLevel(net.minecraft.server.level.ServerPlayer player, net.minecraft.server.level.ServerLevel level) {
		if (player.getCamera() instanceof net.geforcemods.securitycraft.entity.camera.SecurityCamera cam) {
			if (player.getEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION) instanceof net.geforcemods.securitycraft.entity.camera.CameraNightVisionEffectInstance)
				player.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);

			//discarding the camera also makes its block stop counting this viewer
			cam.discard();
		}

		for (net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity viewedCamera : net.geforcemods.securitycraft.misc.BlockEntityTracker.FRAME_VIEWED_SECURITY_CAMERAS.getBlockEntitiesWithCondition(level, be -> be.getCameraFeedChunks(player) != null || be.hasPlayerFrameLink(player))) {
			viewedCamera.unlinkFrameForPlayer(player.getUUID(), null);
			viewedCamera.clearCameraFeedChunks(player);
		}
	}

	private static void registerVanillaCreativeTabEntries() {
		net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.world.item.CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> {
			insertAfter(entries, net.minecraft.world.item.Items.LEVER, "reinforced_lever");
			insertAfter(entries, net.minecraft.world.item.Items.STONE_BUTTON, "reinforced_oak_button");
			insertAfter(entries, item("reinforced_oak_button"), "reinforced_stone_button");
			insertAfter(entries, item("reinforced_stone_button"), "panic_button");
			insertAfter(entries, net.minecraft.world.item.Items.STONE_PRESSURE_PLATE, "reinforced_oak_pressure_plate");
			insertAfter(entries, item("reinforced_oak_pressure_plate"), "reinforced_stone_pressure_plate");
			insertAfter(entries, net.minecraft.world.item.Items.STICKY_PISTON, "reinforced_piston");
			insertAfter(entries, item("reinforced_piston"), "reinforced_sticky_piston");
			insertAfter(entries, net.minecraft.world.item.Items.DROPPER, "reinforced_dispenser");
			insertAfter(entries, item("reinforced_dispenser"), "reinforced_dropper");
			insertAfter(entries, net.minecraft.world.item.Items.HOPPER, "reinforced_hopper");
			insertAfter(entries, net.minecraft.world.item.Items.LECTERN, "reinforced_lectern");
		});
		net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.world.item.CreativeModeTabs.COLORED_BLOCKS).register(entries -> {
			String[] colors = {
					"white", "light_gray", "gray", "black", "brown", "red", "orange", "yellow", "lime", "green", "cyan", "light_blue", "blue", "purple", "magenta", "pink"
			};

			for (String type : new String[] {
					"wool", "carpet", "terracotta", "concrete", "glazed_terracotta", "stained_glass", "stained_glass_pane"
			}) {
				if (type.equals("terracotta"))
					entries.accept(item("reinforced_hardened_clay"));
				else if (type.equals("stained_glass")) {
					entries.accept(item("reinforced_glass"));
					entries.accept(item("reinforced_tinted_glass"));
				}
				else if (type.equals("stained_glass_pane"))
					entries.accept(item("reinforced_glass_pane"));

				for (String color : colors) {
					entries.accept(item("reinforced_" + color + "_" + type));
				}
			}
		});
		net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.world.item.CreativeModeTabs.OP_BLOCKS).register(entries -> {
			if (entries.getContext().hasPermissions()) {
				entries.accept(item("codebreaker"));
			}
		});
	}

	private static net.minecraft.world.item.Item item(String name) {
		return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(SCContent.id(name));
	}

	private static void insertAfter(net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries entries, net.minecraft.world.item.Item after, String name) {
		entries.addAfter(after, item(name));
	}

	private static void registerLowercasedEnumArgumentType() {
		net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry.registerArgumentType(SCContent.id("lowercased_enum"), net.geforcemods.securitycraft.commands.LowercasedEnumArgument.class, new net.geforcemods.securitycraft.commands.LowercasedEnumArgument.Info());
	}

	private static void registerItemStorages() {
		// Lens holders (insert-only unless an allowed Reinforced Hopper / owner IMS extracts)
		registerProtectedContainerStorage(SCContent.CLAYMORE_BLOCK_ENTITY, be -> be.getLensContainer());
		registerProtectedContainerStorage(SCContent.LASER_BLOCK_BLOCK_ENTITY, be -> be.getLensContainer());
		registerProtectedContainerStorage(SCContent.SECURITY_CAMERA_BLOCK_ENTITY, be -> be.getLensContainer());
		registerProtectedContainerStorage(SCContent.TROPHY_SYSTEM_BLOCK_ENTITY, be -> be.getLensContainer());

		// Keypad & reinforced containers (full access for owner/allowlist extractors, insert-only otherwise)
		ItemStorage.SIDED.registerForBlockEntity((be, side) -> {
			KeypadChestBlockEntity other = be.findOther();
			Storage<ItemVariant> storage;

			if (other != null) {
				boolean isFirst = ChestBlock.getBlockType(be.getBlockState()) == DoubleBlockCombiner.BlockType.FIRST;
				InventoryStorage first = InventoryStorage.of(isFirst ? be : other, side);
				InventoryStorage second = InventoryStorage.of(isFirst ? other : be, side);

				storage = new CombinedSlottedStorage<>(List.of(first, second));
			}
			else
				storage = InventoryStorage.of(be, side);

			return BlockUtils.isAllowedToExtractFromProtectedObject(side, be) ? storage : FilteringStorage.insertOnlyOf(storage);
		}, SCContent.KEYPAD_CHEST_BLOCK_ENTITY);

		registerProtectedContainerStorage(SCContent.KEYPAD_BARREL_BLOCK_ENTITY, be -> be);
		registerProtectedContainerStorage(SCContent.KEYPAD_FURNACE_BLOCK_ENTITY, be -> be);
		registerProtectedContainerStorage(SCContent.KEYPAD_SMOKER_BLOCK_ENTITY, be -> be);
		registerProtectedContainerStorage(SCContent.KEYPAD_BLAST_FURNACE_BLOCK_ENTITY, be -> be);
		registerProtectedContainerStorage(SCContent.REINFORCED_CHISELED_BOOKSHELF_BLOCK_ENTITY, be -> be);
		registerProtectedContainerStorage(SCContent.REINFORCED_SHELF_BLOCK_ENTITY, be -> be);
		registerProtectedContainerStorage(SCContent.REINFORCED_DISPENSER_BLOCK_ENTITY, be -> be);
		registerProtectedContainerStorage(SCContent.REINFORCED_DROPPER_BLOCK_ENTITY, be -> be);
		registerProtectedContainerStorage(SCContent.REINFORCED_HOPPER_BLOCK_ENTITY, be -> be);

		// Inventory Scanner: extract-only from storage slots (10+) if allowed, empty otherwise
		ItemStorage.SIDED.registerForBlockEntity((be, side) -> BlockUtils.isAllowedToExtractFromProtectedObject(side, be) ? FilteringStorage.extractOnlyOf(InventoryStorage.of(be, side)) : Storage.empty(), SCContent.INVENTORY_SCANNER_BLOCK_ENTITY);

		// Secure Trading Station: only exposed when Storage Module is installed
		ItemStorage.SIDED.registerForBlockEntity((be, side) -> {
			if (!be.isModuleEnabled(ModuleType.STORAGE))
				return null;

			Storage<ItemVariant> storage = InventoryStorage.of(be, side);

			return BlockUtils.isAllowedToExtractFromProtectedObject(side, be) ? storage : FilteringStorage.insertOnlyOf(storage);
		}, SCContent.SECURE_TRADING_STATION_BLOCK_ENTITY);
	}

	private static <T extends BlockEntity & IOwnable> void registerProtectedContainerStorage(BlockEntityType<T> type, Function<T, Container> containerGetter) {
		ItemStorage.SIDED.registerForBlockEntity((be, side) -> {
			Storage<ItemVariant> storage = InventoryStorage.of(containerGetter.apply(be), side);

			return BlockUtils.isAllowedToExtractFromProtectedObject(side, be) ? storage : FilteringStorage.insertOnlyOf(storage);
		}, type);
	}
}
