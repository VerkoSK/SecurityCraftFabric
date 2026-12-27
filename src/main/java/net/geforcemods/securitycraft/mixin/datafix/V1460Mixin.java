package net.geforcemods.securitycraft.mixin.datafix;

import java.util.Map;
import java.util.function.Supplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;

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
}
