package net.mat0u5.lifeseries.client.mixin.compat.flashback;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.LifeSkinsClient;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Pseudo
@Mixin(targets = "com.moulberry.flashback.record.Recorder", remap = false)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class RecorderMixin {
    @Inject(method = "writeCustomSnapshot", at = @At("HEAD"), require = 0)
    private void writeLifeSkins(Consumer<Packet<? super ClientGamePacketListener>> consumer, CallbackInfo ci) {
        LifeSkinsClient.writeReplaySnapshot(consumer);
    }
}
