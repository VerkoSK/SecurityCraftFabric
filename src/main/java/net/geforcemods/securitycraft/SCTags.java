package net.geforcemods.securitycraft;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class SCTags {
	private SCTags() {}

	public static class Blocks {
		private Blocks() {}

		public static final TagKey<Block> REINFORCED_COBWEB = tag("reinforced/cobweb");
		public static final TagKey<Block> REINFORCED_DIRT = tag("reinforced/dirt");
		public static final TagKey<Block> REINFORCED_ICE = tag("reinforced/ice");
		public static final TagKey<Block> REINFORCED_NYLIUM = tag("reinforced/nylium");
		public static final TagKey<Block> REINFORCED_SAND = tag("reinforced/sand");
		public static final TagKey<Block> REINFORCED_WOODEN_SHELVES = tag("reinforced/wooden_shelves");
		public static final TagKey<Block> SUSPICIOUS_MINES = tag("suspicious_mines");

		private static TagKey<Block> tag(String name) {
			return TagKey.create(Registries.BLOCK, SCContent.id(name));
		}
	}

	public static class Items {
		private Items() {}

		public static final TagKey<Item> CAN_INTERACT_WITH_DOORS = tag("can_interact_with_doors");
		public static final TagKey<Item> KEYCARD_HOLDER_CAN_HOLD = tag("keycard_holder_can_hold");

		private static TagKey<Item> tag(String name) {
			return TagKey.create(Registries.ITEM, SCContent.id(name));
		}
	}
}
