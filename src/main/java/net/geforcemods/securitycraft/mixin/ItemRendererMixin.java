package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blocks.mines.BaseFullMineBlock;
import net.geforcemods.securitycraft.blocks.mines.CreakingHeartMineBlock;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Only the holder may see that a block mine is one: the item model with the red overlay is used in GUIs and in first person,
 * everywhere else the mine item is drawn with the item model of the block it imitates (the original's BlockMineModel).
 */
@Mixin(ItemRenderer.class)
public class ItemRendererMixin {
	@Shadow
	@Final
	private ItemModelShaper itemModelShaper;

	@ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
	private BakedModel securitycraft$hideBlockMine(BakedModel model, ItemStack stack, ItemDisplayContext context) {
		if (context == ItemDisplayContext.GUI || context.firstPerson() || !(stack.getItem() instanceof BlockItem item))
			return model;

		Block block = item.getBlock();
		//the original leaves the netherrack and end stone mines out of its list, so they keep the overlay
		Block imitated = block instanceof BaseFullMineBlock mine && block != SCContent.NETHERRACK_MINE && block != SCContent.END_STONE_MINE ? mine.getBlockDisguisedAs() : null;

		if (block instanceof CreakingHeartMineBlock)
			imitated = Blocks.CREAKING_HEART;

		return imitated == null ? model : itemModelShaper.getItemModel(BuiltInRegistries.ITEM.getKey(imitated.asItem()));
	}
}
