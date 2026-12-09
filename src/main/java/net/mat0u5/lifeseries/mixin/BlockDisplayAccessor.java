package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.BlockDisplay.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public interface BlockDisplayAccessor {
    @Invoker("setBlockState")
    void ls$setBlockState(BlockState state);
}
