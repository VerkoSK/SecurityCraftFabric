package net.geforcemods.securitycraft.items;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.PasscodeProtected;
import net.geforcemods.securitycraft.network.NetworkHandler;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Right-click a passcode-protected block you own to open its set-passcode screen and change the code. Ported from the
 * upstream item; the briefcase branch is dropped (this port has no briefcase).
 */
public class UniversalKeyChangerItem extends Item {
	public UniversalKeyChangerItem(Item.Properties properties) {
		super(properties);
	}

	/** Fabric replacement for Forge's {@code onItemUseFirst} - fires before the block's own use handler. */
	public static void registerUseCallback() {
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			ItemStack stack = player.getItemInHand(hand);

			if (player.isSpectator() || !(stack.getItem() instanceof UniversalKeyChangerItem))
				return InteractionResult.PASS;

			BlockPos pos = hitResult.getBlockPos();
			BlockState state = level.getBlockState(pos);

			if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER)
				pos = pos.below();

			if (!(level.getBlockEntity(pos) instanceof PasscodeProtected passcode))
				return InteractionResult.PASS;

			if (level.isClientSide())
				return InteractionResult.SUCCESS;

			if (!(player instanceof ServerPlayer serverPlayer))
				return InteractionResult.SUCCESS;

			if ((passcode instanceof IOwnable ownable ? ownable.isOwnedBy(serverPlayer) : passcode.getOwner().isOwner(serverPlayer)) || serverPlayer.isCreative()) {
				NetworkHandler.openKeyChangerScreen(serverPlayer, pos);
				return InteractionResult.SUCCESS;
			}

			//telling the player that the block is not theirs would give a disguised block away
			if (IDisguisable.getShownState(level.getBlockEntity(pos)).filter(shownState -> !(shownState.getBlock() instanceof IDisguisable)).isEmpty()) {
				PlayerUtils.sendMessageToPlayer(serverPlayer, Utils.localize(SCContent.UNIVERSAL_KEY_CHANGER.getDescriptionId()), Utils.localize("messages.securitycraft:notOwned", PlayerUtils.getOwnerComponent(passcode.getOwner())), ChatFormatting.RED);
				return InteractionResult.FAIL;
			}

			return InteractionResult.PASS;
		});
	}
}
