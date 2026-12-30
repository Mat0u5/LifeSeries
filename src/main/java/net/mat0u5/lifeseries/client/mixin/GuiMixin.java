package net.mat0u5.lifeseries.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.LifeSeriesClient;
import net.mat0u5.lifeseries.client.gui.other.AbilitiesScreen;
import net.mat0u5.lifeseries.client.features.abilities.AbilityChargesClient;
import net.mat0u5.lifeseries.client.features.abilities.SecondWindClient;
import net.mat0u5.lifeseries.client.features.abilities.ShieldBashClient;
import net.mat0u5.lifeseries.client.features.abilities.ThrowWeaponsClient;
import net.mat0u5.lifeseries.client.features.abilities.TridentClient;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.client.utils.ClientUtils;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if > 1.20
import org.spongepowered.asm.mixin.injection.Redirect;

//? if <= 1.20.3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.LocalPlayer;
*///?}
//? if >= 1.21.2 && <= 1.21.5 {
/*import net.minecraft.client.renderer.rendertype.RenderType;
import java.util.function.Function;
*///?}
//? if >= 1.21.6 <= 26.3
//import com.mojang.blaze3d.pipeline.RenderPipeline;
//? if >= 26.4
import net.minecraft.client.gui.GuiPipeline;
//? if >= 1.21
import net.minecraft.client.DeltaTracker;

import net.minecraft.resources.Identifier;

//? if <= 26.1 {
/*import net.minecraft.client.gui.Gui;
@Mixin(value = Gui.class)
*///?} else {
import net.minecraft.client.gui.Hud;
@Mixin(value = Hud.class, priority = 1)
//?}
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class GuiMixin {

    //? if <= 1.20 {
    /*@Inject(method = "renderHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/resources/Identifier;IIIIII)V"), cancellable = true)
    private void customHearts(GuiGraphicsExtractor guiGraphics, Gui.HeartType heartType, int x, int y, int k, boolean isBlinking, boolean isHalf, CallbackInfo ci) {
    *///?} else if <= 1.21 {
    /*@Redirect(method = "renderHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/Identifier;IIII)V"))
    private void customHearts(GuiGraphicsExtractor instance, Identifier identifier, int x, int y, int u, int v) {
    *///?} else if <= 1.21.5 {
    /*@Redirect(method = "renderHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void customHearts(GuiGraphicsExtractor instance, Function<Identifier, RenderType> renderLayers, Identifier identifier, int x, int y, int u, int v) {
    *///?} else if <= 1.21.11 {
    /*@Redirect(method = "renderHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void customHearts(GuiGraphicsExtractor instance, RenderPipeline renderPipeline, Identifier identifier, int x, int y, int u, int v) {
    *///?} else if <= 26.2 {
    /*@Redirect(method = "extractHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void customHearts(GuiGraphicsExtractor instance, RenderPipeline renderPipeline, Identifier identifier, int x, int y, int u, int v) {
    *///?} else if <= 26.3 {
    /*@Redirect(method = "extractHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void customHearts(GuiGraphicsExtractor instance, RenderPipeline renderPipeline, Identifier identifier, int x, int y, int u, int v) {
    *///?} else {
    @Redirect(method = "extractHeart", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void customHearts(GuiGraphicsExtractor instance, GuiPipeline renderPipeline, Identifier identifier, int x, int y, int u, int v) {
    //?}

        //? if <= 1.20 {
        /*if (heartType == Gui.HeartType.CONTAINER) SecondWindClient.onRenderHeartContainer(x, y);
        *///?} else {
        if (identifier.getPath().startsWith("hud/heart/container")) SecondWindClient.onRenderHeartContainer(x, y);
        //?}

        //? if <= 1.20 {
        /*String texturePath = "hud/heart/";
        boolean isHardcore = k > 0;
        if (isHardcore) texturePath += "hardcore_";
        if (isHalf) texturePath += "half";
        else texturePath += "full";
        if (isBlinking) texturePath += "_blinking";
        if (heartType != Gui.HeartType.NORMAL) {
            return;
        }
        *///?} else {
        String texturePath = identifier.getPath();
        //?}
        Identifier customHeart = ClientUtils.customHeart(texturePath);
        if (customHeart == null) {
            if (LifeSeries.isSeason(Seasons.SECRET_LIFE) && texturePath.startsWith("hud/heart/container")) {
                return;
            }
            //? if <= 1.20 {
            /**///?} else if <= 1.21 {
            /*instance.blitSprite(identifier, x, y, u, v);
            ls$afterHeartDraw(instance, identifier, x, y, u, v);
            *///?} else if <= 1.21.5 {
            /*instance.blitSprite(renderLayers, identifier, x, y, u, v);
            ls$afterHeartDraw(instance, renderLayers, identifier, x, y, u, v);
            *///?} else {
            instance.blitSprite(renderPipeline, identifier, x, y, u, v);
            ls$afterHeartDraw(instance, renderPipeline, identifier, x, y, u, v);
            //?}
            return;
        }

        //? if <= 1.20 {
        /*guiGraphics.blit(customHeart, x, y, 0, 0, 9, 9, 9, 9);
        ls$afterHeartDraw(guiGraphics, customHeart, x, y, 0, 0);
        ci.cancel();
        *///? } else if <= 1.21 {
        /*instance.blitSprite(customHeart, x, y, u, v);
        ls$afterHeartDraw(instance, identifier, x, y, u, v);
        *///?} else if <= 1.21.5 {
        /*instance.blitSprite(renderLayers, customHeart, x, y, u, v);
        ls$afterHeartDraw(instance, renderLayers, identifier, x, y, u, v);
        *///?} else {
        instance.blitSprite(renderPipeline, customHeart, x, y, u, v);
        ls$afterHeartDraw(instance, renderPipeline, identifier, x, y, u, v);
        //?}
    }

    //? if <= 1.21.11 {
    /*@Inject(method = "renderHearts", at = @At("HEAD"))
    *///?} else {
    @Inject(method = "extractHearts", at = @At("HEAD"))
    //?}
    private void startRenderingHearts(CallbackInfo ci) {
        SecondWindClient.startHeartRender();
    }

    //? if <= 1.21.11 {
    /*@Inject(method = "renderHearts", at = @At("TAIL"))
    *///?} else {
    @Inject(method = "extractHearts", at = @At("TAIL"))
    //?}
    private void customHeartBorders(GuiGraphicsExtractor guiGraphics, Player player, int x, int y, int rowHeight, int regenHeart, float maxHealth, int health, int displayHealth, int absorption, boolean blink, CallbackInfo ci) {
        SecondWindClient.renderHeartBorders(guiGraphics, maxHealth);
    }

    //? if <= 1.20.5 {
    /*@Inject(method = "renderSlot", at = @At("TAIL"))
    private void overSlot(GuiGraphicsExtractor guiGraphics, int x, int y, float partialTick, Player player, ItemStack stack, int seed, CallbackInfo ci) {
    *///?} else if <= 1.21.11 {
    /*@Inject(method = "renderSlot", at = @At("TAIL"))
    private void overSlot(GuiGraphicsExtractor guiGraphics, int x, int y, DeltaTracker deltaTracker, Player player, ItemStack stack, int seed, CallbackInfo ci) {
    *///?} else if <= 26.3 {
    /*@Inject(method = "extractSlot", at = @At("TAIL"))
    private void overSlot(GuiGraphicsExtractor guiGraphics, int x, int y, DeltaTracker deltaTracker, Player player, ItemStack stack, int seed, CallbackInfo ci) {
    *///?} else {
    @Inject(method = "extractSlot", at = @At("TAIL"))
    private void overSlot(GuiGraphicsExtractor guiGraphics, int x, int y, Player player, ItemStack stack, int seed, CallbackInfo ci) {
    //?}
        AbilityChargesClient.renderCrossbowCharges(guiGraphics, x, y, player, stack);
        ThrowWeaponsClient.renderCooldown(guiGraphics, x, y, player, stack);
    }

    //? if <= 1.20.5 {
    /*@Inject(method = "renderSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V"))
    private void underSlot(GuiGraphicsExtractor guiGraphics, int x, int y, float partialTick, Player player, ItemStack stack, int seed, CallbackInfo ci) {
    *///?} else if <= 1.21.11 {
    /*@Inject(method = "renderSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V"))
    private void underSlot(GuiGraphicsExtractor guiGraphics, int x, int y, DeltaTracker deltaTracker, Player player, ItemStack stack, int seed, CallbackInfo ci) {
    *///?} else if <= 26.3 {
    /*@Inject(method = "extractSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V"))
    private void underSlot(GuiGraphicsExtractor guiGraphics, int x, int y, DeltaTracker deltaTracker, Player player, ItemStack stack, int seed, CallbackInfo ci) {
    *///?} else {
    @Inject(method = "extractSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V"))
    private void underSlot(GuiGraphicsExtractor guiGraphics, int x, int y, Player player, ItemStack stack, int seed, CallbackInfo ci) {
    //?}
        ShieldBashClient.renderShieldBorder(guiGraphics, x, y, player, stack);
        TridentClient.renderOutline(guiGraphics, x, y, player, stack);
    }

    //? if <= 1.20.3 {
    /*@Inject(method = "renderHotbar", at = @At("TAIL"))
    *///?} else if <= 1.21.11 {
    /*@Inject(method = "renderItemHotbar", at = @At("TAIL"))
    *///?} else {
    @Inject(method = "extractItemHotbar", at = @At("TAIL"))
    //?}
    private void abilityCharges(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor guiGraphics) {
        AbilityChargesClient.renderCharges(guiGraphics);
        AbilityChargesClient.renderHotbarIcons(guiGraphics);
        if (LifeSeriesClient.BOOGEYMAN_HEARTBEAT) {
            AbilitiesScreen.heart(guiGraphics, "full", true, guiGraphics.guiWidth() - 22, guiGraphics.guiHeight() - 20, 18, false);
        }
    }

    @Unique
    //? if <= 1.21 {
    /*private void ls$afterHeartDraw(GuiGraphicsExtractor instance, Identifier identifier, int x, int y, int u, int v) {
    *///?} else if <= 1.21.5 {
    /*private void ls$afterHeartDraw(GuiGraphicsExtractor instance, Function<Identifier, RenderType> renderLayers, Identifier identifier, int x, int y, int u, int v) {
    *///?} else if <= 26.3 {
    /*private void ls$afterHeartDraw(GuiGraphicsExtractor instance, RenderPipeline renderPipeline, Identifier identifier, int x, int y, int u, int v) {
    *///?} else {
    private void ls$afterHeartDraw(GuiGraphicsExtractor instance, GuiPipeline renderPipeline, Identifier identifier, int x, int y, int u, int v) {
    //?}
        if (!LifeSeries.isSeason(Seasons.SECRET_LIFE) || LifeSeries.modFullyDisabled()) {
            return;
        }
        String name = identifier.getPath();
        boolean blinking = name.contains("blinking");
        boolean half = name.contains("half");
        String heartName = "container";
        if (blinking) heartName += "_blinking";
        if (half) heartName += "_half";

        var customHeart = IdentifierHelper.lifeseries("secretlife_"+heartName);
        //? if <= 1.20 {
        /*instance.blit(customHeart, x, y, u, v, u, v);
        *///? } else if <= 1.21 {
        /*instance.blitSprite(customHeart, x, y, u, v);
        *///?} else if <= 1.21.5 {
        /*instance.blitSprite(renderLayers, customHeart, x, y, u, v);
        *///?} else {
        instance.blitSprite(renderPipeline, customHeart, x, y, u, v);
        //?}
    }


    //? if <= 1.20.3 {
    /*@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getSleepTimer()I"))
    private int stopSleepDarkness(LocalPlayer instance, Operation<Integer> original) {
        if (!LifeSeries.modDisabled() && LifeSeries.isSeason(Seasons.NICE_LIFE) && !(RenderUtils.getScreen() instanceof InBedChatScreen) && LifeSeriesClient.hideSleepDarkness) {
            return 0;
        }
        return original.call(instance);
    }
    *///?} else if <= 1.20.5 {
    /*@Inject(method = "renderSleepOverlay", at = @At("HEAD"), cancellable = true)
    private void stopSleepDarkness(GuiGraphicsExtractor guiGraphics, float f, CallbackInfo ci) {
        if (!LifeSeries.modDisabled() && LifeSeries.isSeason(Seasons.NICE_LIFE) && !(RenderUtils.getScreen() instanceof InBedChatScreen) && LifeSeriesClient.hideSleepDarkness) {
            ci.cancel();
        }
    }
    *///?} else if <= 1.21.11 {
    /*@Inject(method = "renderSleepOverlay", at = @At("HEAD"), cancellable = true)
    private void stopSleepDarkness(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!LifeSeries.modDisabled() && LifeSeries.isSeason(Seasons.NICE_LIFE) && !(RenderUtils.getScreen() instanceof InBedChatScreen) && LifeSeriesClient.hideSleepDarkness) {
            ci.cancel();
        }
    }
    *///?} else if <= 26.3 {
    /*@Inject(method = "extractSleepOverlay", at = @At("HEAD"), cancellable = true)
    private void stopSleepDarkness(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!LifeSeries.modDisabled() && LifeSeries.isSeason(Seasons.NICE_LIFE) && !(RenderUtils.getScreen() instanceof InBedChatScreen) && LifeSeriesClient.hideSleepDarkness) {
            ci.cancel();
        }
    }
    *///?} else {
    @Inject(method = "extractSleepOverlay", at = @At("HEAD"), cancellable = true)
    private void stopSleepDarkness(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (!LifeSeries.modDisabled() && LifeSeries.isSeason(Seasons.NICE_LIFE) && !(RenderUtils.getScreen() instanceof InBedChatScreen) && LifeSeriesClient.hideSleepDarkness) {
            ci.cancel();
        }
    }
    //?}
}
