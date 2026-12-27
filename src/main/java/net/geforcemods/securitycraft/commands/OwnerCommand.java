package net.geforcemods.securitycraft.commands;

import net.minecraft.server.players.NameAndId;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.Level;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class OwnerCommand {
	private static final String ALPHANUMERIC = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
	private static final SimpleCommandExceptionType ERROR_SET_FAILED = new SimpleCommandExceptionType(Component.translatableWithFallback("commands.securitycraft.owner.set.failed", "There is no ownable block at the given position or it is already owned by the given player"));
	private static final SimpleCommandExceptionType ERROR_FILL_FAILED = new SimpleCommandExceptionType(Component.translatableWithFallback("commands.securitycraft.owner.fill.failed", "There are no ownable blocks in the given area or they are already owned by the given player"));
	private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType((max, specified) -> Component.translatable("commands.fill.toobig", max, specified));

	//chunks whose reinforced block tints have to be rebuilt on the clients after an owner change
	private static final Map<ResourceKey<Level>, List<ChunkAccess>> TINT_UPDATE_QUEUE = new HashMap<>();

	private OwnerCommand() {}

	public static void resendTints(MinecraftServer server) {
		TINT_UPDATE_QUEUE.forEach((dimension, chunks) -> {
			if (!chunks.isEmpty()) {
				server.getLevel(dimension).getChunkSource().chunkMap.resendBiomesForChunks(chunks);
				chunks.clear();
			}
		});
	}

	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		//@formatter:off
		return Commands.literal("owner")
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(Commands.literal("set")
						.then(Commands.argument("pos", BlockPosArgument.blockPos())
								.then(Commands.literal("reset")
										.executes(ctx -> setOwner(ctx, "ownerUUID", "owner", false))
										.then(Commands.literal("resetSettings")
												.executes(ctx -> setOwner(ctx, "ownerUUID", "owner", true))))
								.then(Commands.literal("random")
										.executes(ctx -> setRandomOwner(ctx, false))
										.then(Commands.literal("resetSettings")
												.executes(ctx -> setRandomOwner(ctx, true))))
								.then(Commands.literal("player")
										.then(Commands.argument("owner", SingleGameProfileArgument.singleGameProfile())
												.executes(ctx -> setOwner(ctx, SingleGameProfileArgument.getGameProfile(ctx, "owner"), false))
												.then(Commands.literal("resetSettings")
														.executes(ctx -> setOwner(ctx, SingleGameProfileArgument.getGameProfile(ctx, "owner"), true)))))))
				.then(Commands.literal("fill")
						.then(Commands.argument("from", BlockPosArgument.blockPos())
								.then(Commands.argument("to", BlockPosArgument.blockPos())
										.then(Commands.literal("reset")
												.executes(ctx -> fillOwner(ctx, "ownerUUID", "owner", false))
												.then(Commands.literal("resetSettings")
														.executes(ctx -> fillOwner(ctx, "ownerUUID", "owner", true))))
										.then(Commands.literal("random")
												.executes(ctx -> fillRandomOwner(ctx, false))
												.then(Commands.literal("resetSettings")
														.executes(ctx -> fillRandomOwner(ctx, true))))
										.then(Commands.literal("player")
												.then(Commands.argument("owner", SingleGameProfileArgument.singleGameProfile())
														.executes(ctx -> fillOwner(ctx, SingleGameProfileArgument.getGameProfile(ctx, "owner"), false))
														.then(Commands.literal("resetSettings")
																.executes(ctx -> fillOwner(ctx, SingleGameProfileArgument.getGameProfile(ctx, "owner"), true))))))));
		//@formatter:on
	}

	private static String randomName() {
		StringBuilder name = new StringBuilder();

		for (int i = 0; i < 10; i++) {
			name.append(ALPHANUMERIC.charAt(ThreadLocalRandom.current().nextInt(ALPHANUMERIC.length())));
		}

		return name.toString();
	}

	private static int setRandomOwner(CommandContext<CommandSourceStack> ctx, boolean resetSettings) throws CommandSyntaxException {
		return setOwner(ctx, UUID.randomUUID().toString(), randomName(), resetSettings);
	}

	private static int setOwner(CommandContext<CommandSourceStack> ctx, NameAndId gameProfile, boolean resetSettings) throws CommandSyntaxException {
		return setOwner(ctx, gameProfile.id().toString(), gameProfile.name(), resetSettings);
	}

	private static int setOwner(CommandContext<CommandSourceStack> ctx, String uuid, String name, boolean resetSettings) throws CommandSyntaxException {
		BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
		CommandSourceStack source = ctx.getSource();
		ServerLevel level = source.getLevel();

		if (!(level.getBlockEntity(pos) instanceof IOwnable ownable))
			throw ERROR_SET_FAILED.create();

		Owner previousOwner = ownable.getOwner();

		if (!previousOwner.getUUID().equals(uuid) || !previousOwner.getName().equals(name)) {
			BlockState state = ((BlockEntity) ownable).getBlockState();
			Owner oldOwner = ownable.getOwner().copy();

			ownable.setOwner(name, uuid);

			if (resetSettings)
				ownable.onOwnerChanged(state, level, pos, null, oldOwner, ownable.getOwner());

			level.sendBlockUpdated(pos, state, state, 3);
			TINT_UPDATE_QUEUE.computeIfAbsent(level.dimension(), r -> new ArrayList<>()).add(level.getChunk(pos));
			source.sendSuccess(() -> Component.translatableWithFallback("commands.securitycraft.owner.set.success", "Set the owner at %s, %s, %s", pos.getX(), pos.getY(), pos.getZ()), true);
			return 1;
		}
		else
			throw ERROR_SET_FAILED.create();
	}

	private static int fillRandomOwner(CommandContext<CommandSourceStack> ctx, boolean resetSettings) throws CommandSyntaxException {
		return fillOwner(ctx, UUID.randomUUID().toString(), randomName(), resetSettings);
	}

	private static int fillOwner(CommandContext<CommandSourceStack> ctx, NameAndId gameProfile, boolean resetSettings) throws CommandSyntaxException {
		return fillOwner(ctx, gameProfile.id().toString(), gameProfile.name(), resetSettings);
	}

	private static int fillOwner(CommandContext<CommandSourceStack> ctx, String uuid, String name, boolean resetSettings) throws CommandSyntaxException {
		BoundingBox area = BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(ctx, "from"), BlockPosArgument.getLoadedBlockPos(ctx, "to"));
		CommandSourceStack source = ctx.getSource();
		ServerLevel level = source.getLevel();
		int blockCount = area.getXSpan() * area.getYSpan() * area.getZSpan();
		int commandModificationBlockLimit = level.getGameRules().get(GameRules.MAX_BLOCK_MODIFICATIONS);

		if (blockCount > commandModificationBlockLimit)
			throw ERROR_AREA_TOO_LARGE.create(commandModificationBlockLimit, blockCount);
		else {
			int blocksModified = 0;
			List<ChunkAccess> modifiedChunks = new ArrayList<>();

			for (BlockPos pos : BlockPos.betweenClosed(area.minX(), area.minY(), area.minZ(), area.maxX(), area.maxY(), area.maxZ())) {
				BlockEntity be = level.getBlockEntity(pos);

				if (be instanceof IOwnable ownable) {
					Owner previousOwner = ownable.getOwner();

					if (!previousOwner.getUUID().equals(uuid) || !previousOwner.getName().equals(name)) {
						BlockState state = be.getBlockState();
						Owner oldOwner = ownable.getOwner().copy();

						ownable.setOwner(name, uuid);

						if (resetSettings)
							ownable.onOwnerChanged(state, level, pos, null, oldOwner, ownable.getOwner());

						level.sendBlockUpdated(pos, state, state, 3);
						modifiedChunks.add(level.getChunk(pos));
						blocksModified++;
					}
				}
			}

			if (blocksModified == 0)
				throw ERROR_FILL_FAILED.create();
			else {
				int finalBlocksModified = blocksModified;

				TINT_UPDATE_QUEUE.computeIfAbsent(level.dimension(), r -> new ArrayList<>()).addAll(modifiedChunks);
				source.sendSuccess(() -> Component.translatableWithFallback("commands.securitycraft.owner.fill.success", "Successfully set the owner of %s block(s)", finalBlocksModified), true);
				return blocksModified;
			}
		}
	}
}
