package net.mat0u5.lifeseries.client.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.features.abilities.GrapplingCrossbowClient;
import net.mat0u5.lifeseries.client.features.abilities.ParryClient;
import net.mat0u5.lifeseries.client.features.abilities.ShieldBashClient;
import net.mat0u5.lifeseries.client.features.abilities.SmokeScreenClient;
import net.mat0u5.lifeseries.client.features.abilities.ThrowWeaponsClient;
import net.mat0u5.lifeseries.client.features.abilities.TridentClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenCreditsClient;
import net.mat0u5.lifeseries.config.WorldConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >= 26.1 {
import net.minecraft.world.level.gamerules.GameRules;
import java.util.Optional;
//?}

@Mixin(value = Minecraft.class, priority = 1)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public abstract class MinecraftMixin {

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void onKeyPress(CallbackInfo ci) {
        ThrowWeaponsClient.onKeyPress();
        ShieldBashClient.onKeyPress();
        GrapplingCrossbowClient.onKeyPress();
        TridentClient.onKeyPress();
        ParryClient.onKeyPress();
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void cancelAttack(boolean down, CallbackInfo ci) {
        if (GrapplingCrossbowClient.shouldCancelClick() || TridentClient.shouldCancelAttack() || ThrowWeaponsClient.shouldCancelAttack() || ParryClient.shouldCancelAttack()) ci.cancel();
    }

    @Inject(method = "pauseGame", at = @At("HEAD"), cancellable = true)
    private void cancelPause(CallbackInfo ci) {
        if (LifeSeries.modDisabled()) return;
        if (InBetweenCreditsClient.isActive()) {
            InBetweenCreditsClient.onPausePressed();
            ci.cancel();
        }
    }

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void forceGlowing(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (SmokeScreenClient.isAffected(entity)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "doWorldLoad", at = @At("HEAD"))
    //? if <= 1.20.2 {
    /*private void acknowledgeWorldLoad(String string, LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, WorldStem worldStem, boolean bl, CallbackInfo ci) {
    *///?} else if <= 1.21.11 {
    /*private void acknowledgeWorldLoad(LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, WorldStem worldStem, boolean bl, CallbackInfo ci) {
    *///?} else {
    private void acknowledgeWorldLoad(LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, WorldStem worldStem, Optional<GameRules> gameRules, boolean newWorld, CallbackInfo ci) {
    //?}
        if (LifeSeries.modFullyDisabled()) return;
        WorldConfig worldConfig = new WorldConfig(levelStorageAccess);
        if (worldConfig.acknowledged()) return;
        worldConfig.setProperty("acknowledged", "true");
    }
}
