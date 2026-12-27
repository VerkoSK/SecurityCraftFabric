package net.geforcemods.securitycraft.misc;

import java.util.List;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedButtonBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedFenceGateBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPressurePlateBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedTrapdoorBlock;
import net.geforcemods.securitycraft.items.SCManualItem;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/**
 * Builds {@link SCManualItem#PAGES} explicitly, in upstream's manual order. Upstream instead reflects over
 * {@code @HasManualPage}-annotated {@code SCContent} fields (see {@code SecurityCraft#collectSCContentData}); this
 * port's {@code SCContent} carries no such annotations, so the page list is spelled out here by hand, limited to the
 * content this port actually registers.
 */
public class ManualPage {
	private ManualPage() {}

	public static void register() {
		//pages in upstream's field-declaration order
		add(SCContent.ALARM.asItem());
		add(SCContent.BLOCK_CHANGE_DETECTOR.asItem());
		add(SCContent.BOUNCING_BETTY.asItem());
		add(SCContent.CAGE_TRAP.asItem());
		add(SCContent.CLAYMORE.asItem());
		add(SCContent.FLOOR_TRAP.asItem());
		add(SCContent.FRAME.asItem());
		add(SCContent.IMS.asItem());
		add(SCContent.INVENTORY_SCANNER.asItem());
		add(SCContent.ELECTRIFIED_IRON_FENCE.asItem());
		add(SCContent.KEYCARD_LOCK.asItem());
		add(SCContent.KEYCARD_READER.asItem());
		add(SCContent.KEYPAD.asItem(), "", true);
		add(SCContent.KEYPAD_BARREL.asItem(), "", true);
		add(SCContent.KEYPAD_CHEST.asItem(), "", true);
		add(SCContent.KEYPAD_TRAPDOOR.asItem(), "", true);
		add(SCContent.KEYPAD_FURNACE.asItem(), "", true);
		add(SCContent.KEYPAD_SMOKER.asItem(), "", true);
		add(SCContent.KEYPAD_BLAST_FURNACE.asItem(), "", true);
		add(SCContent.LASER_BLOCK.asItem());
		add(SCContent.MOTION_ACTIVATED_LIGHT.asItem());
		add(SCContent.PANIC_BUTTON.asItem());
		add(SCContent.PORTABLE_RADAR.asItem());
		add(SCContent.PROJECTOR.asItem());
		add(SCContent.PROTECTO.asItem());
		add(SCContent.ELECTRIFIED_IRON_FENCE_GATE.asItem());
		add(SCContent.RETINAL_SCANNER.asItem());
		add(SCContent.SCANNER_TRAPDOOR.asItem());
		add(SCContent.SECURE_TRADING_STATION.asItem());
		add(SCContent.SECURITY_CAMERA.asItem());
		add(SCContent.TRACK_MINE.asItem());
		add(SCContent.TROPHY_SYSTEM.asItem());
		add(SCContent.USERNAME_LOGGER.asItem());
		add(SCContent.MINE.asItem());

		//block mines, minus the furnace mines and the track mine
		addGroup(PageGroup.BLOCK_MINES, List.of(
				SCContent.STONE_MINE, SCContent.DEEPSLATE_MINE, SCContent.COBBLED_DEEPSLATE_MINE, SCContent.DIRT_MINE, SCContent.COBBLESTONE_MINE,
				SCContent.SAND_MINE, SCContent.GRAVEL_MINE, SCContent.NETHERRACK_MINE, SCContent.END_STONE_MINE, SCContent.COAL_MINE,
				SCContent.DEEPSLATE_COAL_MINE, SCContent.IRON_MINE, SCContent.DEEPSLATE_IRON_MINE, SCContent.GOLD_MINE, SCContent.DEEPSLATE_GOLD_MINE,
				SCContent.COPPER_MINE, SCContent.DEEPSLATE_COPPER_MINE, SCContent.REDSTONE_MINE, SCContent.DEEPSLATE_REDSTONE_MINE, SCContent.EMERALD_MINE,
				SCContent.DEEPSLATE_EMERALD_MINE, SCContent.LAPIS_MINE, SCContent.DEEPSLATE_LAPIS_MINE, SCContent.DIAMOND_MINE, SCContent.DEEPSLATE_DIAMOND_MINE,
				SCContent.NETHER_GOLD_MINE, SCContent.QUARTZ_MINE, SCContent.ANCIENT_DEBRIS_MINE, SCContent.GILDED_BLACKSTONE_MINE,
				SCContent.SUSPICIOUS_SAND_MINE, SCContent.SUSPICIOUS_GRAVEL_MINE, SCContent.CREAKING_HEART_MINE));
		addGroup(PageGroup.FURNACE_MINES, List.of(SCContent.FURNACE_MINE, SCContent.SMOKER_MINE, SCContent.BLAST_FURNACE_MINE));
		addGroup(PageGroup.REINFORCED, SCContent.REINFORCED_BLOCKS.stream()
				.filter(block -> block != SCContent.REINFORCED_BY_NAME.get("reinforced_lever"))
				.filter(block -> block != SCContent.REINFORCED_BY_NAME.get("reinforced_hopper"))
				.filter(block -> block != SCContent.REINFORCED_CHISELED_BOOKSHELF)
				.filter(block -> !(block instanceof ReinforcedButtonBlock || block instanceof ReinforcedPressurePlateBlock || block instanceof ReinforcedFenceGateBlock || block instanceof ReinforcedTrapdoorBlock))
				.toList());
		add(SCContent.REINFORCED_BY_NAME.get("reinforced_hopper").asItem());
		add(SCContent.REINFORCED_BY_NAME.get("reinforced_lever").asItem());
		addGroup(PageGroup.BUTTONS, SCContent.REINFORCED_BLOCKS.stream().filter(ReinforcedButtonBlock.class::isInstance).toList());
		addGroup(PageGroup.PRESSURE_PLATES, SCContent.REINFORCED_BLOCKS.stream().filter(ReinforcedPressurePlateBlock.class::isInstance).toList());
		add(SCContent.REINFORCED_BY_NAME.get("reinforced_iron_trapdoor").asItem(), "", true);
		add(SCContent.REINFORCED_CHISELED_BOOKSHELF.asItem());
		addGroup(PageGroup.FENCE_GATES, SCContent.REINFORCED_BLOCKS.stream().filter(ReinforcedFenceGateBlock.class::isInstance).toList());
		add(SCContent.CRYSTAL_QUARTZ.asItem());
		add(SCContent.CAMERA_MONITOR);
		add(SCContent.CODEBREAKER);
		add(SCContent.CRYSTAL_QUARTZ_ITEM);
		add(SCContent.FAKE_LAVA_BUCKET, "", true);
		add(SCContent.FAKE_WATER_BUCKET, "", true);
		add(SCContent.KEYCARD_HOLDER);
		addGroupItems(PageGroup.KEYCARDS, List.of(SCContent.KEYCARD_LV1, SCContent.KEYCARD_LV2, SCContent.KEYCARD_LV3, SCContent.KEYCARD_LV4, SCContent.KEYCARD_LV5));
		//the key panel gets one page, for its item; SCContent.KEY_PANEL is the block, which has no item of its own
		add(SCContent.KEY_PANEL_ITEM);
		add(SCContent.KEYPAD_DOOR.asItem());
		add(SCContent.LENS);
		add(SCContent.LIMITED_USE_KEYCARD);
		add(SCContent.REINFORCED_DOOR.asItem());
		add(SCContent.MINE_REMOTE_ACCESS_TOOL);
		add(SCContent.REMOTE_ACCESS_SENTRY);
		add(SCContent.RIFT_STABILIZER_ITEM);
		add(SCContent.SCANNER_DOOR.asItem());
		add(SCContent.SC_MANUAL);
		addGroupItems(PageGroup.SECRET_SIGNS, SCContent.SECRET_SIGN_ITEMS.stream().map(ItemLike::asItem).filter(item -> !(item instanceof HangingSignItem)).toList());
		addGroupItems(PageGroup.SECRET_HANGING_SIGNS, SCContent.SECRET_SIGN_ITEMS.stream().map(ItemLike::asItem).filter(HangingSignItem.class::isInstance).toList());
		add(SCContent.SENTRY, "Henzoid", false);
		add(SCContent.TASER);
		add(SCContent.UNIVERSAL_BLOCK_MODIFIER);
		addGroupItems(PageGroup.BLOCK_REINFORCERS, List.of(SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL1, SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL2, SCContent.UNIVERSAL_BLOCK_REINFORCER_LVL3));
		add(SCContent.UNIVERSAL_BLOCK_REMOVER);
		add(SCContent.UNIVERSAL_KEY_CHANGER);
		add(SCContent.UNIVERSAL_OWNER_CHANGER);
		add(SCContent.WIRE_CUTTERS);
		add(SCContent.DENYLIST_MODULE);
		add(SCContent.DISGUISE_MODULE);
		add(SCContent.HARMING_MODULE);
		add(SCContent.REDSTONE_MODULE);
		add(SCContent.SMART_MODULE);
		add(SCContent.STORAGE_MODULE);
		add(SCContent.ALLOWLIST_MODULE);
		add(SCContent.SPEED_MODULE);
	}

	private static void add(Item item) {
		add(item, "", false);
	}

	private static void add(Item item, String designedBy, boolean hasRecipeDescription) {
		SCManualItem.PAGES.add(new SCManualPage(item, PageGroup.NONE, title(item), helpInfo(item.getDescriptionId()), designedBy, hasRecipeDescription));
	}

	private static void addGroup(PageGroup group, List<Block> blocks) {
		addGroupItems(group, blocks.stream().map(Block::asItem).toList());
	}

	private static void addGroupItems(PageGroup group, List<Item> items) {
		//1.21.2+ forbids air in an Ingredient; a block registered without its item would otherwise crash the manual
		items = items.stream().filter(item -> item != net.minecraft.world.item.Items.AIR).toList();

		if (items.isEmpty())
			return;

		group.setItems(Ingredient.of(items.stream()));
		SCManualItem.PAGES.add(new SCManualPage(items.get(0), group, Utils.localize(group.getTitle()), Utils.localize("help." + group.getSpecialInfoKey()), "", false));
	}

	private static Component title(Item item) {
		return Utils.localize(item.getDescriptionId());
	}

	//mirrors upstream's SecurityCraft#collectSCContentData key derivation: "help." + descriptionId.substring(5) + ".info"
	private static Component helpInfo(String descriptionId) {
		return Utils.localize(("help." + descriptionId.substring(5) + ".info").replace("..", "."));
	}
}
