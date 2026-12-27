package net.geforcemods.securitycraft.api;

import net.geforcemods.securitycraft.components.CodebreakerData;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.items.CodebreakerItem;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Marks a block entity as hackable with the Codebreaker. Ported from upstream's {@code ICodebreakable}; the port has no
 * NBT tags on 1.21.1, so the last use and its outcome live in a data component on the codebreaker stack
 * ({@link SCContent#CODEBREAKER_DATA}).
 */
public interface Codebreakable {
	/** Checked before any attempt: return false to abort silently (or after sending your own message). */
	boolean shouldAttemptCodebreak(Player player);

	/** Called once the code has been successfully broken. */
	void useCodebreaker(Player player);

	/**
	 * Runs a full codebreaking attempt: owner/creative checks, cooldown, the random roll, durability damage and player
	 * feedback.
	 *
	 * @return true if the code was broken
	 */
	default boolean handleCodebreaking(Player player, InteractionHand hand) {
		ItemStack codebreaker = player.getItemInHand(hand);

		if (!codebreaker.is(SCContent.CODEBREAKER))
			return false;

		double chance = CodebreakerItem.getSuccessChance(codebreaker);

		if (chance < 0.0D) {
			PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.CODEBREAKER.getDescriptionId()), Utils.localize("messages.securitycraft:codebreakerDisabled"), ChatFormatting.RED);
			return true;
		}

		if (!shouldAttemptCodebreak(player))
			return false;

		boolean canBypass = player.isCreative() || player.isSpectator();

		if (this instanceof IOwnable ownable && ownable.isOwnedBy(player) && !canBypass) {
			PlayerUtils.sendMessageToPlayer(player, Utils.localize(SCContent.CODEBREAKER.getDescriptionId()), Utils.localize("messages.securitycraft:codebreaker.owned"), ChatFormatting.RED);
			return false;
		}

		if (!canBypass && codebreaker.getOrDefault(SCContent.CODEBREAKER_DATA, CodebreakerData.DEFAULT).wasRecentlyUsed())
			return false;

		boolean isSuccessful = canBypass || player.getRandom().nextDouble() < chance;

		if (!canBypass)
			codebreaker.hurtAndBreak(1, player, hand);

		codebreaker.set(SCContent.CODEBREAKER_DATA, new CodebreakerData(System.currentTimeMillis(), isSuccessful));

		if (isSuccessful)
			useCodebreaker(player);
		else {
			PlayerUtils.sendMessageToPlayer(player, Component.translatable(SCContent.CODEBREAKER.getDescriptionId()), Utils.localize("messages.securitycraft:codebreaker.failed"), ChatFormatting.RED);
			return false;
		}

		return true;
	}
}
