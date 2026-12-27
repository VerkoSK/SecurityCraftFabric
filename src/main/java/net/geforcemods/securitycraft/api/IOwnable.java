package net.geforcemods.securitycraft.api;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

/** Anything (block entity) that can be owned by a player. */
public interface IOwnable {
	Owner getOwner();

	void setOwner(String name, String uuid);

	default boolean isOwnedBy(Player player) {
		return player != null && isOwnedBy(new Owner(player));
	}

	/** @return true if the owner should be invalidated when changed by the Universal Owner Changer. */
	default boolean needsValidation() {
		return false;
	}

	/** Called when this is validated. */
	default void onValidate() {}

	default void onOwnerChanged(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, Player player, Owner oldOwner, Owner newOwner) {
		if (needsValidation()) {
			getOwner().setValidated(false);

			if (player != null)
				net.geforcemods.securitycraft.util.PlayerUtils.sendMessageToPlayer(player, net.geforcemods.securitycraft.util.Utils.localize(net.geforcemods.securitycraft.SCContent.UNIVERSAL_OWNER_CHANGER.getDescriptionId()), net.geforcemods.securitycraft.util.Utils.localize("messages.securitycraft:universalOwnerChanger.ownerInvalidated"), net.minecraft.ChatFormatting.GREEN);
		}

		if (this instanceof LinkableBlockEntity linkable)
			linkable.propagate(new ILinkedAction.OwnerChanged(getOwner()), linkable);

		if (this instanceof net.minecraft.world.level.block.entity.BlockEntity be)
			be.setChanged();
	}

	/** Incognito-mask isn't ported, so {@code ignoreMask} has no effect; kept for upstream-signature parity. */
	default boolean isOwnedBy(Player player, boolean ignoreMask) {
		return isOwnedBy(player);
	}

	default boolean isOwnedBy(Entity entity) {
		return entity instanceof Player player && isOwnedBy(player);
	}

	default boolean isOwnedBy(Owner otherOwner) {
		return getOwner().isTreatedTheSameAs(otherOwner);
	}

	/** Whether this ownable ignores its owner (owner is not exempt from its effects). */
	default boolean ignoresOwner() {
		return false;
	}

	/** Whether an ownable entity (e.g. a tamed pet) belongs to the same owner or team as this. */
	default boolean allowsOwnableEntity(OwnableEntity entity) {
		Owner beOwner = getOwner();
		net.minecraft.world.entity.EntityReference<net.minecraft.world.entity.LivingEntity> ownerReference = entity.getOwnerReference();

		return ownerReference != null && (ownerReference.getUUID().toString().equals(beOwner.getUUID()) || net.geforcemods.securitycraft.util.TeamUtils.areOnSameTeam(beOwner, new Owner(entity.getOwner())));
	}
}
