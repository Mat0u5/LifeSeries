package net.mat0u5.lifeseries.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.TridentClient;
import net.mat0u5.lifeseries.client.entity.grapplinghook.GrapplingHookRenderer;
import net.minecraft.client.renderer.entity.ThrownTridentRenderer;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <= 1.21.6
//import net.minecraft.client.renderer.MultiBufferSource;
//? if >= 1.21.2 {
import net.minecraft.client.renderer.entity.state.ThrownTridentRenderState;
import org.spongepowered.asm.mixin.Unique;
import java.util.Map;
import java.util.WeakHashMap;
//?}
//? if >= 1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?}

@Mixin(value = ThrownTridentRenderer.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class ThrownTridentRendererMixin {
    //? if <= 1.21 {
    /*@Inject(method = "render(Lnet/minecraft/world/entity/projectile/ThrownTrident;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("TAIL"))
    private void onPrepareRender(ThrownTrident trident, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
        Vec3[] lead = TridentClient.getLead(trident, partialTicks);
        if (lead == null) return;
        poseStack.pushPose();
        poseStack.translate((float) lead[0].x, (float) lead[0].y, (float) lead[0].z);
        GrapplingHookRenderer.renderLine(poseStack, buffers, lead[1]);
        poseStack.popPose();
    }
    *///?} else {
    @Unique
    private static final Map<ThrownTridentRenderState, Vec3[]> ls$leads = new WeakHashMap<>();

    //? if <= 1.21.9 {
    /*@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/projectile/ThrownTrident;Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;F)V", at = @At("TAIL"))
    *///?} else {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/projectile/arrow/ThrownTrident;Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;F)V", at = @At("TAIL"))
    //?}
    private void onPrepareRender(ThrownTrident trident, ThrownTridentRenderState state, float partialTicks, CallbackInfo ci) {
        Vec3[] lead = TridentClient.getLead(trident, partialTicks);
        if (lead == null) {
            ls$leads.remove(state);
        }
        else {
            ls$leads.put(state, lead);
        }
    }
    //?}

    //? if >= 1.21.2 && <= 1.21.6 {
    /*@Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("TAIL"))
    private void onRender(ThrownTridentRenderState state, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
        Vec3[] lead = ls$leads.get(state);
        if (lead == null) return;
        poseStack.pushPose();
        poseStack.translate((float) lead[0].x, (float) lead[0].y, (float) lead[0].z);
        GrapplingHookRenderer.renderLine(poseStack, buffers, lead[1]);
        poseStack.popPose();
    }
    *///?} else if >= 1.21.9 {
    //? if <= 1.21.11 {
    /*@Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V", at = @At("TAIL"))
    *///?} else {
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ThrownTridentRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("TAIL"))
    //?}
    private void onRender(ThrownTridentRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
        Vec3[] lead = ls$leads.get(state);
        if (lead == null) return;
        poseStack.pushPose();
        poseStack.translate((float) lead[0].x, (float) lead[0].y, (float) lead[0].z);
        GrapplingHookRenderer.submitLine(poseStack, submitNodeCollector, lead[1]);
        poseStack.popPose();
    }
    //?}
}
