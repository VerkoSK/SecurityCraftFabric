package net.geforcemods.securitycraft.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.geforcemods.securitycraft.misc.CustomDamageSources;
import net.geforcemods.securitycraft.misc.SCSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** After damage: electricity is audible, and a player viewing a camera is dismounted from it */
@Mixin({
		LivingEntity.class, Player.class
})
public class DamageTakenMixin {
	@Inject(method = "actuallyHurt", at = @At("TAIL"))
	private void securitycraft$onDamageTaken(ServerLevel level, DamageSource source, float amount, CallbackInfo ci) {
		LivingEntity entity = (LivingEntity) (Object) this;

		if (entity.isInvulnerableTo(level, source))
			return;

		if (source.is(CustomDamageSources.ELECTRICITY))
			entity.level().playSound(null, entity.blockPosition(), SCSounds.ELECTRIFIED.event, SoundSource.BLOCKS, 0.25F, 1.0F);

		if (!entity.level().isClientSide() && entity instanceof ServerPlayer player && player.getCamera() instanceof SecurityCamera camera)
			camera.stopViewing(player);
	}
}
