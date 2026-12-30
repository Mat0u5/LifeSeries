package net.mat0u5.lifeseries.client.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.features.abilities.DashClient;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import net.mat0u5.lifeseries.client.features.abilities.TridentClient;
import net.mat0u5.lifeseries.client.gui.EmptySleepScreen;
import net.mat0u5.lifeseries.client.gui.trivia.NewQuizScreen;
import net.mat0u5.lifeseries.client.gui.trivia.QuizScreen;
import net.mat0u5.lifeseries.client.gui.trivia.VotingScreen;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if > 1.21.2 {
import net.minecraft.client.renderer.item.ItemStackRenderState;
//?}
//? if <= 1.21.2
//import net.minecraft.world.item.ItemStack;
//? if <= 1.21.6 {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?} else {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?}
//? if = 1.21.2 {
/*import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
*///?} else if >= 1.21.4 {
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
//?}
//? if >= 1.21.2
import net.mat0u5.matlib.client.utils.interfaces.IEntityRenderState;

@Mixin(value = ItemInHandLayer.class, priority = 1)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class ItemInHandLayerMixin {
    //? if <= 1.21 {
    /*@ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), index = 2, argsOnly = true)
    private ItemStack noHandItem(ItemStack value) {
    *///?} else if <= 1.21.2 {
    /*@ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), index = 3, argsOnly = true)
    private ItemStack noHandItem(ItemStack value) {
    *///?} else if <= 1.21.6 {
    /*@ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), index = 2, argsOnly = true)
    private ItemStackRenderState noHandItem(ItemStackRenderState value) {
    *///?} else {
    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), index = 2, argsOnly = true)
    private ItemStackRenderState noHandItem(ItemStackRenderState value) {
    //?}
        if (!LifeSeries.modDisabled() && LifeSeries.isSeason(Seasons.NICE_LIFE) && (RenderUtils.getScreen() instanceof EmptySleepScreen || (RenderUtils.getScreen() instanceof NewQuizScreen quizScreen && !quizScreen.shouldCloseOnEsc()) || (RenderUtils.getScreen() instanceof QuizScreen quizScreenOld && !quizScreenOld.shouldCloseOnEsc()) || RenderUtils.getScreen() instanceof VotingScreen)) {
            //? if <= 1.21.2 {
            /*return ItemStack.EMPTY;
            *///?} else {
            value.clear();
            return value;
            //?}
        }
        return value;
    }

    //? if <= 1.21 {
    /*@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void armAdditionss(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) MultiBufferSource buffers, @Local(argsOnly = true) int light) {
    *///?} else if <= 1.21.2 {
    /*@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void armAdditions(CallbackInfo ci, @Local(argsOnly = true) LivingEntityRenderState state, @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) MultiBufferSource buffers, @Local(argsOnly = true) int light) {
    *///?} else if <= 1.21.6 {
    /*@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void armAdditions(CallbackInfo ci, @Local(argsOnly = true) ArmedEntityRenderState state, @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) MultiBufferSource buffers, @Local(argsOnly = true) int light) {
    *///?} else {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void armAdditions(CallbackInfo ci, @Local(argsOnly = true) ArmedEntityRenderState state, @Local(argsOnly = true) HumanoidArm arm, @Local(argsOnly = true) PoseStack poseStack, @Local(argsOnly = true) SubmitNodeCollector buffers, @Local(argsOnly = true) int light) {
    //?}
        //? if >= 1.21.2
        if (!(state instanceof IEntityRenderState accessor) || !(accessor.ml$getEntity() instanceof LivingEntity entity)) return;
        if (SummonClient.hidesItems(entity)) {
            ci.cancel();
            return;
        }
        if (!TridentClient.isSpinningWithHand(entity, arm == entity.getMainArm())) return;

        ci.cancel();
        poseStack.pushPose();

        ArmedModel model = (ArmedModel) ((RenderLayer<?, ?>) (Object) this).getParentModel();
        //? if <= 1.21.6 {
        /*model.translateToHand(arm, poseStack);
        *///?} else {
        model.translateToHand(state, arm, poseStack);
        //?}
        TridentClient.applyThirdPersonSpin(poseStack);
        TridentClient.renderSpinningTrident(poseStack, buffers, entity, light);
        poseStack.popPose();
    }

    //? if <= 1.21.6 {
    /*@Inject(method = "render", at = @At("HEAD"), cancellable = true)
    *///?} else {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    //?}
    private void hideDashGhostItems(CallbackInfo ci) {
        if (DashClient.hidesItems()) ci.cancel();
    }
}