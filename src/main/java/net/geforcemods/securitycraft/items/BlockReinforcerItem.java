package net.geforcemods.securitycraft.items;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedDispenserBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Reinforces a vanilla block into its reinforced counterpart in place by left-clicking it, or - in un-reinforce mode - turns a
 * reinforced block back into its vanilla counterpart. Lvl1 always reinforces, and Lvl2/Lvl3 default to reinforcing but can be
 * toggled to un-reinforce mode (stored in the {@link SCContent#UNREINFORCING} data component). Damages the tool per use when it has durability.
 */
public class BlockReinforcerItem extends Item {
	/** The item's base capability: true = a reinforcer (Lvl1/2/3), false = the remover. */
	private final boolean reinforcing;

	public BlockReinforcerItem(Item.Properties properties, boolean reinforcing) {
		super(properties);
		this.reinforcing = reinforcing;

		if (reinforcing) {
			DispenserBlock.registerBehavior(this, new OptionalDispenseItemBehavior() {
				private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();

				@Override
				public ItemStack execute(BlockSource source, ItemStack stack) {
					BlockState state = source.state();

					if (state.getBlock() instanceof ReinforcedDispenserBlock) {
						ServerLevel level = source.level();

						setSuccess(convertBlock(level, source.pos().relative(state.getValue(DispenserBlock.FACING)), stack, ((IOwnable) source.blockEntity()).getOwner()));

						if (isSuccess())
							stack.hurtAndBreak(1, level, null, i -> {});

						return stack;
					}

					return defaultDispenseItemBehavior.dispense(source, stack);
				}
			});
		}
	}

	/** Base capability (ignores the toggle). Used by the crafting-table recipes. */
	public boolean isReinforcing() {
		return reinforcing;
	}

	/** Effective mode of a specific stack, honouring the Lvl2/Lvl3 toggle. */
	public boolean isReinforcing(ItemStack stack) {
		if (!reinforcing)
			return false;

		if (stack.is(SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL1))
			return true;

		return !stack.has(SCContent.UNREINFORCING);
	}

	/** Whether the mode of this stack may be toggled (Lvl2/Lvl3 only). */
	public boolean canToggleMode(ItemStack stack) {
		return reinforcing && !stack.is(SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL1);
	}

	public static void setReinforcing(ItemStack stack, boolean reinforcing) {
		if (reinforcing)
			stack.remove(SCContent.UNREINFORCING);
		else
			stack.set(SCContent.UNREINFORCING, Unit.INSTANCE);
	}

	@Override
	public InteractionResult use(Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);

		if (level instanceof net.minecraft.server.level.ServerLevel) {
			maybeRemoveMending(level.registryAccess(), held);
			player.openMenu(new net.minecraft.world.SimpleMenuProvider((windowId, inv, p) -> new net.geforcemods.securitycraft.inventory.BlockReinforcerMenu(windowId, inv), held.getHoverName()));
		}

		return InteractionResult.CONSUME;
	}

	/** Strips any Mending enchantment so the consumable reinforcer cannot self-repair (1:1 with upstream). */
	public static void maybeRemoveMending(net.minecraft.core.HolderLookup.Provider lookupProvider, ItemStack stack) {
		net.minecraft.world.item.enchantment.ItemEnchantments enchantments = stack.get(net.minecraft.core.component.DataComponents.ENCHANTMENTS);
		net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> mending = lookupProvider.lookup(net.minecraft.core.registries.Registries.ENCHANTMENT).get().getOrThrow(net.minecraft.world.item.enchantment.Enchantments.MENDING);

		if (enchantments != null && enchantments.getLevel(mending) > 0) {
			net.minecraft.world.item.enchantment.ItemEnchantments.Mutable mutable = new net.minecraft.world.item.enchantment.ItemEnchantments.Mutable(enchantments);

			mutable.set(mending, 0);
			stack.set(net.minecraft.core.component.DataComponents.ENCHANTMENTS, mutable.toImmutable());
		}
	}

	/** Left-click conversion: reinforces or un-reinforces the clicked block while the tool is held in the main hand. */
	public static void registerAttackCallback() {
		net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			//on the server this runs before vanilla has checked the reach
			if (player.isSpectator() || (!level.isClientSide && !player.canInteractWithBlock(pos, 1.0D)))
				return net.minecraft.world.InteractionResult.PASS;

			if (net.geforcemods.securitycraft.ConfigHandler.SERVER.inWorldUnReinforcing.get()) {
				if (net.geforcemods.securitycraft.util.PlayerUtils.isPlayerMountedOnCamera(player))
					return net.minecraft.world.InteractionResult.FAIL;

				ItemStack stack = player.getMainHandItem();

				if (stack.getItem() instanceof BlockReinforcerItem item && item.reinforcing) {
					maybeRemoveMending(level.registryAccess(), stack);

					//when the client knows that a block will be converted on the server, it must not start breaking that block; SUCCESS still sends the click to the server, FAIL would not
					if (convertBlock(level.getBlockState(pos), level, stack, pos, player))
						return net.minecraft.world.InteractionResult.SUCCESS;
				}
			}

			return net.minecraft.world.InteractionResult.PASS;
		});
	}

	/** Mending must not be applied to the consumable reinforcer in an anvil. */
	public static void registerEnchantmentRestriction() {
		net.fabricmc.fabric.api.item.v1.EnchantmentEvents.ALLOW_ENCHANTING.register((enchantment, target, context) -> {
			if (target.getItem() instanceof BlockReinforcerItem && enchantment.is(net.minecraft.world.item.enchantment.Enchantments.MENDING))
				return net.fabricmc.fabric.api.util.TriState.FALSE;

			return net.fabricmc.fabric.api.util.TriState.DEFAULT;
		});
	}

	/**
	 * Reinforces or un-reinforces the block at {@code pos} in place on behalf of {@code owner}, without a player. Used by
	 * the Reinforced Dispenser.
	 *
	 * @return false if there is nothing to convert, or if the block belongs to somebody else
	 */
	public boolean convertBlock(Level level, BlockPos pos, ItemStack stack, Owner owner) {
		return convertBlock(level.getBlockState(pos), level, stack, pos, null, owner);
	}

	public static boolean convertBlock(BlockState state, Level level, ItemStack stack, BlockPos pos, net.minecraft.world.entity.player.Player player) {
		if (!player.isCreative() && level.mayInteract(player, pos)) {
			boolean result = convertBlock(state, level, stack, pos, player, new Owner(player));

			if (result && !level.isClientSide)
				stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);

			return result;
		}

		return false;
	}

	public static boolean convertBlock(BlockState state, Level level, ItemStack stack, BlockPos pos, net.minecraft.world.entity.player.Player player, Owner owner) {
		boolean isReinforcing = stack.getItem() instanceof BlockReinforcerItem item && item.isReinforcing(stack);
		BlockState convertedState = getConvertedState(state, isReinforcing);

		if (convertedState != null) {
			BlockPos ownerPos = state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;

			if (level.getBlockEntity(ownerPos) instanceof IOwnable ownable && ((player != null && !ownable.isOwnedBy(player)) || !ownable.isOwnedBy(owner)))
				return false;

			if (!level.isClientSide)
				convertBlock(level, pos, state, convertedState, isReinforcing, owner);

			return true;
		}

		return false;
	}

	/** The state the block turns into when reinforced or un-reinforced, or null if it cannot be converted. */
	public static BlockState getConvertedState(BlockState state, boolean isReinforcing) {
		Block block = state.getBlock();

		if (isReinforcing)
			return SCContent.reinforcedCounterpart(block) instanceof IReinforcedBlock rb ? rb.convertToReinforced(state) : null;

		return block instanceof IReinforcedBlock rb && SCContent.vanillaCounterpart(block) != null ? rb.convertToVanilla(state) : null;
	}

	/** Replaces the block at {@code pos} with {@code convertedState} and keeps its block entity data. The owner is left as it is. */
	public static void convertStateWhileRetainingData(Level level, BlockPos pos, BlockState convertedState) {
		convertSingleBlock(level, pos, convertedState, false, null, Block.UPDATE_ALL);
	}

	/** Replaces the block, and the other half of a two block high one, with its converted state and keeps the block entity data. */
	private static void convertBlock(Level level, BlockPos pos, BlockState state, BlockState convertedState, boolean isReinforcing, Owner owner) {
		if (!state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			convertSingleBlock(level, pos, convertedState, isReinforcing, owner, Block.UPDATE_ALL);
			return;
		}

		BlockPos otherHalfPos = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
		BlockState otherHalfState = level.getBlockState(otherHalfPos);
		int flags = Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE; //the halves would break each other while only one of them is converted

		convertSingleBlock(level, pos, convertedState, isReinforcing, owner, flags);

		if (otherHalfState.is(state.getBlock())) {
			BlockState otherHalfConverted = getConvertedState(otherHalfState, isReinforcing);

			if (otherHalfConverted != null)
				convertSingleBlock(level, otherHalfPos, otherHalfConverted, isReinforcing, owner, flags);
		}
	}

	private static void convertSingleBlock(Level level, BlockPos pos, BlockState convertedState, boolean isReinforcing, Owner owner, int flags) {
		net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);
		net.minecraft.nbt.CompoundTag tag = null;

		if (be != null) {
			tag = be.saveWithoutMetadata(level.registryAccess());

			if (be instanceof IModuleInventory inv)
				inv.dropAllModules();

			if (be instanceof net.minecraft.world.Clearable clearable)
				clearable.clearContent();
		}

		level.setBlock(pos, convertedState, flags);

		if (tag != null && level.getBlockEntity(pos) != null)
			net.geforcemods.securitycraft.util.BlockUtils.loadBlockEntityWithComponents(level.getBlockEntity(pos), tag, level.registryAccess());

		if (isReinforcing && level.getBlockEntity(pos) instanceof IOwnable ownable)
			ownable.setOwner(owner.getName(), owner.getUUID());
	}
}
