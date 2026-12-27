package net.geforcemods.securitycraft.compat.jade;

import java.util.Optional;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.SecurityCraftClient;
import net.geforcemods.securitycraft.api.IBlockMine;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.FakeLavaBlock;
import net.geforcemods.securitycraft.blocks.FakeWaterBlock;
import net.geforcemods.securitycraft.compat.IOverlayDisplay;
import net.geforcemods.securitycraft.entity.sentry.Sentry;
import net.geforcemods.securitycraft.misc.ContainerLockData;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.JadeIds;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Shows a block's owner — and its installed modules and custom name — in Jade's tooltip, the way the original
 * mod does. Jade is optional: this class is only ever loaded when Jade is present.
 * <p>
 * Also flags a modded container the Key Panel locked via {@link ContainerLockData} (not a real SecurityCraft block,
 * so it carries no owner-implementing block entity Jade could read directly) - the lock lives in server-only save
 * data, so it needs its own {@link IServerDataProvider} to sync the "is this locked" flag to the client.
 */
@WailaPlugin(SecurityCraft.MODID)
public final class SCJadePlugin implements IWailaPlugin, IBlockComponentProvider {
	private static final Identifier ID = Identifier.fromNamespaceAndPath(SecurityCraft.MODID, "info");
	private static final Identifier SHOW_OWNER = Identifier.fromNamespaceAndPath(SecurityCraft.MODID, "showowner");
	private static final Identifier SHOW_MODULES = Identifier.fromNamespaceAndPath(SecurityCraft.MODID, "showmodules");
	private static final Identifier SHOW_CUSTOM_NAME = Identifier.fromNamespaceAndPath(SecurityCraft.MODID, "showcustomname");
	private static final Style ITEM_NAME_STYLE = Style.EMPTY.applyFormat(ChatFormatting.WHITE);
	private static final String LOCKED_TAG = "securitycraft_locked";
	private static final String LOCKED_OWNER_NAME_TAG = "securitycraft_locked_owner_name";
	private static final String LOCKED_OWNER_UUID_TAG = "securitycraft_locked_owner_uuid";

	/** Server side: does this generic Key Panel lock cover the position being looked at, and if so, by whom? */
	public static final class ServerDataProvider implements IServerDataProvider<BlockAccessor> {
		public static final ServerDataProvider INSTANCE = new ServerDataProvider();

		@Override
		public Identifier getUid() {
			return ID;
		}

		@Override
		public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
			if (accessor.getLevel() instanceof ServerLevel level) {
				ContainerLockData.LockedContainer lock = ContainerLockData.get(level).get(accessor.getPosition());

				if (lock != null) {
					tag.putBoolean(LOCKED_TAG, true);
					tag.putString(LOCKED_OWNER_NAME_TAG, lock.getOwner().getName());
					tag.putString(LOCKED_OWNER_UUID_TAG, lock.getOwner().getUUID());
				}
			}
		}
	}

	@Override
	public void register(IWailaCommonRegistration registration) {
		registration.registerBlockDataProvider(ServerDataProvider.INSTANCE, BlockEntity.class);
	}

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.addConfig(SHOW_OWNER, true);
		registration.addConfig(SHOW_MODULES, true);
		registration.addConfig(SHOW_CUSTOM_NAME, true);
		registration.registerBlockComponent(this, Block.class);
		registration.registerEntityComponent(EntityInfo.INSTANCE, Sentry.class);

		// Suppress Jade tooltips when viewing through a security camera
		registration.addBeforeRenderCallback((tooltip, rect, guiGraphics, accessor) -> SecurityCraftClient.isPlayerMountedOnCamera());
		registration.addRayTraceCallback((hit, accessor, original) -> {
			if (SecurityCraftClient.isPlayerMountedOnCamera())
				return null;

			if (accessor instanceof BlockAccessor blockAccessor) {
				Block block = blockAccessor.getBlock();
				Optional<BlockState> disguisedBlockState = IDisguisable.getShownState(blockAccessor.getBlockEntity());

				if (disguisedBlockState.isPresent())
					return registration.blockAccessor().from(blockAccessor).serversideRep(new ItemStack(disguisedBlockState.get().getBlock())).build();

				if (block instanceof IOverlayDisplay overlayDisplay) {
					Level level = blockAccessor.getLevel();
					BlockState state = blockAccessor.getBlockState();
					BlockPos pos = blockAccessor.getPosition();

					if (!overlayDisplay.shouldShowSCInfo(level, state, pos))
						return registration.blockAccessor().from(blockAccessor).serversideRep(overlayDisplay.getDisplayStack(level, state, pos)).build();
				}
				else if (block instanceof FakeWaterBlock)
					return registration.blockAccessor().from(blockAccessor).blockState(Blocks.WATER.defaultBlockState()).build();
				else if (block instanceof FakeLavaBlock)
					return registration.blockAccessor().from(blockAccessor).blockState(Blocks.LAVA.defaultBlockState()).build();
			}

			return accessor;
		});
	}

	@Override
	public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
		CompoundTag serverData = accessor.getServerData();

		if (serverData.getBooleanOr(LOCKED_TAG, false)) {
			tooltip.add(0, Utils.localize("waila.securitycraft:passcodeProtected").withStyle(ChatFormatting.GOLD));

			if (config.get(SHOW_OWNER) && serverData.contains(LOCKED_OWNER_NAME_TAG)) {
				Owner owner = new Owner(serverData.getStringOr(LOCKED_OWNER_NAME_TAG, ""), serverData.getStringOr(LOCKED_OWNER_UUID_TAG, ""));

				tooltip.add(1, Utils.localize("waila.securitycraft:owner", PlayerUtils.getOwnerComponent(owner)).withStyle(ChatFormatting.GRAY));
			}
		}

		BlockEntity be = accessor.getBlockEntity();
		Block block = accessor.getBlock();

		//the title has to name what the block is shown as
		if (block instanceof IOverlayDisplay overlayDisplay)
			tooltip.replace(JadeIds.CORE_OBJECT_NAME, Component.translatable(overlayDisplay.getDisplayStack(accessor.getLevel(), accessor.getBlockState(), accessor.getPosition()).getItem().getDescriptionId()).setStyle(ITEM_NAME_STYLE));

		if (be == null)
			return;

		//a disguised block must not give itself away, so it only shows what the block it is disguised as would show
		Optional<BlockState> disguisedBlockState = IDisguisable.getShownState(be);

		if (disguisedBlockState.isPresent()) {
			BlockState disguisedState = disguisedBlockState.get();

			block = disguisedState.getBlock();

			if (block instanceof EntityBlock entityBlock && !(block instanceof IDisguisable) && entityBlock.newBlockEntity(accessor.getPosition(), disguisedState) instanceof IOwnable)
				addOwnerInfo(tooltip, be, config);

			if (!(block instanceof IOverlayDisplay display) || !display.shouldShowSCInfo(accessor.getLevel(), accessor.getBlockState(), accessor.getPosition()))
				return;
		}

		if (!(block instanceof IBlockMine))
			addOwnerModuleNameInfo(tooltip, be, accessor.getPlayer(), config);
	}

	private static void addOwnerInfo(ITooltip tooltip, Object obj, IPluginConfig config) {
		if (obj instanceof IOwnable ownable && config.get(SHOW_OWNER))
			tooltip.add(Utils.localize("waila.securitycraft:owner", PlayerUtils.getOwnerComponent(ownable.getOwner())).withStyle(ChatFormatting.GRAY));
	}

	private static void addOwnerModuleNameInfo(ITooltip tooltip, Object obj, Player player, IPluginConfig config) {
		addOwnerInfo(tooltip, obj, config);

		//an ownable block only lists its modules to its owner, everything else always lists them
		if (obj instanceof IModuleInventory inv && config.get(SHOW_MODULES) && !inv.getInsertedModules().isEmpty() && (!(obj instanceof IOwnable ownable) || ownable.isOwnedBy(player))) {
			tooltip.add(Utils.localize("waila.securitycraft:equipped").withStyle(ChatFormatting.GRAY));

			for (ModuleType module : inv.getInsertedModules()) {
				MutableComponent prefix;

				if (inv.isModuleEnabled(module))
					prefix = Component.literal("✔ ").withStyle(ChatFormatting.GREEN);
				else
					prefix = Component.literal("✕ ").withStyle(ChatFormatting.RED);

				tooltip.add(prefix.append(Component.translatable(module.getTranslationKey()).withStyle(ChatFormatting.GRAY)));
			}
		}

		if (config.get(SHOW_CUSTOM_NAME) && obj instanceof Nameable nameable && nameable.hasCustomName()) {
			Component name = nameable.getCustomName();

			tooltip.add(Utils.localize("waila.securitycraft:customName", name == null ? Component.empty() : name).withStyle(ChatFormatting.GRAY));
		}
	}

	@Override
	public Identifier getUid() {
		return ID;
	}

	/** Shows the owner, the modules (to the owner only) and the mode of a Sentry. */
	public static final class EntityInfo implements IEntityComponentProvider {
		public static final EntityInfo INSTANCE = new EntityInfo();
		private static final Identifier ENTITY_ID = Identifier.fromNamespaceAndPath(SecurityCraft.MODID, "entity_info");

		@Override
		public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
			if (!(accessor.getEntity() instanceof Sentry sentry))
				return;

			Sentry.SentryMode mode = sentry.getMode();

			addOwnerInfo(tooltip, sentry, config);

			if (config.get(SHOW_MODULES) && sentry.isOwnedBy(accessor.getPlayer()) && (!sentry.getAllowlistModule().isEmpty() || !sentry.getDisguiseModule().isEmpty() || sentry.hasSpeedModule())) {
				tooltip.add(Utils.localize("waila.securitycraft:equipped").withStyle(ChatFormatting.GRAY));

				if (!sentry.getAllowlistModule().isEmpty())
					addModule(tooltip, ModuleType.ALLOWLIST);

				if (!sentry.getDisguiseModule().isEmpty())
					addModule(tooltip, ModuleType.DISGUISE);

				if (sentry.hasSpeedModule())
					addModule(tooltip, ModuleType.SPEED);
			}

			MutableComponent modeDescription = Utils.localize(mode.getModeKey());

			if (mode != Sentry.SentryMode.IDLE)
				modeDescription.append("- ").append(Utils.localize(mode.getTargetKey()));

			tooltip.add(modeDescription.withStyle(ChatFormatting.GRAY));
		}

		private static void addModule(ITooltip tooltip, ModuleType module) {
			tooltip.add(Component.literal("- ").append(Component.translatable(module.getTranslationKey())).withStyle(ChatFormatting.GRAY));
		}

		@Override
		public Identifier getUid() {
			return ENTITY_ID;
		}
	}
}
