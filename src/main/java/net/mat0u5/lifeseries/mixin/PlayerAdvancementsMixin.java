package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.seasons.season.finallife.boogeyman.FinalLifeBoogeymanManager;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerAdvancements.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class PlayerAdvancementsMixin {
    @Shadow
    private ServerPlayer player;

    @Inject(method = "award", at = @At("HEAD"))
    private void checkHideAdvancement(CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        FinalLifeBoogeymanManager.hideAdvancementMessage = FinalLifeBoogeymanManager.isFinalLifeBoogeyman(player);
    }

    @Inject(method = "award", at = @At("RETURN"))
    private void stopHideAdvancement(CallbackInfoReturnable<Boolean> cir) {
        FinalLifeBoogeymanManager.hideAdvancementMessage = false;
    }
}
