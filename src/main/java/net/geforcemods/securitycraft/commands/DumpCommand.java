package net.geforcemods.securitycraft.commands;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;

import net.geforcemods.securitycraft.SecurityCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

/** {@code /sc dump <registry>}: lists what SecurityCraft has registered to a registry. */
public final class DumpCommand {
	private static final DynamicCommandExceptionType ERROR_REGISTRY_NOT_FOUND = new DynamicCommandExceptionType(registry -> Component.translatableWithFallback("commands.securitycraft.dump.notFound", "SecurityCraft has nothing registered to \"%s\".", registry));
	private static final Map<String, Registry<?>> REGISTRIES = Util.make(() -> {
		Map<String, Registry<?>> map = new LinkedHashMap<>();

		map.put("armor_materials", BuiltInRegistries.ARMOR_MATERIAL);
		map.put("blocks", BuiltInRegistries.BLOCK);
		map.put("block_entity_types", BuiltInRegistries.BLOCK_ENTITY_TYPE);
		map.put("command_argument_types", BuiltInRegistries.COMMAND_ARGUMENT_TYPE);
		map.put("data_components", BuiltInRegistries.DATA_COMPONENT_TYPE);
		map.put("entity_types", BuiltInRegistries.ENTITY_TYPE);
		map.put("fluids", BuiltInRegistries.FLUID);
		map.put("items", BuiltInRegistries.ITEM);
		map.put("loot_item_condition_types", BuiltInRegistries.LOOT_CONDITION_TYPE);
		map.put("menu_types", BuiltInRegistries.MENU);
		map.put("particle_types", BuiltInRegistries.PARTICLE_TYPE);
		map.put("recipe_serializers", BuiltInRegistries.RECIPE_SERIALIZER);
		return map;
	});

	private DumpCommand() {}

	public static LiteralArgumentBuilder<CommandSourceStack> register() {
		return Commands.literal("dump")
				.then(Commands.argument("registry", StringArgumentType.word())
						.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(REGISTRIES.keySet(), builder))
						.executes(ctx -> {
							String registry = ctx.getArgument("registry", String.class);

							if (!REGISTRIES.containsKey(registry))
								throw ERROR_REGISTRY_NOT_FOUND.create(registry);

							CommandSourceStack source = ctx.getSource();
							List<String> registryObjects = REGISTRIES.get(registry).keySet().stream().filter(id -> id.getNamespace().equals(SecurityCraft.MODID)).map(Object::toString).toList();
							String finalResult = String.join(System.lineSeparator(), registryObjects);

							if (source.isPlayer()) {
								source.sendSuccess(() -> Component.literal("[")
										.append(Component.literal("SecurityCraft").withStyle(ChatFormatting.GOLD))
										.append(Component.literal("] "))
										.append(Component.translatable("commands.securitycraft.dump.result", registryObjects.size())
												.withStyle(style -> style
														.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(registry)))
														.withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, finalResult)))), true);
							}
							else
								source.sendSuccess(() -> Component.literal(finalResult), true);

							return 0;
						}));
	}
}
