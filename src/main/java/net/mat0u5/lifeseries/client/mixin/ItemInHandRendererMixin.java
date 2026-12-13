package net.mat0u5.lifeseries.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.InvisibilityClient;
import net.mat0u5.lifeseries.client.features.abilities.ShieldBashClient;
import net.mat0u5.lifeseries.client.features.abilities.ThrowWeaponsClient;
import net.mat0u5.lifeseries.client.features.abilities.TridentClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <= 1.21.6 {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?} else {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?}

//? if <= 26.2 {
/*import net.minecraft.client.renderer.ItemInHandRenderer;
@Mixin(value = ItemInHandRenderer.class)
*///?} else {
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
@Mixin(value = FirstPersonHandsAndItemsRenderer.class)
//?}
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class ItemInHandRendererMixin {
    //? if <= 26.1 {
    /*@Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER, ordinal = 0))
    *///?} else {
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER, ordinal = 0))
    //?}
    private void onArmAnim(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) InteractionHand hand) {
        ShieldBashClient.applyShieldThrust(poseStack, hand);
    }

    //? if <= 26.1 {
    /*@Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V", shift = At.Shift.AFTER))
    *///?} else if <= 26.2 {
    /*@Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V", shift = At.Shift.AFTER))
    *///?} else {
    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V", shift = At.Shift.AFTER))
    //?}
    private void pullThrowableWeapon(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) InteractionHand hand) {
        ThrowWeaponsClient.applyFirstPersonPull(poseStack, hand);
    }

    //? if <= 26.1 {
    /*@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    *///?} else {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    //?}
    //? if <= 1.21.6 {
    /*private void armAdditions(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) MultiBufferSource buffers, @Local(argsOnly = true) int light) {
    *///?} else {
    private void armAdditions(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) SubmitNodeCollector buffers, @Local(argsOnly = true) int light) {
    //?}
        if (InvisibilityClient.isInvisible()) {
            ci.cancel();
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !TridentClient.isSpinningWithHand(player, hand == InteractionHand.MAIN_HAND)) return;

        ci.cancel();
        poseStack.pushPose();
        TridentClient.applyFirstPersonSpin(poseStack);
        TridentClient.renderSpinningTrident(poseStack, buffers, player, light);
        poseStack.popPose();
    }
}
