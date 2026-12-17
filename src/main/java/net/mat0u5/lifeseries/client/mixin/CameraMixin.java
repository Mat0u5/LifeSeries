package net.mat0u5.lifeseries.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import net.mat0u5.lifeseries.seasons.season.wildlife.morph.MorphComponent;
import net.mat0u5.lifeseries.seasons.season.wildlife.morph.MorphManager;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 1.21.6
import net.minecraft.world.entity.ai.attributes.Attributes;

@Mixin(Camera.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class CameraMixin {
    @Shadow
    private Entity entity;

    //? if <= 1.21.11 {
    /*@Inject(method = "setup", at = @At("HEAD"))
    *///?} else {
    @Inject(method = "alignWithEntity", at = @At("HEAD"))
    //?}
    private void forceCamera(CallbackInfo ci, @Local(argsOnly = true) float partialTick) {
        SummonClient.forceCameraLook(partialTick);
    }

    //? if <= 1.20.5 {
    /*@ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(D)D"), index = 0)
    private double modifyEntityScale(double originalDistance) {
    *///?} else if <= 1.21.11 {
    /*@ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"), index = 0)
    private float modifyEntityScale(float originalDistance) {
    *///?} else {
    @ModifyArg(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"), index = 0)
    private float modifyEntityScale(float originalDistance) {
    //?}
        if (!(entity instanceof Player player) || LifeSeries.modFullyDisabled()) return originalDistance;
        MorphComponent morphComponent = MorphManager.getOrCreateComponent(player);
        if (morphComponent.isMorphed()) {
            LivingEntity dummy = morphComponent.getDummy();
            if (dummy != null) {
                //~ if > 1.20.3 '.height' -> '.height()' {
                float playerHeight = player.getDimensions(Pose.STANDING).height();
                float morphedHeight = dummy.getDimensions(Pose.STANDING).height();
                //~}
                float heightScale = morphedHeight / playerHeight;
                float cameraDistance = 4.0F;
                //? if >= 1.21.6 {
                cameraDistance = (float)player.getAttributeValue(Attributes.CAMERA_DISTANCE);
                 //?}
                return heightScale * cameraDistance;
            }
        }
        return originalDistance;
    }
}