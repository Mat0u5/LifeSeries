package net.mat0u5.lifeseries.client.mixin;

//? if < 1.21.9 {
/*import net.minecraft.server.MinecraftServer;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MinecraftServer.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class ClientMannequinMixin {
    //Empty class to avoid mixin errors
}
*///?} else {

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.features.LifeSkinsClient;
import net.mat0u5.lifeseries.mixin.MannequinAccessor;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.client.entity.ClientMannequin;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientMannequin.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class ClientMannequinMixin {
    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void lifeSkins(CallbackInfoReturnable<PlayerSkin> cir) {
        if (LifeSeries.modFullyDisabled()) return;
        PlayerSkin lifeSkin = LifeSkinsClient.getTexture(OtherUtils.profileId(((MannequinAccessor) (Object) this).ls$getMannequinProfile().partialProfile()));
        if (lifeSkin != null) {
            cir.setReturnValue(lifeSkin);
        }
    }
}
//?}
