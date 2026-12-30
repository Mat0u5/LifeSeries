package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

//? if >= 1.20.5 {
import net.minecraft.core.component.PatchedDataComponentMap;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
//?}

@Mixin(value = ItemStack.class, priority = 3)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public interface ItemStackAccessor {
    //? if >= 1.20.5 {
    @Mutable
    @Accessor("components")
    void ls$setComponents(PatchedDataComponentMap components);
    //?}
}
