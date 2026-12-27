package net.geforcemods.securitycraft.mixin.datafix;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.util.Pair;

import net.geforcemods.securitycraft.components.DataFixHandler;
import net.minecraft.util.datafix.schemas.V99;

/** Tells the data fixer about the items SecurityCraft stored in item tags */
@Mixin(V99.class)
public class V99Mixin {
	@Inject(method = "itemStackTag", at = @At("HEAD"))
	private static void securitycraft$captureSchema(Schema schema, CallbackInfoReturnable<TypeTemplate> cir, @Share("schema") LocalRef<Schema> schemaRef) {
		schemaRef.set(schema);
	}

	@SuppressWarnings("unchecked")
	@ModifyArg(method = "itemStackTag", at = @At(value = "INVOKE", target = "Lcom/mojang/datafixers/DSL;optionalFields([Lcom/mojang/datafixers/util/Pair;)Lcom/mojang/datafixers/types/templates/TypeTemplate;"))
	private static Pair<String, TypeTemplate>[] securitycraft$registerItemTags(Pair<String, TypeTemplate>[] originalFields, @Share("schema") LocalRef<Schema> schemaRef) {
		List<Pair<String, TypeTemplate>> fields = new ArrayList<>(List.of(originalFields));

		fields.addAll(DataFixHandler.itemTagFields(schemaRef.get()));
		return fields.toArray(new Pair[0]);
	}
}
