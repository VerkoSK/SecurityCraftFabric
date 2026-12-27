package net.geforcemods.securitycraft.misc;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

/** The brewing recipes for the fake liquid buckets: a bucket in a bottle slot and a potion as the ingredient */
public final class FakeLiquidBrewing {
	private FakeLiquidBrewing() {}

	public static boolean isInput(ItemStack stack) {
		return stack.is(Items.WATER_BUCKET) || stack.is(Items.LAVA_BUCKET);
	}

	public static boolean isIngredient(ItemStack stack) {
		return isPotion(stack, Potions.HARMING, Potions.STRONG_HARMING) || isPotion(stack, Potions.HEALING, Potions.STRONG_HEALING);
	}

	public static ItemStack getOutput(ItemStack input, ItemStack ingredient) {
		if (input.is(Items.WATER_BUCKET) && isPotion(ingredient, Potions.HARMING, Potions.STRONG_HARMING))
			return new ItemStack(SCContent.FAKE_WATER_BUCKET);
		else if (input.is(Items.LAVA_BUCKET) && isPotion(ingredient, Potions.HEALING, Potions.STRONG_HEALING))
			return new ItemStack(SCContent.FAKE_LAVA_BUCKET);

		return ItemStack.EMPTY;
	}

	private static boolean isPotion(ItemStack stack, Holder<Potion> normalPotion, Holder<Potion> strongPotion) {
		if (!stack.is(Items.POTION) && !stack.is(Items.SPLASH_POTION) && !stack.is(Items.LINGERING_POTION))
			return false;

		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);

		return new PotionContents(normalPotion).equals(contents) || new PotionContents(strongPotion).equals(contents);
	}
}
