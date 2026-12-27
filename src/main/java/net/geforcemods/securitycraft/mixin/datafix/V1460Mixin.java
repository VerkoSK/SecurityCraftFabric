package net.geforcemods.securitycraft.mixin.datafix;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.util.Pair;

import net.geforcemods.securitycraft.components.DataFixHandler;
import net.minecraft.util.datafix.schemas.V1460;

/** Registers SecurityCraft's block entities and entities, so the data fixer also updates the items stored in them */
@Mixin(V1460.class)
public class V1460Mixin {
	@Inject(method = "registerBlockEntities", at = @At("TAIL"))
	private void securitycraft$registerBlockEntities(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> cir, @Local Map<String, Supplier<TypeTemplate>> map) {
		DataFixHandler.registerBlockEntities(schema, map);
	}

	@Inject(method = "registerEntities", at = @At("TAIL"))
	private void securitycraft$registerEntities(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> cir, @Local Map<String, Supplier<TypeTemplate>> map) {
		DataFixHandler.registerEntities(schema, map);
	}

	//method_5259 is the lambda in registerTypes that describes item stacks and their tags
	@Inject(method = "method_5259", at = @At("HEAD"))
	private static void securitycraft$captureSchema(Schema schema, CallbackInfoReturnable<TypeTemplate> cir, @Share("schema") LocalRef<Schema> schemaRef) {
		schemaRef.set(schema);
	}

	@SuppressWarnings("unchecked")
	@ModifyArg(method = "method_5259", at = @At(value = "INVOKE", target = "Lcom/mojang/datafixers/DSL;optionalFields([Lcom/mojang/datafixers/util/Pair;)Lcom/mojang/datafixers/types/templates/TypeTemplate;"))
	private static Pair<String, TypeTemplate>[] securitycraft$registerItemTags(Pair<String, TypeTemplate>[] originalFields, @Share("schema") LocalRef<Schema> schemaRef) {
		List<Pair<String, TypeTemplate>> fields = new ArrayList<>(List.of(originalFields));

		fields.addAll(DataFixHandler.itemTagFields(schemaRef.get()));
		return fields.toArray(new Pair[0]);
	}
}
