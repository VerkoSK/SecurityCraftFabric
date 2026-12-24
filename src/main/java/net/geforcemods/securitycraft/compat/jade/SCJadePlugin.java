package net.geforcemods.securitycraft.compat.jade;

import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.SecurityCraftClient;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.FakeLavaBlock;
import net.geforcemods.securitycraft.blocks.FakeWaterBlock;
import net.geforcemods.securitycraft.compat.IOverlayDisplay;
import net.geforcemods.securitycraft.misc.ContainerLockData;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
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

		// Suppress Jade tooltips when viewing through a security camera
		registration.addBeforeRenderCallback((tooltip, rect, guiGraphics, accessor) -> SecurityCraftClient.isPlayerMountedOnCamera());
		registration.addRayTraceCallback((hit, accessor, original) -> {
			if (SecurityCraftClient.isPlayerMountedOnCamera())
				return null;

			if (accessor instanceof BlockAccessor blockAccessor) {
				Block block = blockAccessor.getBlock();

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

		if (be == null)
			return;

		if (be instanceof IOwnable ownable && config.get(SHOW_OWNER))
			tooltip.add(Utils.localize("waila.securitycraft:owner", PlayerUtils.getOwnerComponent(ownable.getOwner())).withStyle(ChatFormatting.GRAY));

		//an ownable block only lists its modules to its owner, everything else always lists them
		if (be instanceof IModuleInventory inv && config.get(SHOW_MODULES) && !inv.getInsertedModules().isEmpty() && (!(be instanceof IOwnable ownable) || ownable.isOwnedBy(accessor.getPlayer()))) {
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

		if (config.get(SHOW_CUSTOM_NAME) && be instanceof Nameable nameable && nameable.hasCustomName()) {
			Component name = nameable.getCustomName();

			tooltip.add(Utils.localize("waila.securitycraft:customName", name == null ? Component.empty() : name).withStyle(ChatFormatting.GRAY));
		}
	}

	@Override
	public Identifier getUid() {
		return ID;
	}
}
