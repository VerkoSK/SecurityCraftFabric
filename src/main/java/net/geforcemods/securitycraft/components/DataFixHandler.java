package net.geforcemods.securitycraft.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.serialization.Dynamic;

import net.minecraft.util.datafix.fixes.ItemStackComponentizationFix;
import net.minecraft.util.datafix.fixes.References;

/**
 * Lets the game's data fixer see the items stored in SecurityCraft's block entities and entities, and turns the item tags
 * used before data components existed into the components that replaced them.
 */
public class DataFixHandler {
	private static final Set<String> KEYCARDS = Set.of("securitycraft:keycard_lv1", "securitycraft:keycard_lv2", "securitycraft:keycard_lv3", "securitycraft:keycard_lv4", "securitycraft:keycard_lv5", "securitycraft:limited_use_keycard");
	private static final Set<String> REINFORCERS = Set.of("securitycraft:universal_block_reinforcer_lvl2", "securitycraft:universal_block_reinforcer_lvl3");
	private static final Set<String> LIST_MODULES = Set.of("securitycraft:blacklist_module", "securitycraft:whitelist_module");
	private static final String[] ONLY_MODULES = {
			"keypad", "laser_block", "abstract", "electrified_fence_and_gate", "reinforced_door", "keypad_door", "keypad_trapdoor", "retinal_scanner", "scanner_door", "scanner_trapdoor", "keycard_reader", "keycard_lock", "reinforced_observer", "reinforced_moving_piston", "reinforced_cauldron", "mine", "bouncing_betty", "ims", "track_mine", "creaking_heart_mine", "portable_radar", "disguisable", "cage_trap", "floor_trap", "protecto", "reinforced_iron_bars", "key_panel", "keypad_frame", "motion_light", "alarm", "username_logger", "rift_stabilizer", "secret_sign", "secret_hanging_sign"
	};
	private static final String[] ITEMS_AND_MODULES = {
			"keypad_chest", "keypad_barrel", "keypad_furnace", "keypad_smoker", "keypad_blast_furnace", "reinforced_hopper", "reinforced_dispenser", "reinforced_dropper", "reinforced_chiseled_bookshelf", "reinforced_shelf", "secure_trading_station"
	};

	private DataFixHandler() {}

	public static void registerBlockEntities(Schema schema, Map<String, Supplier<TypeTemplate>> map) {
		for (String type : ONLY_MODULES) {
			schema.register(map, "securitycraft:" + type, () -> DSL.optionalFields("Modules", items(schema)));
		}

		for (String type : ITEMS_AND_MODULES) {
			schema.register(map, "securitycraft:" + type, () -> DSL.optionalFields("Items", items(schema), "Modules", items(schema)));
		}

		schema.register(map, "securitycraft:inventory_scanner", () -> DSL.optionalFields("Items", items(schema), "Modules", items(schema), "lens", items(schema)));
		schema.register(map, "securitycraft:trophy_system", () -> DSL.optionalFields("Modules", items(schema), "lens", items(schema)));
		//these two held their lens in a list before it became a single item
		schema.register(map, "securitycraft:claymore", () -> DSL.optionalFields("Modules", items(schema), "lens", DSL.or(item(schema), items(schema))));
		schema.register(map, "securitycraft:security_camera", () -> DSL.optionalFields("Modules", items(schema), "lens", DSL.or(item(schema), items(schema))));
		//@formatter:off
		schema.register(map, "securitycraft:laser_block", () -> DSL.allWithRemainder(
				DSL.optional(DSL.field("Modules", items(schema))),
				DSL.optional(DSL.field("lens0", item(schema))),
				DSL.optional(DSL.field("lens1", item(schema))),
				DSL.optional(DSL.field("lens2", item(schema))),
				DSL.optional(DSL.field("lens3", item(schema))),
				DSL.optional(DSL.field("lens4", item(schema))),
				DSL.optional(DSL.field("lens5", item(schema)))));
		//@formatter:on
		schema.register(map, "securitycraft:reinforced_lectern", () -> DSL.optionalFields("Book", item(schema), "Modules", items(schema)));
		schema.register(map, "securitycraft:block_change_detector", () -> DSL.optionalFields("filter", item(schema), "Modules", items(schema), "entries", DSL.list(DSL.optionalFields("state", References.BLOCK_STATE.in(schema)))));
		schema.register(map, "securitycraft:projector", () -> DSL.optionalFields("storedItem", item(schema), "Modules", items(schema), "SavedState", References.BLOCK_STATE.in(schema)));
		schema.register(map, "securitycraft:brushable_mine", () -> DSL.optionalFields("item", item(schema)));
	}

	public static void registerEntities(Schema schema, Map<String, Supplier<TypeTemplate>> map) {
		schema.registerSimple(map, "securitycraft:bouncingbetty");
		schema.registerSimple(map, "securitycraft:imsbomb");
		schema.registerSimple(map, "securitycraft:securitycamera");
		schema.register(map, "securitycraft:sentry", () -> DSL.optionalFields("InstalledWhitelist", item(schema), "InstalledModule", item(schema)));
		schema.registerSimple(map, "securitycraft:bullet");
	}

	/** The item tag entries that hold other items: the disguise module's block and the keycard holder's cards. */
	public static List<com.mojang.datafixers.util.Pair<String, TypeTemplate>> itemTagFields(Schema schema) {
		return List.of(
				com.mojang.datafixers.util.Pair.of("SavedBlock", item(schema)),
				com.mojang.datafixers.util.Pair.of("securitycraft:keycards", DSL.optionalFields("items", items(schema))));
	}

	public static void fix(ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic) {
		if (stack.is(KEYCARDS))
			fixKeycard(stack, dynamic);

		if (stack.is("securitycraft:keycard_holder"))
			fixKeycardHolder(stack, dynamic);

		if (stack.is("securitycraft:codebreaker"))
			fixCodebreaker(stack, dynamic);

		if (stack.is("securitycraft:camera_monitor"))
			fixCameraMonitor(stack, dynamic);

		if (stack.is("securitycraft:remote_access_mine"))
			fixMineRemoteAccessTool(stack, dynamic);

		if (stack.is("securitycraft:remote_access_sentry"))
			fixSentryRemoteAccessTool(stack, dynamic);

		if (stack.is(REINFORCERS) && stack.removeTag("unreinforcing").asBoolean(false))
			stack.setComponent("securitycraft:unreinforcing", dynamic.emptyMap());

		if (stack.is(LIST_MODULES))
			fixListModule(stack, dynamic);

		if (stack.is("securitycraft:disguise_module"))
			fixDisguiseModule(stack, dynamic);
	}

	private static void fixKeycard(ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic) {
		boolean linked = stack.removeTag("linked").asBoolean(false);
		boolean limited = stack.removeTag("limited").asBoolean(false);
		int usesLeft = stack.removeTag("uses").asInt(0);

		if (linked || limited) {
			//@formatter:off
			stack.setComponent("securitycraft:keycard_data", dynamic.emptyMap()
					.set("signature", dynamic.createInt(stack.removeTag("signature").asInt(0)))
					.set("usable_by", dynamic.createString(stack.removeTag("usable_by").asString("")))
					.set("owner_name", dynamic.createString(stack.removeTag("ownerName").asString("")))
					.set("owner_uuid", dynamic.createString(stack.removeTag("ownerUUID").asString("")))
					.set("uses_left", dynamic.createInt(usesLeft))
					.set("flags", dynamic.createInt((linked ? 1 : 0) | (limited ? 2 : 0))));
			//@formatter:on
		}
	}

	private static void fixKeycardHolder(ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic) {
		List<Dynamic<?>> cards = new ArrayList<>(stack.removeTag("securitycraft:keycards").get("items").asList(card -> card));

		if (!cards.isEmpty())
			stack.setComponent("securitycraft:keycard_holder_data", dynamic.emptyMap().set("cards", dynamic.createList(cards.stream())));
	}

	private static void fixCodebreaker(ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic) {
		long lastUsedTime = stack.removeTag("last_used_time").asLong(0L);
		boolean wasSuccessful = stack.removeTag("was_successful").asBoolean(true);

		if (lastUsedTime != 0L) {
			//@formatter:off
			stack.setComponent("securitycraft:codebreaker_data", dynamic.emptyMap()
					.set("last_used_time", dynamic.createLong(lastUsedTime))
					.set("was_successful", dynamic.createBoolean(wasSuccessful)));
			//@formatter:on
		}
	}

	private static void fixCameraMonitor(ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic) {
		List<Dynamic<?>> positions = new ArrayList<>();
		boolean any = false;

		for (int i = 1; i <= 30; i++) {
			String[] data = stack.removeTag("Camera" + i).asString("").split(" ");

			if (data.length >= 3) {
				IntStream pos = IntStream.of(Integer.parseInt(data[0]), Integer.parseInt(data[1]), Integer.parseInt(data[2]));

				positions.add(globalPos(dynamic, data.length > 3 ? data[3] : "minecraft:overworld", dynamic.createIntList(pos)));
				any = true;
			}
			else
				positions.add(dynamic.emptyMap());
		}

		if (any)
			stack.setComponent("securitycraft:bound_cameras", dynamic.emptyMap().set("positions", dynamic.createList(positions.stream())));
	}

	private static void fixMineRemoteAccessTool(ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic) {
		List<Dynamic<?>> positions = new ArrayList<>();
		boolean any = false;

		for (int i = 1; i <= 6; i++) {
			Optional<? extends Dynamic<?>> mine = stack.removeTag("mine" + i).result();

			//the dimension was not saved
			positions.add(mine.isPresent() ? globalPos(dynamic, "minecraft:overworld", mine.get()) : dynamic.emptyMap());
			any |= mine.isPresent();
		}

		if (any)
			stack.setComponent("securitycraft:bound_mines", dynamic.emptyMap().set("positions", dynamic.createList(positions.stream())));
	}

	private static void fixSentryRemoteAccessTool(ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic) {
		List<Dynamic<?>> positions = new ArrayList<>();
		boolean any = false;

		for (int i = 1; i <= 12; i++) {
			Optional<? extends Dynamic<?>> sentry = stack.removeTag("sentry" + i).result();
			Optional<? extends Dynamic<?>> name = stack.removeTag("sentry" + i + "_name").result();

			if (sentry.isPresent()) {
				//the dimension was not saved
				Dynamic<?> entry = dynamic.emptyMap().set("global_pos", globalPos(dynamic, "minecraft:overworld", sentry.get()));

				if (name.isPresent())
					entry = entry.set("name", name.get());

				positions.add(entry);
				any = true;
			}
			else
				positions.add(dynamic.emptyMap());
		}

		if (any)
			stack.setComponent("securitycraft:bound_sentries", dynamic.emptyMap().set("positions", dynamic.createList(positions.stream())));
	}

	private static void fixListModule(ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic) {
		Optional<? extends Dynamic<?>> data = stack.removeTag("listModuleData").result();

		if (data.isPresent())
			stack.setComponent("securitycraft:list_module_data", data.get().set("affect_everyone", dynamic.createBoolean(data.get().get("affect_everyone").asBoolean(false))));
	}

	private static void fixDisguiseModule(ItemStackComponentizationFix.ItemStackData stack, Dynamic<?> dynamic) {
		Optional<? extends Dynamic<?>> block = stack.removeTag("SavedBlock").result();
		Optional<? extends Dynamic<?>> state = stack.removeTag("SavedState").result();
		int standingOrWall = stack.removeTag("StandingOrWall").asInt(0);

		if (block.isPresent())
			stack.setComponent("minecraft:container", dynamic.createList(Stream.of(dynamic.emptyMap().set("slot", dynamic.createInt(0)).set("item", block.get()))));

		if (state.isPresent()) {
			String[] types = {
					"none", "standing", "wall"
			};

			//@formatter:off
			stack.setComponent("securitycraft:saved_block_state", dynamic.emptyMap()
					.set("state", state.get())
					.set("standing_or_wall_type", dynamic.createString(types[Math.clamp(standingOrWall, 0, types.length - 1)])));
			//@formatter:on
		}
	}

	private static Dynamic<?> globalPos(Dynamic<?> dynamic, String dimension, Dynamic<?> pos) {
		return dynamic.emptyMap().set("dimension", dynamic.createString(dimension)).set("pos", pos);
	}

	private static TypeTemplate item(Schema schema) {
		return References.ITEM_STACK.in(schema);
	}

	private static TypeTemplate items(Schema schema) {
		return DSL.list(item(schema));
	}
}
