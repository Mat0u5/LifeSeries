package net.mat0u5.lifeseries.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.seasons.season.finallife.boogeyman.BoogeymanAnonymizer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.UUID;

//? if >= 26.4 {
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.MinecraftServer;
import java.util.stream.Stream;
//?}

@Mixin(EntitySelector.class)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class EntitySelectorMixin {
    @Shadow @Final private UUID entityUUID;

    @ModifyReturnValue(method = "findEntities", at = @At("RETURN"))
    private List<? extends Entity> hideBoogeymanEntities(List<? extends Entity> original, CommandSourceStack source) {
        if (entityUUID == null) return original;
        return original.stream().filter(entity -> !BoogeymanAnonymizer.hidesFrom(source.getEntity(), entity)).toList();
    }

    @ModifyReturnValue(method = "findPlayers", at = @At("RETURN"))
    private List<ServerPlayer> hideBoogeymanPlayers(List<ServerPlayer> original, CommandSourceStack source) {
        if (entityUUID == null) return original;
        return original.stream().filter(player -> !BoogeymanAnonymizer.hidesFrom(source.getEntity(), player)).toList();
    }

    //? if >= 26.4 {
    @ModifyReturnValue(method = "findSuggestions", at = @At("RETURN"))
    private Stream<? extends Entity> hideBoogeymanSuggestions(Stream<? extends Entity> original, MinecraftServer server, SuggestionContext context) {
        if (entityUUID == null) return original;
        return original.filter(entity -> !BoogeymanAnonymizer.hidesFrom(context.entity(), entity));
    }
    //?}
}
