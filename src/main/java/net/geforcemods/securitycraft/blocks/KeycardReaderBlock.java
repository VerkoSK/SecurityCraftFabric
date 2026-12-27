package net.geforcemods.securitycraft.blocks;

import net.minecraft.world.level.block.BaseEntityBlock;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.KeycardReaderBlockEntity;
import net.geforcemods.securitycraft.items.KeycardItem;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.geforcemods.securitycraft.util.OwnershipUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A programmable card reader: link a keycard to it (owner only), then anyone the card allows can use it to pulse
 * redstone. A Codebreaker can hack it directly; a Keycard Holder tries every card inside it. Like every reinforced
 * block it can only be mined by whoever placed it.
 */
public class KeycardReaderBlock extends DisguisableBlock implements net.geforcemods.securitycraft.api.IDoorActivator {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
	public static final EnumProperty<Direction> ROTATION = EnumProperty.create("rotation", Direction.class, Direction.Plane.HORIZONTAL);
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

	public KeycardReaderBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ROTATION, Direction.NORTH).setValue(POWERED, false).setValue(WATERLOGGED, false));
	}

	/** Bare-handed (or holding an item this block doesn't special-case): owner/allowed opens the programming screen. */
	@Override
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!(level.getBlockEntity(pos) instanceof KeycardReaderBlockEntity be))
			return InteractionResult.PASS;

		if (level.isClientSide())
			return InteractionResult.SUCCESS;

		if (be.isDisabled()) {
			if (player instanceof ServerPlayer serverPlayer)
				serverPlayer.sendSystemMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
			return InteractionResult.SUCCESS;
		}

		if (be.isDenied(player)) {
			if (be.sendsDenylistMessage())
				PlayerUtils.sendMessageToPlayer(player, Utils.localize(getDescriptionId()), Utils.localize("messages.securitycraft:module.onDenylist"), ChatFormatting.RED);

			return InteractionResult.SUCCESS;
		}

		if (be.isOwnedBy(player) || be.isAllowed(player)) {
			if (player instanceof ServerPlayer)
				player.openMenu(be);
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return useItemOn(stack, state, level, pos, player, hand, be -> {
			//only allow the owner and players on the allowlist to open the gui
			if (be.isOwnedBy(player) || be.isAllowed(player)) {
				if (player instanceof ServerPlayer)
					player.openMenu(be);
			}
		});
	}

	@SuppressWarnings("unchecked")
	public static <BE extends KeycardReaderBlockEntity> InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, java.util.function.Consumer<BE> noKeycardRightclick) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof KeycardReaderBlockEntity rawBe) {
			BE be = (BE) rawBe;

			if (be.isDisabled())
				player.sendOverlayMessage(Utils.localize("gui.securitycraft:scManual.disabled"));
			else if (be.isDenied(player)) {
				if (be.sendsDenylistMessage())
					PlayerUtils.sendMessageToPlayer(player, Component.translatable(state.getBlock().getDescriptionId()), Utils.localize("messages.securitycraft:module.onDenylist"), ChatFormatting.RED);
			}
			else {
				Item item = stack.getItem();
				boolean isCodebreaker = item == SCContent.CODEBREAKER;
				boolean isKeycardHolder = item == SCContent.KEYCARD_HOLDER;

				//either no keycard, or an unlinked keycard, or an admin tool
				if (!isKeycardHolder && (!(item instanceof KeycardItem) || !KeycardItem.isLinked(stack)) && !isCodebreaker)
					noKeycardRightclick.accept(be);
				else if (item != SCContent.LIMITED_USE_KEYCARD)
					return be.onRightClickWithActionItem(stack, hand, player, isCodebreaker, isKeycardHolder);
			}
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		if (state.getValue(POWERED)) {
			level.updateNeighborsAt(pos, this);
			BlockUtils.updateIndirectNeighbors(level, pos, this);
		}

		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
		if (state.getValue(POWERED)) {
			double x = pos.getX() + 0.5F + (rand.nextFloat() - 0.5F) * 0.2D;
			double y = pos.getY() + 0.7F + (rand.nextFloat() - 0.5F) * 0.2D;
			double z = pos.getZ() + 0.5F + (rand.nextFloat() - 0.5F) * 0.2D;
			double magicNumber1 = 0.2199999988079071D;
			double magicNumber2 = 0.27000001072883606D;
			float r = 0.6F + 0.4F;
			float g = Math.max(0.0F, 0.7F - 0.5F);
			float b = Math.max(0.0F, 0.6F - 0.7F);
			int color = net.minecraft.util.ARGB.colorFromFloat(1.0F, r, g, b);

			level.addParticle(new net.minecraft.core.particles.DustParticleOptions(color, 1), x - magicNumber2, y + magicNumber1, z, 0.0D, 0.0D, 0.0D);
			level.addParticle(new net.minecraft.core.particles.DustParticleOptions(color, 1), x + magicNumber2, y + magicNumber1, z, 0.0D, 0.0D, 0.0D);
			level.addParticle(new net.minecraft.core.particles.DustParticleOptions(color, 1), x, y + magicNumber1, z - magicNumber2, 0.0D, 0.0D, 0.0D);
			level.addParticle(new net.minecraft.core.particles.DustParticleOptions(color, 1), x, y + magicNumber1, z + magicNumber2, 0.0D, 0.0D, 0.0D);
			level.addParticle(new net.minecraft.core.particles.DustParticleOptions(color, 1), x, y, z, 0.0D, 0.0D, 0.0D);
		}
	}

	@Override
	public boolean isSignalSource(BlockState state) {
		return true;
	}

	@Override
	public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
		return state.getValue(POWERED) ? 15 : 0;
	}

	@Override
	public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
		return state.getValue(POWERED) ? 15 : 0;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		Direction facing = ctx.getNearestLookingDirection().getOpposite();
		BlockState state = super.getStateForPlacement(ctx).setValue(FACING, facing);

		if (facing == Direction.UP || facing == Direction.DOWN)
			return state.setValue(ROTATION, ctx.getHorizontalDirection().getOpposite());
		else
			return state.setValue(ROTATION, facing);
	}

	@Override
	public BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rot) {
		return state.setValue(FACING, rot.rotate(state.getValue(FACING))).setValue(ROTATION, rot.rotate(state.getValue(ROTATION)));
	}

	@Override
	public BlockState mirror(BlockState state, net.minecraft.world.level.block.Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		OwnershipUtils.setPlacedBy(level, pos, placer);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ROTATION, POWERED, WATERLOGGED);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new KeycardReaderBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
		return level.isClientSide() ? null : LevelUtils.createTickerHelper(type, net.geforcemods.securitycraft.SCContent.KEYCARD_READER_BLOCK_ENTITY, net.geforcemods.securitycraft.util.LevelUtils::blockEntityTicker);
	}
}
