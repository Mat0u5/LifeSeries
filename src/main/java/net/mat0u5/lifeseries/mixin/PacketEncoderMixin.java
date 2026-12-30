package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.mat0u5.lifeseries.seasons.season.finallife.boogeyman.BoogeymanAnonymizer;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PacketEncoder.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public abstract class PacketEncoderMixin {
    @Shadow
    protected abstract void encode(ChannelHandlerContext ctx, Packet<?> packet, ByteBuf out) throws Exception;

    @Inject(method = "encode(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;Lio/netty/buffer/ByteBuf;)V", at = @At("HEAD"), cancellable = true)
    private void hideBoogeymanChatSession(ChannelHandlerContext ctx, Packet<?> packet, ByteBuf out, CallbackInfo ci) throws Exception {
        Packet<?> filtered = BoogeymanAnonymizer.filterPacket(ctx, packet);
        if (filtered == packet) return;
        encode(ctx, filtered, out);
        ci.cancel();
    }

    @Inject(method = "encode(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;Lio/netty/buffer/ByteBuf;)V", at = @At("RETURN"))
    private void hideBoogeymanUUID(ChannelHandlerContext ctx, Packet<?> packet, ByteBuf out, CallbackInfo ci) {
        BoogeymanAnonymizer.rewriteOutgoing(ctx, out);
    }
}
