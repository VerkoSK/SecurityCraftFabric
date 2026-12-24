package net.geforcemods.securitycraft.misc;

import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextUser;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

public record BlockEntityNBTCondition(String key, boolean value) implements LootItemCondition, LootContextUser {
	public static final MapCodec<BlockEntityNBTCondition> CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
					Codec.STRING.fieldOf("key").forGetter(BlockEntityNBTCondition::key),
					Codec.BOOL.fieldOf("value").forGetter(BlockEntityNBTCondition::value))
			.apply(instance, BlockEntityNBTCondition::new));

	@Override
	public Set<ContextKey<?>> getRequiredParams() {
		return Set.of(LootContextParams.ORIGIN);
	}

	@Override
	public boolean test(LootContext lootContext) {
		BlockEntity be = lootContext.getOptional(LootContextParams.BLOCK_ENTITY);

		if (be == null) {
			Vec3 origin = lootContext.getOptional(LootContextParams.ORIGIN);

			if (origin != null)
				be = lootContext.getLevel().getBlockEntity(BlockPos.containing(origin));
		}

		if (be != null) {
			CompoundTag nbt = be.saveWithFullMetadata(lootContext.getLevel().registryAccess());

			return nbt.getBoolean(key).map(b -> b == value).orElse(false);
		}

		return false;
	}

	@Override
	public MapCodec<BlockEntityNBTCondition> codec() {
		return CODEC;
	}

	@Override
	public @Nullable Boolean constantValue(ConstantConditionEvaluationContext context) {
		return null;
	}

	public static LootItemCondition.Builder nbt(String key, boolean value) {
		return () -> new BlockEntityNBTCondition(key, value);
	}
}
