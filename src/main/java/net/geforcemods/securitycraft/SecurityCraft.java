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
	/** The currently running server, or null when none is running. Fabric replacement for Forge's {@code ServerLifecycleHooks.getCurrentServer()}. */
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

	@Override
	public void onInitialize() {
		ConfigHandler.load();
		//frame feed links are per player and keep the camera's chunks loaded, so they must not outlive the player's session
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			java.util.UUID uuid = handler.player.getUUID();

			for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
				for (net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity camera : net.geforcemods.securitycraft.misc.BlockEntityTracker.FRAME_VIEWED_SECURITY_CAMERAS.getBlockEntitiesWithCondition(level, be -> be.hasPlayerFrameLink(handler.player))) {
					camera.unlinkFrameForPlayer(uuid, null);
				}
			}
		});
		SCContent.init();
		net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCauldronBlock.IReinforcedCauldronInteraction.bootStrap();
		net.minecraft.world.level.block.Block reinforcedLightningRod = SCContent.REINFORCED_BY_NAME.get("reinforced_lightning_rod");
		if (reinforcedLightningRod != null)
			net.geforcemods.securitycraft.mixin.PoiTypesAccessor.securitycraft$registerBlockStates(net.minecraft.core.registries.BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(net.minecraft.world.entity.ai.village.poi.PoiTypes.LIGHTNING_ROD), java.util.Set.copyOf(reinforcedLightningRod.getStateDefinition().getPossibleStates()));
		net.fabricmc.fabric.api.registry.FuelRegistry.INSTANCE.remove(SCContent.ELECTRIFIED_IRON_FENCE_GATE);
		for (net.minecraft.world.level.block.Block block : SCContent.REINFORCED_BLOCKS) {
			if (block instanceof net.geforcemods.securitycraft.blocks.reinforced.ReinforcedCarpetBlock)
				net.fabricmc.fabric.api.registry.FuelRegistry.INSTANCE.remove(block);
		}
		registerItemStorages();
		net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(SCContent.SENTRY_ENTITY, net.minecraft.world.entity.Mob.createMobAttributes());
		NetworkHandler.registerPayloads();
		NetworkHandler.registerServerReceivers();
		net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry.registerArgumentType(SCContent.id("single_game_profile"), net.geforcemods.securitycraft.commands.SingleGameProfileArgument.class, net.minecraft.commands.synchronization.SingletonArgumentInfo.contextFree(net.geforcemods.securitycraft.commands.SingleGameProfileArgument::singleGameProfile));
		registerLowercasedEnumArgumentType();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> SCCommand.register(dispatcher));
		//a player viewing a camera cannot use items
		net.fabricmc.fabric.api.event.player.UseItemCallback.EVENT.register((player, level, hand) -> {
			net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);

			if (net.geforcemods.securitycraft.util.PlayerUtils.isPlayerMountedOnCamera(player) && stack.getItem() != SCContent.CAMERA_MONITOR)
				return net.minecraft.world.InteractionResultHolder.fail(stack);

			return net.minecraft.world.InteractionResultHolder.pass(stack);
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
						if (!level.isClientSide)
							level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
						net.geforcemods.securitycraft.util.PlayerUtils.sendMessageToPlayer(player, net.geforcemods.securitycraft.util.Utils.localize(block.getDescriptionId()), net.minecraft.network.chat.Component.translatable("messages.securitycraft:ownable.validate"), net.minecraft.ChatFormatting.GREEN);
					}
					else
						net.geforcemods.securitycraft.util.PlayerUtils.sendMessageToPlayer(player, net.geforcemods.securitycraft.util.Utils.localize(block.getDescriptionId()), net.minecraft.network.chat.Component.translatable("messages.securitycraft:ownable.ownerNotValidated"), net.minecraft.ChatFormatting.RED);

					return net.minecraft.world.InteractionResult.SUCCESS;
				}
			}

			//right-clicking a shut down block with redstone dust reactivates it
			if (!level.isClientSide && player.getItemInHand(hand).is(net.minecraft.world.item.Items.REDSTONE) && be instanceof net.geforcemods.securitycraft.api.IEMPAffected empAffected && empAffected.isShutDown()) {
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
			net.minecraft.server.level.ServerLevel level = handler.player.serverLevel();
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
			if (blockEntity instanceof net.geforcemods.securitycraft.api.IModuleInventory inv && inv.shouldDropModules())
				inv.dropAllModules();

			return true;
		});
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, damageSource, amount) -> {
			if (entity instanceof net.minecraft.server.level.ServerPlayer player) {
				net.minecraft.world.level.Level level = player.level();

				if (!player.isCreative() && damageSource.equals(level.damageSources().inWall()) && !player.isInvulnerableTo(damageSource) && BlockUtils.isInsideUnownedReinforcedBlocks(level, player, player.getEyePosition(), player.getBbWidth())) {
					int reinforcedSuffocationDamage = ConfigHandler.reinforcedSuffocationDamage;

					if (reinforcedSuffocationDamage != -1) {
						player.hurt(net.geforcemods.securitycraft.misc.CustomDamageSources.inReinforcedWall(level.registryAccess()), reinforcedSuffocationDamage);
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
		LOGGER.info("==================================================================");
		LOGGER.info(" SecurityCraft (Fabric port by {}) v{} initialized", PORT_AUTHOR, VERSION);
		LOGGER.info(" Repository: {}", PORT_REPO);
		LOGGER.info(" Original Forge mod by Geforce, bl4ckscor3, Redstone_Dubstep, ChainmailPickaxe");
		LOGGER.info("==================================================================");
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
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
