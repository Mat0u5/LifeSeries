package net.mat0u5.lifeseries.client.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.entity.rideravager.RideRavager;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.PlayerRideableJumping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public abstract class LocalPlayerMixin {
    @Shadow
    private int jumpRidingTicks;
    @Shadow
    private float jumpRidingScale;

    @Shadow
    public abstract PlayerRideableJumping jumpableVehicle();

    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;aiStep()V"))
    private void onPathLogic(CallbackInfo ci) {
        if (!(jumpableVehicle() instanceof RideRavager ravager)) return;
        if (jumpRidingTicks > 0) {
            if (((LocalPlayer) (Object) this).zza <= 0) jumpRidingTicks = Math.max(jumpRidingTicks - 5, 1);
            jumpRidingScale = Math.min((float) jumpRidingTicks / RideRavager.CHARGE_TICKS, 1);
        }
        ravager.setClientCharge(jumpRidingTicks > 0 ? jumpRidingScale : 0);
    }
}
