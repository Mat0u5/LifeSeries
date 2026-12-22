package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import io.netty.channel.Channel;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = Connection.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public interface ConnectionAccessor {
    @Accessor("channel")
    Channel ls$getChannel();
}
