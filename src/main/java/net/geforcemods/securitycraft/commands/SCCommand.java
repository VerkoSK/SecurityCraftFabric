package net.geforcemods.securitycraft.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.geforcemods.securitycraft.SecurityCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.chat.Style;

/** The {@code /securitycraft} command, also available as {@code /sc}. */
public final class SCCommand {
	private SCCommand() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(literal("sc"));
		dispatcher.register(literal("securitycraft"));
	}

	public static LiteralArgumentBuilder<CommandSourceStack> literal(String literal) {
		return LiteralArgumentBuilder.<CommandSourceStack>literal(literal)
				.executes(SCCommand::help)
				.then(Commands.literal("help").executes(SCCommand::help))
				.then(Commands.literal("version").executes(SCCommand::version))
				.then(bug())
				.then(connect())
				.then(ConvertCommand.register())
				.then(DumpCommand.register())
				.then(OwnerCommand.register());
	}

	private static LiteralArgumentBuilder<CommandSourceStack> bug() {
		return Commands.literal("bug").executes(ctx -> {
			ctx.getSource().sendSuccess(() -> Component.literal("[")
					.append(Component.literal("SecurityCraft").setStyle(Style.EMPTY.withColor(ChatFormatting.GOLD)))
					.append(Component.literal("] ")).setStyle(Style.EMPTY.withColor(ChatFormatting.WHITE))
					.append(Component.translatableWithFallback("commands.securitycraft.bug", "Please report bugs in the #bugreport channel on our Discord server. Read the rules first, please"))
					.append(Component.literal(": "))
					.append(discordLink()), true);
			return 0;
		});
	}

	private static LiteralArgumentBuilder<CommandSourceStack> connect() {
		return Commands.literal("connect").executes(ctx -> {
			ctx.getSource().sendSuccess(() -> Component.literal("[")
					.append(Component.literal("IRC").withStyle(ChatFormatting.GREEN))
					.append(Component.literal("] "))
					.append(Component.translatableWithFallback("commands.securitycraft.connect", "IRC chat is no longer supported as of v1.8.3 of SecurityCraft. If you need help, please refer to the #help channel on SecurityCraft's Discord!"))
					.append(Component.literal(" "))
					.append(discordLink()), true);
			return 0;
		});
	}

	private static Component discordLink() {
		String url = "https://discord.gg/U8DvBAW";

		return Component.literal(url).withStyle(style -> style.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url)));
	}

	private static int info(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
		ctx.getSource().sendSuccess(() -> Component.literal("§6§lSecurityCraft §r§e(Fabric Port by §b" + SecurityCraft.PORT_AUTHOR + "§e) §7v" + SecurityCraft.VERSION), false);
		ctx.getSource().sendSuccess(() -> Component.literal("§7Source: §f" + SecurityCraft.PORT_REPO), false);
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.securitycraft:help"), false);
		return 1;
	}

	private static int help(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
		ctx.getSource().sendSuccess(() -> Component.translatableWithFallback("commands.securitycraft.help", "%s: %s + %s",
				Component.translatable(Blocks.CRAFTING_TABLE.getDescriptionId()),
				Component.translatable(Items.BOOK.getDescriptionId()),
				Component.translatable(Items.IRON_BARS.getDescriptionId())), true);
		return 1;
	}

	private static int version(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
		ctx.getSource().sendSuccess(() -> Component.literal("§6SecurityCraft §eFabric Port §7v" + SecurityCraft.VERSION + " §aby §b" + SecurityCraft.PORT_AUTHOR), false);
		ctx.getSource().sendSuccess(() -> Component.literal("§7Repository: §f" + SecurityCraft.PORT_REPO), false);
		ctx.getSource().sendSuccess(() -> Component.literal("§7Original Forge mod by Geforce, bl4ckscor3, Redstone_Dubstep, ChainmailPickaxe"), false);
		return 1;
	}
}
