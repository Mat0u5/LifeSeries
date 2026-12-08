package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if <= 1.20.2
//import net.minecraft.world.item.ItemStack;

@Mixin(value = ThrownTrident.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public interface ThrownTridentAccessor {
    @Accessor("ID_LOYALTY")
    static EntityDataAccessor<Byte> ls$getLoyaltyIDDataAccessor() {
        throw new AssertionError();
    }

    //? if <= 1.20.2 {
    /*@Accessor("tridentItem")
    ItemStack ls$getTridentItem();
    *///?}
}
