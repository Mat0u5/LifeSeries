package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.seasons.season.Season;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.WorldBorderCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.mat0u5.lifeseries.LifeSeries.seasonConfig;

@Mixin(value = WorldBorderCommand.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public class WorldBorderCommandMixin {
    @Inject(method = "setSize", at = @At("TAIL"))
    private static void onSizeUpdated(CommandSourceStack commandSourceStack, double d, long l, CallbackInfoReturnable<Integer> cir) {
        MinecraftServer server = commandSourceStack.getServer();
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        ServerLevel nether = server.getLevel(Level.NETHER);
        ServerLevel end = server.getLevel(Level.END);
        if (overworld != null) seasonConfig.setSilently(seasonConfig.WORLDBORDER_SIZE, (int)overworld.getWorldBorder().getLerpTarget());
        //? if >= 1.21.9 {
        if (nether != null) seasonConfig.setSilently(seasonConfig.WORLDBORDER_NETHER_SIZE, (int)nether.getWorldBorder().getLerpTarget());
        if (end != null) seasonConfig.setSilently(seasonConfig.WORLDBORDER_END_SIZE, (int)end.getWorldBorder().getLerpTarget());
        //?}
        Season.checkIncorrectSpawn();
    }

    @Inject(method = "setCenter", at = @At("TAIL"))
    private static void onCenterUpdated(CommandSourceStack commandSourceStack, Vec2 center, CallbackInfoReturnable<Integer> cir) {
        Season.checkIncorrectSpawn();
    }
}
