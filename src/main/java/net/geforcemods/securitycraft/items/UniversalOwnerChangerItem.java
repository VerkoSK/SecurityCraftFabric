package net.geforcemods.securitycraft.items;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IBlockMine;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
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

			if (!(stack.getItem() instanceof UniversalOwnerChangerItem changer))
				return InteractionResult.PASS;

			if (level.isClientSide()) {
				BlockPos pos = hitResult.getBlockPos();
				BlockState state = level.getBlockState(pos);

				if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER)
					pos = pos.below();

				return level.getBlockEntity(pos) instanceof IOwnable ? InteractionResult.SUCCESS : InteractionResult.PASS;
			}

			return changer.changeOwner(stack, new UseOnContext(player, hand, hitResult));
		});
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

		if (!stack.has(DataComponents.CUSTOM_NAME) && !isDefault) {
			message(player, "messages.securitycraft:universalOwnerChanger.noName", ChatFormatting.RED);
			return InteractionResult.FAIL;
		}

		if (isDefault) {
			if (!ConfigHandler.allowBlockClaim) {
				message(player, "messages.securitycraft:universalOwnerChanger.noBlockClaiming", ChatFormatting.RED);
				return InteractionResult.FAIL;
			}

			if (!stack.has(DataComponents.CUSTOM_NAME))
				newOwner = player.getName().getString();
		}

		//falling back to the default-owner UUID here (as if newOwner were unset) would silently strip the block's
		//protection instead of transferring it, since Owner#owns() treats that UUID as "unowned" - so an unresolvable
		//name must fail instead of resolving to that sentinel
		java.util.Optional<String> resolvedUUID = PlayerUtils.resolveUUID(newOwner);

		if (resolvedUUID.isEmpty()) {
			PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.UNIVERSAL_OWNER_CHANGER.getDescriptionId()), Utils.localize("messages.securitycraft:universalOwnerChanger.unknownPlayer", newOwner), ChatFormatting.RED);
			return InteractionResult.FAIL;
		}

		ownable.setOwner(newOwner, resolvedUUID.get());
		if (ownable instanceof net.geforcemods.securitycraft.api.OwnableBlockEntity ownableBe)
			ownableBe.onOwnerChanged(state, level, pos, player, previousOwner, ownable.getOwner()); //e.g. switches a reinforced lever off, so it can't keep the previous owner's door open
		level.sendBlockUpdated(pos, state, state, 3);

		if (state.getBlock() instanceof DoorBlock && level.getBlockEntity(pos.above()) instanceof IOwnable upperOwnable) {
			upperOwnable.setOwner(newOwner, resolvedUUID.get());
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
