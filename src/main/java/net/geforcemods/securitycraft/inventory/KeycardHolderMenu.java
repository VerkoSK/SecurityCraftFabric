package net.geforcemods.securitycraft.inventory;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SCTags;
import net.geforcemods.securitycraft.items.KeycardHolderItem;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.Slot.Section;
import net.minecraft.world.item.ItemStack;

/** 5 keycard slots backed by a Keycard Holder's data component, plus the player's inventory. Matches upstream's layout. */
public class KeycardHolderMenu extends AbstractContainerMenu {
	private final KeycardHolderContainer inventory;

	public KeycardHolderMenu(int windowId, Inventory playerInventory) {
		this(windowId, playerInventory, PlayerUtils.getItemStackFromAnyHand(playerInventory.player, SCContent.KEYCARD_HOLDER));
	}

	public KeycardHolderMenu(int windowId, Inventory playerInventory, ItemStack holder) {
		super(SCContent.KEYCARD_HOLDER_MENU, windowId);
		inventory = new KeycardHolderContainer(holder);
		inventory.setMenu(this);

		for (int i = 0; i < KeycardHolderItem.SLOTS; i++) {
			addSlot(new Slot(inventory, i, 44 + i * 18, 20, Section.HOTBAR) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return stack.is(SCTags.Items.KEYCARD_HOLDER_CAN_HOLD);
				}
			});
		}

		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 9; j++) {
				addSlot(new Slot(playerInventory, 9 + j + i * 9, 8 + j * 18, 51 + i * 18, Section.INVENTORY));
			}
		}

		for (int i = 0; i < 9; i++) {
			addSlot(new Slot(playerInventory, i, 8 + i * 18, 109, Section.HOTBAR));
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack slotStackCopy = ItemStack.EMPTY;
		Slot slot = slots.get(index);
		int size = inventory.getContainerSize();

		if (slot.hasItem()) {
			ItemStack slotStack = slot.getItem();

			slotStackCopy = slotStack.copy();

			if (index < size) {
				if (!moveItemStackTo(slotStack, size, size + 36, true))
					return ItemStack.EMPTY;

				slot.onQuickCraft(slotStack, slotStackCopy);
			}
			else if (!moveItemStackTo(slotStack, 0, size, false))
				return ItemStack.EMPTY;

			if (slotStack.getCount() == 0)
				slot.set(ItemStack.EMPTY);
			else
				slot.setChanged();

			if (slotStack.getCount() == slotStackCopy.getCount())
				return ItemStack.EMPTY;

			slot.onTake(player, slotStack);
			broadcastChanges();
		}

		return slotStackCopy;
	}

	@Override
	public void clicked(int slot, int dragType, ContainerInput clickType, Player player) {
		if (!(slot >= 0 && getSlot(slot) != null && getSlot(slot).getItem().getItem() == SCContent.KEYCARD_HOLDER))
			super.clicked(slot, dragType, clickType, player);
	}

	@Override
	public boolean stillValid(Player player) {
		return !PlayerUtils.getItemStackFromAnyHand(player, SCContent.KEYCARD_HOLDER).isEmpty();
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		inventory.stopOpen(player);
	}
}
