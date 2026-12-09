package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public interface EntityRidingAccessor {
    @Accessor("vehicle")
    void ls$setVehicle(Entity vehicle);

    @Invoker("addPassenger")
    void ls$addPassenger(Entity passenger);
}
