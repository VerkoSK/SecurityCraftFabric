package net.geforcemods.securitycraft.items;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.ILinkedAction;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.LinkableBlockEntity;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blockentities.CageTrapBlockEntity;
import net.geforcemods.securitycraft.blockentities.InventoryScannerBlockEntity;
import net.geforcemods.securitycraft.blocks.InventoryScannerBlock;
import net.geforcemods.securitycraft.blocks.LaserBlock;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.api.IBlockMine;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Instantly removes any owned SecurityCraft block by rightclicking it, if the config disables vanilla tool block breaking. */
public class UniversalBlockRemoverItem extends Item {
	private static final Component DISABLED_ITEM_TOOLTIP = Component.translatable("tooltip.securitycraft:universal_block_remover.disabled").withStyle(ChatFormatting.RED);

	public UniversalBlockRemoverItem(Item.Properties properties) {
		super(properties);
	}

	/** Fabric stand-in for NeoForge's {@code onItemUseFirst}: runs before the clicked block's own right-click handling. */
	public static void registerUseCallback() {
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			ItemStack stack = player.getItemInHand(hand);

			if (player.isSpectator() || !(stack.getItem() instanceof UniversalBlockRemoverItem remover))
				return InteractionResult.PASS;

			//SUCCESS (not FAIL) on the client, so the interaction packet still reaches the server
			if (level.isClientSide) {
				BlockEntity be = level.getBlockEntity(hitResult.getBlockPos());

				return !ConfigHandler.SERVER.vanillaToolBlockBreaking.get() && be != null && isOwnableBlock(level.getBlockState(hitResult.getBlockPos()).getBlock(), be) ? InteractionResult.SUCCESS : InteractionResult.PASS;
			}

			return remover.onItemUseFirst(stack, new UseOnContext(player, hand, hitResult));
		});
	}

	public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
		if (!ConfigHandler.SERVER.vanillaToolBlockBreaking.get()) {
			Level level = ctx.getLevel();
			BlockPos pos = ctx.getClickedPos();
			BlockState state = level.getBlockState(pos);
			Block block = state.getBlock();
			BlockEntity be = level.getBlockEntity(pos);
			Player player = ctx.getPlayer();

			if (be != null && isOwnableBlock(block, be)) {
				IOwnable ownable = (IOwnable) be;
				Owner owner = ownable.getOwner();

				if (!ConfigHandler.allowBreakingNonOwnedBlocks && !(owner.isDefaultOwner() && state.is(SCContent.FRAME)) && !ownable.isOwnedBy(player)) {
					//telling the player that the block is not theirs would give a block mine or a disguised block away
					if (!(block instanceof IBlockMine) && IDisguisable.getShownState(be).filter(shownState -> !(shownState.getBlock() instanceof IDisguisable)).isEmpty())
						PlayerUtils.sendMessageToPlayer(player, Utils.localize(getDescriptionId()), Utils.localize("messages.securitycraft:notOwned", PlayerUtils.getOwnerComponent(owner)), ChatFormatting.RED);

					return InteractionResult.FAIL;
				}

				if (be instanceof IModuleInventory inv)
					inv.dropAllModules();

				if (block == SCContent.LASER_BLOCK) {
					LinkableBlockEntity laser = (LinkableBlockEntity) be;

					for (ItemStack module : laser.getInventory()) {
						if (!module.isEmpty())
							laser.propagate(new ILinkedAction.ModuleRemoved(((ModuleItem) module.getItem()).getModuleType(), false), laser);
					}

					if (!level.isClientSide) {
						level.destroyBlock(pos, true);
						LaserBlock.destroyAdjacentLasers(level, pos);
						stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(ctx.getHand()));
					}
				}
				else if (block == SCContent.CAGE_TRAP) {
					if (!level.isClientSide() && be instanceof CageTrapBlockEntity cageTrap) {
						cageTrap.disassembleIronBars();
						level.destroyBlock(pos, true);
						stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(ctx.getHand()));
					}
				}
				else {
					if (block instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER)
						pos = pos.below();

					if (block == SCContent.INVENTORY_SCANNER) {
						InventoryScannerBlockEntity inventoryScanner = InventoryScannerBlock.getConnectedInventoryScanner(level, pos);

						if (inventoryScanner != null)
							inventoryScanner.getInventory().clear();
					}

					if (!level.isClientSide) {
						level.destroyBlock(pos, true); //this also removes the BlockEntity
						block.destroy(level, pos, state);
						stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(ctx.getHand()));
					}
				}

				return InteractionResult.SUCCESS;
			}
		}

		return InteractionResult.PASS;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
		if (ConfigHandler.SERVER.vanillaToolBlockBreaking.get())
			tooltipComponents.accept(DISABLED_ITEM_TOOLTIP);

		super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
	}

	private static boolean isOwnableBlock(Block block, BlockEntity be) {
		return be instanceof IOwnable || block instanceof OwnableBlock;
	}
}
