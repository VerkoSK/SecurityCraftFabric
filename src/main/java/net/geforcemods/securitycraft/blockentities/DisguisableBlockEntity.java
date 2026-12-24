package net.geforcemods.securitycraft.blockentities;

import net.fabricmc.fabric.api.blockgetter.v2.RenderDataBlockEntity;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.CustomizableBlockEntity;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class DisguisableBlockEntity extends CustomizableBlockEntity implements RenderDataBlockEntity {
	public DisguisableBlockEntity(BlockPos pos, BlockState state) {
		this(SCContent.DISGUISABLE_BLOCK_ENTITY, pos, state);
	}

	public DisguisableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void onModuleInserted(ItemStack stack, ModuleType module, boolean toggled) {
		super.onModuleInserted(stack, module, toggled);

		if (level != null && module == ModuleType.DISGUISE) {
			if (level.isClientSide()) {
				BlockState disguised = IDisguisable.getDisguisedBlockStateFromStack(stack).orElse(null);
				net.geforcemods.securitycraft.SecurityCraftClient.putDisguisedRenderDelegate(this, disguised);
				refreshModel();
			}
			else
				sync();
		}
	}

	@Override
	public void onModuleRemoved(ItemStack stack, ModuleType module, boolean toggled) {
		super.onModuleRemoved(stack, module, toggled);

		if (level != null && module == ModuleType.DISGUISE) {
			if (level.isClientSide()) {
				net.geforcemods.securitycraft.SecurityCraftClient.removeDisguisedRenderDelegate(this);
				refreshModel();
			}
			else
				sync();
		}
	}

	@Override
	public void loadAdditional(ValueInput input) {
		super.loadAdditional(input);

		if (level != null && level.isClientSide()) {
			if (isModuleEnabled(ModuleType.DISGUISE)) {
				BlockState disguised = IDisguisable.getDisguisedBlockStateFromStack(getModule(ModuleType.DISGUISE)).orElse(null);
				net.geforcemods.securitycraft.SecurityCraftClient.putDisguisedRenderDelegate(this, disguised);
			}
			else
				net.geforcemods.securitycraft.SecurityCraftClient.removeDisguisedRenderDelegate(this);

			refreshModel();
		}
	}

	@Override
	public void setLevel(Level level) {
		super.setLevel(level);

		if (level != null && level.isClientSide() && isModuleEnabled(ModuleType.DISGUISE)) {
			BlockState disguised = IDisguisable.getDisguisedBlockStateFromStack(getModule(ModuleType.DISGUISE)).orElse(null);
			net.geforcemods.securitycraft.SecurityCraftClient.putDisguisedRenderDelegate(this, disguised);
		}
	}

	@Override
	public void setRemoved() {
		super.setRemoved();

		if (level != null && level.isClientSide())
			net.geforcemods.securitycraft.SecurityCraftClient.removeDisguisedRenderDelegate(this);
	}

	@Override
	public Object getRenderData() {
		return IDisguisable.getDisguisedBlockState(this).orElse(null);
	}

	@Override
	public ModuleType[] acceptedModules() {
		return new ModuleType[] {
				ModuleType.DISGUISE
		};
	}

	@Override
	public net.geforcemods.securitycraft.api.Option<?>[] customOptions() {
		return new net.geforcemods.securitycraft.api.Option[0];
	}

	private void refreshModel() {
		if (level != null && level.isClientSide())
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 8);
	}
}
