package net.mat0u5.lifeseries.mixin.compat.voicechat;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.seasons.season.finallife.boogeyman.BoogeymanAnonymizer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Pseudo
@Mixin(targets = "de.maxhenkel.voicechat.voice.common.NetworkMessage", remap = false)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class VoicechatNetworkMessageMixin {
    @ModifyArg(method = "writeServer", at = @At(value = "INVOKE", target = "Lde/maxhenkel/voicechat/voice/server/Server;getSecret(Ljava/util/UUID;)Lde/maxhenkel/voicechat/voice/common/Secret;"), require = 0)
    private UUID captureReceiver(UUID receiver) {
        BoogeymanAnonymizer.voiceReceiver.set(receiver);
        return receiver;
    }

    @ModifyArg(method = "write", at = @At(value = "INVOKE", target = "Lde/maxhenkel/voicechat/voice/common/Secret;encrypt([B)[B"), require = 0)
    private byte[] hideBoogeymanVoice(byte[] bytes) {
        return BoogeymanAnonymizer.rewriteVoice(bytes);
    }

    // Support older SVC versions
    //? if < 1.21.9 {
    /*@SuppressWarnings("UnresolvedMixinReference")
    @ModifyArg(method = "writeServer", at = @At(value = "INVOKE", target = "Lde/maxhenkel/voicechat/voice/server/Server;getSecret(Ljava/util/UUID;)Ljava/util/UUID;"), require = 0)
    private UUID captureReceiverOld(UUID receiver) {
        BoogeymanAnonymizer.voiceReceiver.set(receiver);
        return receiver;
    }

    @SuppressWarnings("UnresolvedMixinReference")
    @ModifyArg(method = "write", at = @At(value = "INVOKE", target = "Lde/maxhenkel/voicechat/voice/common/AES;encrypt(Ljava/util/UUID;[B)[B"), index = 1, require = 0)
    private byte[] hideBoogeymanVoiceOld(byte[] bytes) {
        return BoogeymanAnonymizer.rewriteVoice(bytes);
    }
    *///?}

    @Inject(method = "writeServer", at = @At("RETURN"), require = 0)
    private void clearReceiver(CallbackInfoReturnable<byte[]> cir) {
        BoogeymanAnonymizer.voiceReceiver.remove();
    }
}
