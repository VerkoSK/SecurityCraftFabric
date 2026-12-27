package net.geforcemods.securitycraft.mixin.datafix;

import java.util.Map;
import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;

import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.V3439;

/** Makes sure the text on secret (hanging) signs is updated like the text on vanilla signs */
@Mixin(V3439.class)
public class V3439Mixin {
	@Shadow
	private static TypeTemplate sign(Schema schema) {
		throw new UnsupportedOperationException("Shadowing sign method failed!");
	}

	@Inject(method = "registerBlockEntities", at = @At("TAIL"))
	private void securitycraft$registerSigns(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> cir, @Local Map<String, Supplier<TypeTemplate>> map) {
		//these signs also hold modules, which would be skipped if only the sign text was registered
		schema.register(map, "securitycraft:secret_sign", () -> securitycraft$secretSign(schema));
		schema.register(map, "securitycraft:secret_hanging_sign", () -> securitycraft$secretSign(schema));
	}

	@Unique
	private static TypeTemplate securitycraft$secretSign(Schema schema) {
		return DSL.and(DSL.optional(DSL.field("Modules", DSL.list(References.ITEM_STACK.in(schema)))), sign(schema));
	}
}
