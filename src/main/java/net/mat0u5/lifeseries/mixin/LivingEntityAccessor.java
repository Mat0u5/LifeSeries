package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public interface LivingEntityAccessor {
    /**
     * Used in {@link net.mat0u5.lifeseries.entity.rideravager.RideRavager} in <= 1.21
     */
    @Accessor("jumping")
    boolean ls$isJumping();
}
