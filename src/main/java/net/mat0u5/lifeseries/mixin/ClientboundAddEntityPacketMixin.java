package net.mat0u5.lifeseries.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.LifeSeries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientboundAddEntityPacket.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class ClientboundAddEntityPacketMixin {
    @Shadow
    @Final
    private EntityType<?> type;

    @Shadow
    @Final
    @Mutable
    private int data;

    @Inject(method = "<init>(ILjava/util/UUID;DDDFFLnet/minecraft/world/entity/EntityType;ILnet/minecraft/world/phys/Vec3;D)V", at = @At("RETURN"))
    private void sendName(CallbackInfo ci) {
        String name = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
        if (name.startsWith(LifeSeries.MOD_ID + ":")) {
            data = name.hashCode();
        }
    }

    @ModifyReturnValue(method = "getType", at = @At("RETURN"))
    private EntityType<?> receiveName(EntityType<?> original) {
        for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            String name = BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString();
            if (name.startsWith(LifeSeries.MOD_ID + ":") && name.hashCode() == data) {
                return entityType;
            }
        }
        return original;
    }
}
