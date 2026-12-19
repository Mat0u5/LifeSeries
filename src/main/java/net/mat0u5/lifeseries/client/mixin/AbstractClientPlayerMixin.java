package net.mat0u5.lifeseries.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.LifeSeriesClient;
import net.mat0u5.lifeseries.client.features.LifeSkinsClient;
import net.mat0u5.lifeseries.client.features.abilities.ParryClient;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

//? if <= 1.20
//import net.minecraft.resources.Identifier;
//? if > 1.20
import net.minecraft.world.entity.player.PlayerSkin;

@Mixin(value = AbstractClientPlayer.class, priority = 1)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class AbstractClientPlayerMixin {
    //? if <= 1.20 {
    /*@Inject(method = "getSkinTextureLocation", at = @At("HEAD"), cancellable = true)
    public void getSkinTextures(CallbackInfoReturnable<Identifier> cir) {
    *///?} else {
    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    public void getSkinTextures(CallbackInfoReturnable<PlayerSkin> cir) {
    //?}
        if (LifeSeries.modFullyDisabled()) return;
        AbstractClientPlayer abstrPlayer = (AbstractClientPlayer) (Object) this;
        UUID uuid = abstrPlayer.getUUID();
        if (uuid == null) return;
        if (LifeSeriesClient.playerDisguiseUUIDs.containsKey(uuid)) {
            UUID disguisedUUID = LifeSeriesClient.playerDisguiseUUIDs.get(uuid);
            if (LifeSkinsClient.getTexture(disguisedUUID) == null && Minecraft.getInstance().getConnection() != null) {
                for (PlayerInfo entry : Minecraft.getInstance().getConnection().getOnlinePlayers()) {
                    if (OtherUtils.profileId(entry.getProfile()).equals(disguisedUUID)) {
                        //~ if > 1.20 '.getSkinLocation()' -> '.getSkin()' {
                        cir.setReturnValue(entry.getSkin());
                        //~}
                        return;
                    }
                }
            }
            var lifeSkinsLocation = LifeSkinsClient.getTexture(disguisedUUID);
            if (lifeSkinsLocation != null) {
                cir.setReturnValue(lifeSkinsLocation);
            }
        }
    }

    @ModifyReturnValue(method = "getFieldOfViewModifier", at = @At("RETURN"))
    private float modifyPov(float original) {
        if (LifeSeries.modDisabled()) return original;
        return ParryClient.modifyFov((AbstractClientPlayer) (Object) this, original);
    }
}
