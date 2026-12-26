package net.geforcemods.securitycraft.blocks;

import net.fabricmc.fabric.api.block.BlockPickInteractionAware;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.compat.IOverlayDisplay;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blockentities.KeypadDoorBlockEntity;
import net.geforcemods.securitycraft.network.NetworkHandler;
import net.geforcemods.securitycraft.util.OwnershipUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A Reinforced Iron Door with a keypad on it: opens only when the right code is entered, and — like every
 * reinforced block — can only be mined by whoever placed it. The passcode, modules and owner all live on the
 * lower half's block entity; interacting with either half opens the same screen.
 */
public class KeypadDoorBlock extends DoorBlock implements EntityBlock, IDisguisable, BlockPickInteractionAware, IOverlayDisplay {
	private final float destroyTimeForOwner;

	public KeypadDoorBlock(BlockSetType type, BlockBehaviour.Properties properties) {
		super(type, OwnableBlock.withReinforcedDestroyTime(properties));
		destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();
	}

	private static BlockPos lowerPos(BlockPos pos, BlockState state) {
		return state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		BlockPos codePos = lowerPos(pos, state);

		if (!(level.getBlockEntity(codePos) instanceof KeypadDoorBlockEntity be))
			return InteractionResult.PASS;

		if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
			if (be.isDisabled())
				player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
			else if (verifyPasscodeSet(codePos, be, serverPlayer)) {
				if (be.isDenied(player)) {
					if (be.sendsDenylistMessage())
						PlayerUtils.sendMessageToPlayer(player, Utils.localize(getDescriptionId()), Utils.localize("messages.securitycraft:module.onDenylist"), ChatFormatting.RED);
				}
				else if (be.isAllowed(player)) {
					if (be.sendsAllowlistMessage())
						PlayerUtils.sendMessageToPlayer(player, Utils.localize(getDescriptionId()), Utils.localize("messages.securitycraft:module.onAllowlist"), ChatFormatting.GREEN);

					activate(level, codePos, player, be.getSignalLength());
				}
				else
					NetworkHandler.openKeypadScreen(serverPlayer, codePos, false, be.getOwner().getName());
			}
		}

		return InteractionResult.SUCCESS;
	}

	private boolean verifyPasscodeSet(BlockPos codePos, KeypadDoorBlockEntity be, ServerPlayer player) {
		if (be.hasPasscode())
			return true;

		Owner owner = be.getOwner();

		if (be.isOwnedBy(player))
			NetworkHandler.openKeypadScreen(player, codePos, true, owner.getName());
		else
			PlayerUtils.sendMessageToPlayer(player, Component.literal("SecurityCraft"), Utils.localize("messages.securitycraft:passcodeProtected.notSetUp"), ChatFormatting.DARK_RED);

		return false;
	}

	/** Toggles both halves of the door at {@code lowerPos} and plays the door sound, bypassing redstone. */
	public void activate(Level level, BlockPos lowerPos, int signalLength) {
		activate(level, lowerPos, null, signalLength);
	}

	/** Toggles both halves of the door at {@code lowerPos} and plays the door sound, bypassing redstone. */
	public void activate(Level level, BlockPos lowerPos, @org.jetbrains.annotations.Nullable Player player, int signalLength) {
		BlockState lower = level.getBlockState(lowerPos);

		if (!(lower.getBlock() instanceof KeypadDoorBlock))
			return;

		boolean open = !lower.getValue(OPEN);

		level.setBlock(lowerPos, lower.setValue(OPEN, open), 3);

		BlockState upper = level.getBlockState(lowerPos.above());

		if (upper.getBlock() instanceof KeypadDoorBlock)
			level.setBlock(lowerPos.above(), upper.setValue(OPEN, open), 3);

		level.playSound(null, lowerPos, open ? type().doorOpen() : type().doorClose(), SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, lowerPos);
		level.updateNeighborsAt(lowerPos, this);

		if (open && signalLength > 0)
			level.scheduleTick(lowerPos, this, signalLength);
	}

	@Override
	public void tick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
		BlockPos lowerPos = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
		BlockState lower = level.getBlockState(lowerPos);

		if (lower.getBlock() instanceof KeypadDoorBlock && lower.getValue(OPEN))
			activate(level, lowerPos, 0);
	}

	/** The keypad door only opens on a correct code; a redstone signal must not open it the way a vanilla door would. */
	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean movedByPiston) {}

	/** Placing next to a redstone source must not place the door already open. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockState state = super.getStateForPlacement(ctx);

		return state == null ? null : state.setValue(OPEN, false).setValue(BlockStateProperties.POWERED, false);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		BlockState disguisedState = IDisguisable.getDisguisedStateOrDefault(state, level, pos);

		return disguisedState.getBlock() != this ? disguisedState.getShape(level, pos, ctx) : super.getShape(state, level, pos, ctx);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		BlockState disguisedState = IDisguisable.getDisguisedStateOrDefault(state, level, pos);

		if (disguisedState.getBlock() != this)
			return state.getValue(OPEN) ? Shapes.empty() : disguisedState.getShape(level, pos, ctx);

		return super.getCollisionShape(state, level, pos, ctx);
	}

	@Override
	public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
		BlockState disguisedState = IDisguisable.getDisguisedStateOrDefault(state, level, pos);

		return disguisedState.getBlock() != this ? disguisedState.getShadeBrightness(level, pos) : super.getShadeBrightness(state, level, pos);
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
		BlockState disguisedState = IDisguisable.getDisguisedStateOrDefault(state, level, pos);

		return disguisedState.getBlock() != this ? disguisedState.getLightBlock(level, pos) : super.getLightBlock(state, level, pos);
	}

	@Override
	public BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, BlockState sourceState, BlockPos sourcePos) {
		return IDisguisable.getDisguisedStateOrDefault(state, level, pos);
	}

	@Override
	public ItemStack getPickedStack(BlockState state, BlockGetter level, BlockPos pos, Player player, HitResult target) {
		return IDisguisable.shouldPickBlockDisguise(level, pos, player) ? getDisguisedStack(level, pos) : getDefaultStack();
	}

	@Override
	public ItemStack getDisplayStack(Level level, BlockState state, BlockPos pos) {
		return getDisguisedStack(level, pos);
	}

	@Override
	public boolean shouldShowSCInfo(Level level, BlockState state, BlockPos pos) {
		return getDisguisedStack(level, pos).getItem() == asItem();
	}

	@Override
	public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
		BlockPos checkPos = lowerPos(pos, state);
		return OwnershipUtils.getDestroyProgress(destroyTimeForOwner, state, player, level, checkPos);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		OwnershipUtils.setPlacedBy(level, pos, placer);
		OwnershipUtils.setPlacedBy(level, pos.above(), placer);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (state.getValue(HALF) == DoubleBlockHalf.UPPER && !level.isClientSide && level.getBlockEntity(pos.below()) instanceof IModuleInventory inv)
			inv.dropAllModules();
		else if (player.isCreative() && level.getBlockEntity(pos) instanceof IModuleInventory inv)
			inv.getInventory().clear();

		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
		if (!state.is(newState.getBlock()) && !net.geforcemods.securitycraft.ConfigHandler.SERVER.vanillaToolBlockBreaking.get() && state.getValue(HALF) == DoubleBlockHalf.LOWER && level.getBlockEntity(pos) instanceof IModuleInventory inv)
			inv.dropAllModules();

		super.onRemove(state, level, pos, newState, isMoving);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new KeypadDoorBlockEntity(pos, state);
	}
}
