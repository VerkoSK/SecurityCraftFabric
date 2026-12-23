package net.geforcemods.securitycraft.misc;

import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.phys.Vec3;

public record BlockEntityNBTCondition(String key, boolean value) implements LootItemCondition {
	public static final MapCodec<BlockEntityNBTCondition> CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
					Codec.STRING.fieldOf("key").forGetter(BlockEntityNBTCondition::key),
					Codec.BOOL.fieldOf("value").forGetter(BlockEntityNBTCondition::value))
			.apply(instance, BlockEntityNBTCondition::new));

	@Override
	public Set<LootContextParam<?>> getReferencedContextParams() {
		return Set.of(LootContextParams.ORIGIN);
	}

	@Override
	public boolean test(LootContext lootContext) {
		BlockEntity be = lootContext.getParamOrNull(LootContextParams.BLOCK_ENTITY);

		if (be == null) {
			Vec3 origin = lootContext.getParamOrNull(LootContextParams.ORIGIN);

			if (origin != null)
				be = lootContext.getLevel().getBlockEntity(BlockPos.containing(origin));
		}

		if (be != null) {
			CompoundTag nbt = be.saveWithFullMetadata(lootContext.getLevel().registryAccess());

			return nbt.contains(key) && nbt.getBoolean(key) == value;
		}

		return false;
	}

	@Override
	public LootItemConditionType getType() {
		return SCContent.BLOCK_ENTITY_NBT_LOOT_CONDITION;
	}

	public static LootItemCondition.Builder nbt(String key, boolean value) {
		return () -> new BlockEntityNBTCondition(key, value);
	}
}
