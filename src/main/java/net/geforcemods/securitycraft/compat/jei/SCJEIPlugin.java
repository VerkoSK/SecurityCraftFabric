package net.geforcemods.securitycraft.compat.jei;

import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.types.IRecipeType.JeiRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.screen.BlockChangeDetectorScreen;
import net.geforcemods.securitycraft.screen.BlockReinforcerScreen;
import net.geforcemods.securitycraft.screen.CustomizeBlockScreen;
import net.geforcemods.securitycraft.screen.DisguiseModuleScreen;
import net.geforcemods.securitycraft.screen.InventoryScannerScreen;
import net.geforcemods.securitycraft.screen.ProjectorScreen;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * JEI integration. The keypad has no crafting recipe (it is made by converting a Frame with a Key Panel),
 * so looking it up in JEI shows an information page explaining that, exactly like the original mod.
 *
 * <p>On Fabric this class must be registered via the {@code jei_mod_plugin} entrypoint in fabric.mod.json —
 * the {@code @JeiPlugin} annotation alone is only scanned on (Neo)Forge.
 */
@JeiPlugin
public class SCJEIPlugin implements IModPlugin {
	public static final IRecipeType<ReinforcerRecipe> VTS = new JeiRecipeType<>(SecurityCraft.resLoc("vanilla_to_securitycraft"), ReinforcerRecipe.class);
	public static final IRecipeType<ReinforcerRecipe> STV = new JeiRecipeType<>(SecurityCraft.resLoc("securitycraft_to_vanilla"), ReinforcerRecipe.class);

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		for (Item item : new Item[] {
				SCContent.KEYPAD.asItem(), SCContent.KEYPAD_CHEST.asItem(), SCContent.KEYPAD_FURNACE.asItem(), SCContent.KEYPAD_SMOKER.asItem(), SCContent.KEYPAD_BLAST_FURNACE.asItem(), SCContent.KEYPAD_TRAPDOOR.asItem()
		}) {
			registration.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK, Utils.localize("gui.securitycraft:scManual.recipe." + BuiltInRegistries.ITEM.getKey(item).getPath()));
		}

		List<ReinforcerRecipe> reinforcing = new ArrayList<>();
		List<ReinforcerRecipe> unreinforcing = new ArrayList<>();

		for (Block block : BuiltInRegistries.BLOCK) {
			Block reinforced = SCContent.reinforcedCounterpart(block);
			Block vanilla = SCContent.vanillaCounterpart(block);

			if (reinforced != null && block.asItem() != Items.AIR && reinforced.asItem() != Items.AIR)
				reinforcing.add(new ReinforcerRecipe(block, reinforced));

			if (vanilla != null && block.asItem() != Items.AIR && vanilla.asItem() != Items.AIR)
				unreinforcing.add(new ReinforcerRecipe(vanilla, block));
		}

		registration.addRecipes(VTS, reinforcing);
		registration.addRecipes(STV, unreinforcing);
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(new VanillaToSecurityCraftCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new SecurityCraftToVanillaCategory(registration.getJeiHelpers().getGuiHelper()));
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		ItemStack reinforcer2 = new ItemStack(SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL2);
		ItemStack reinforcer3 = new ItemStack(SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL3);

		registration.addCraftingStation(RecipeTypes.SMELTING, new ItemStack(SCContent.KEYPAD_FURNACE));
		registration.addCraftingStation(RecipeTypes.SMOKING, new ItemStack(SCContent.KEYPAD_SMOKER));
		registration.addCraftingStation(RecipeTypes.BLASTING, new ItemStack(SCContent.KEYPAD_BLAST_FURNACE));
		registration.addCraftingStation(VTS, new ItemStack(SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL1), reinforcer2, reinforcer3);
		registration.addCraftingStation(STV, reinforcer2, reinforcer3);
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		registration.addGuiContainerHandler(BlockChangeDetectorScreen.class, new SlotMover<>());
		registration.addGuiContainerHandler(BlockReinforcerScreen.class, new SlotMover<>());
		registration.addGuiContainerHandler(CustomizeBlockScreen.class, new SlotMover<>());
		registration.addGuiContainerHandler(DisguiseModuleScreen.class, new SlotMover<>());
		registration.addGuiContainerHandler(ProjectorScreen.class, new SlotMover<>());
		registration.addGhostIngredientHandler(InventoryScannerScreen.class, new InventoryScannerGhostIngredientHandler());
	}

	@Override
	public Identifier getPluginUid() {
		return SCContent.id("jei_plugin");
	}
}
