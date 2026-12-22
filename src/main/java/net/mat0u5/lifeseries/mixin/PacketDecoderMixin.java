package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.mat0u5.lifeseries.seasons.season.finallife.boogeyman.BoogeymanAnonymizer;
import net.minecraft.network.PacketDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = PacketDecoder.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class PacketDecoderMixin {
    @Inject(method = "decode", at = @At("HEAD"))
    private void restoreBoogeymanUUID(ChannelHandlerContext ctx, ByteBuf in, List<Object> out, CallbackInfo ci) {
        BoogeymanAnonymizer.rewriteIncoming(ctx, in);
    }
}
