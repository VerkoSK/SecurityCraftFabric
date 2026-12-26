package net.geforcemods.securitycraft.items;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.IBlockMine;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Transfers ownership of an owned block to whoever the tool is renamed to. Renaming it in an anvil sets the new
 * owner; an unnamed tool can still claim a block that has no owner yet, if the config allows it. 1:1 with the
 * upstream item, minus the briefcase and display-case branches, whose blocks this port does not have.
 */
public class UniversalOwnerChangerItem extends Item {
	public UniversalOwnerChangerItem(Item.Properties properties) {
		super(properties);
	}

	/**
	 * Fabric stand-in for Forge's {@code onItemUseFirst}, so the tool runs before the clicked block's own
	 * right-click handling. Only the server touches ownership; the client returns SUCCESS, which still sends the
	 * interaction packet — Fabric's client mixin only swallows it for CONSUME and FAIL.
	 */
	public static void registerUseCallback() {
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			ItemStack stack = player.getItemInHand(hand);

			if (player.isSpectator() || !(stack.getItem() instanceof UniversalOwnerChangerItem changer))
				return InteractionResult.PASS;

			if (level.isClientSide) {
				BlockPos pos = hitResult.getBlockPos();
				BlockState state = level.getBlockState(pos);

				if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER)
					pos = pos.below();

				if (level.getBlockEntity(pos) instanceof IOwnable)
					net.geforcemods.securitycraft.util.ClientUtils.recompileChunk(pos);

				//SUCCESS (not FAIL) so the server still receives the click and can tell the player the block cannot hold an owner
				return InteractionResult.SUCCESS;
			}

			return changer.changeOwner(stack, new UseOnContext(player, hand, hitResult));
		});
	}

	@Override
	public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
		ItemStack ownerChanger = player.getItemInHand(hand);

		if (!ownerChanger.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
			message(player, "messages.securitycraft:universalOwnerChanger.noName", ChatFormatting.RED);
			return net.minecraft.world.InteractionResultHolder.fail(ownerChanger);
		}

		return net.minecraft.world.InteractionResultHolder.pass(ownerChanger);
	}

	private InteractionResult changeOwner(ItemStack stack, UseOnContext ctx) {
		Level level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		BlockState state = level.getBlockState(pos);

		if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER) {
			pos = pos.below();
			state = level.getBlockState(pos);
		}
		Player player = ctx.getPlayer();
		String newOwner = stack.getHoverName().getString();

		if (!(level.getBlockEntity(pos) instanceof IOwnable ownable)) {
			message(player, "messages.securitycraft:universalOwnerChanger.cantChange", ChatFormatting.RED);
			return InteractionResult.FAIL;
		}

		Owner owner = ownable.getOwner();
		Owner previousOwner = new Owner(owner.getName(), owner.getUUID());
		boolean isDefault = owner.isDefaultOwner();

		if (!ownable.isOwnedBy(player) && !isDefault) {
			//telling the player that the block is not theirs would give a block mine or a disguised block away
			if (state.getBlock() instanceof IBlockMine || IDisguisable.getShownState(level.getBlockEntity(pos)).filter(shownState -> !(shownState.getBlock() instanceof IDisguisable)).isPresent())
				return InteractionResult.PASS;

			message(player, "messages.securitycraft:universalOwnerChanger.notOwned", ChatFormatting.RED);
			return InteractionResult.FAIL;
		}

		if (!stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME) && !isDefault) {
			message(player, "messages.securitycraft:universalOwnerChanger.noName", ChatFormatting.RED);
			return InteractionResult.FAIL;
		}

		if (isDefault) {
			if (!ConfigHandler.allowBlockClaim) {
				message(player, "messages.securitycraft:universalOwnerChanger.noBlockClaiming", ChatFormatting.RED);
				return InteractionResult.FAIL;
			}

			newOwner = player.getName().getString();
		}

		//a player who is not online is saved by name only, and owns the block by that name
		String newOwnerUUID = PlayerUtils.isPlayerOnline(newOwner) ? PlayerUtils.getPlayerFromName(newOwner).getUUID().toString() : Owner.DEFAULT_OWNER_UUID;

		ownable.setOwner(newOwner, newOwnerUUID);
		ownable.onOwnerChanged(state, level, pos, player, previousOwner, ownable.getOwner()); //e.g. switches a reinforced lever off, so it can't keep the previous owner's door open
		level.sendBlockUpdated(pos, state, state, 3);

		if (state.getBlock() instanceof DoorBlock && level.getBlockEntity(pos.above()) instanceof IOwnable upperOwnable) {
			upperOwnable.setOwner(newOwner, newOwnerUUID);
			level.sendBlockUpdated(pos.above(), level.getBlockState(pos.above()), level.getBlockState(pos.above()), 3);
		}

		//the new owner should not inherit the previous one's modules, so they are handed back to the world
		if (level.getBlockEntity(pos) instanceof IModuleInventory inv) {
			for (ModuleType moduleType : inv.getInsertedModules()) {
				ItemStack moduleStack = inv.getModule(moduleType);

				inv.removeModule(moduleType, false);
				Block.popResource(level, pos, moduleStack);
			}
		}

		PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.UNIVERSAL_OWNER_CHANGER.getDescriptionId()), Utils.localize("messages.securitycraft:universalOwnerChanger.changed", newOwner), ChatFormatting.GREEN);
		return InteractionResult.SUCCESS;
	}

	private void message(Player player, String key, ChatFormatting color) {
		PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.UNIVERSAL_OWNER_CHANGER.getDescriptionId()), Utils.localize(key), color);
	}
}
