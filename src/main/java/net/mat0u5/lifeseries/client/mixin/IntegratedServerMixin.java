package net.mat0u5.lifeseries.client.mixin;

import com.mojang.authlib.GameProfile;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;
import java.util.UUID;

//? if >= 1.21.9
import net.minecraft.server.players.NameAndId;

@Mixin(value = IntegratedServer.class, priority = 1)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public abstract class IntegratedServerMixin {

    @Inject(method = "isSingleplayerOwner", at = @At("HEAD"), cancellable = true)
    //? if <= 1.21.8 {
    /*private void ownerByUuid(GameProfile profile, CallbackInfoReturnable<Boolean> cir) {
        UUID id = OtherUtils.profileId(profile);
    *///?} else {
    private void ownerByUuid(NameAndId nameAndId, CallbackInfoReturnable<Boolean> cir) {
        UUID id = nameAndId.id();
    //?}
        GameProfile owner = ((IntegratedServer) (Object) this).getSingleplayerProfile();
        cir.setReturnValue(owner != null && Objects.equals(OtherUtils.profileId(owner), id));
    }
}
