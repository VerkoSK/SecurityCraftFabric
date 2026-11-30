package net.geforcemods.securitycraft;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.geforcemods.securitycraft.commands.SCCommand;
import net.geforcemods.securitycraft.network.NetworkHandler;
import net.minecraft.server.MinecraftServer;

/** Common entrypoint. Registers content, networking and the command on both client and server. */
public class SecurityCraft implements ModInitializer {
	public static final String MODID = "securitycraft";
	public static final String PORT_AUTHOR = "VerkoSK";
	public static final String PORT_REPO = "https://github.com/VerkoSK/SecurityCraftFabric";
	public static final String VERSION = FabricLoader.getInstance().getModContainer(MODID).map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("0.7");
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
	public static final net.minecraft.util.RandomSource RANDOM = net.minecraft.util.RandomSource.create();
	/** The currently running server, or null when none is running. Fabric replacement for Forge's {@code ServerLifecycleHooks.getCurrentServer()}. */
	public static MinecraftServer SERVER;

	public static String getVersion() {
		return "v" + VERSION;
	}

	public static net.minecraft.resources.ResourceLocation resLoc(String name) {
		return new net.minecraft.resources.ResourceLocation(MODID, name);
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
		net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(SCContent.SENTRY_ENTITY, net.minecraft.world.entity.Mob.createMobAttributes());
		NetworkHandler.registerPayloads();
		NetworkHandler.registerServerReceivers();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> SCCommand.register(dispatcher));
		net.geforcemods.securitycraft.items.MineRemoteAccessToolItem.registerBindingCallback();
		net.geforcemods.securitycraft.items.UniversalOwnerChangerItem.registerUseCallback();
		net.geforcemods.securitycraft.items.UniversalKeyChangerItem.registerUseCallback();
		net.geforcemods.securitycraft.items.CodebreakerItem.registerUseCallback();
		net.geforcemods.securitycraft.misc.ContainerLockEnforcement.register();
		net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			net.minecraft.server.level.ServerLevel level = handler.player.serverLevel();
			net.geforcemods.securitycraft.misc.ContainerLockData data = net.geforcemods.securitycraft.misc.ContainerLockData.get(level);
			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(handler.player, net.geforcemods.securitycraft.network.SyncLockedContainersPayload.CHANNEL, new net.geforcemods.securitycraft.network.SyncLockedContainersPayload(true, data.getAllLockedPositions(), java.util.List.of()).write());
		});
		net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
			net.geforcemods.securitycraft.misc.ContainerLockData data = net.geforcemods.securitycraft.misc.ContainerLockData.get(destination);
			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, net.geforcemods.securitycraft.network.SyncLockedContainersPayload.CHANNEL, new net.geforcemods.securitycraft.network.SyncLockedContainersPayload(true, data.getAllLockedPositions(), java.util.List.of()).write());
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

			return true;
		});
		net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, damageSource, amount) -> {
			if (entity instanceof net.minecraft.server.level.ServerPlayer player) {
				net.minecraft.world.level.Level level = player.level();

				if (!player.isCreative() && damageSource.equals(level.damageSources().inWall()) && !player.isInvulnerableTo(damageSource) && net.geforcemods.securitycraft.util.BlockUtils.isInsideUnownedReinforcedBlocks(level, player, player.getEyePosition(), player.getBbWidth())) {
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
		ServerLifecycleEvents.SERVER_STARTED.register(server -> SERVER = server);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> SERVER = null);
		LOGGER.info("==================================================================");
		LOGGER.info(" SecurityCraft (Fabric port by {}) v{} initialized", PORT_AUTHOR, VERSION);
		LOGGER.info(" Repository: {}", PORT_REPO);
		LOGGER.info(" Original Forge mod by Geforce, bl4ckscor3, Redstone_Dubstep, ChainmailPickaxe");
		LOGGER.info("==================================================================");
	}
}
