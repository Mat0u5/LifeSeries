package net.mat0u5.lifeseries.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.DashClient;
import net.mat0u5.lifeseries.client.features.abilities.InvisibilityClient;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if <= 1.21.6 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?} else {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mat0u5.matlib.client.utils.interfaces.IEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
//?}
//? if >= 1.21.11 <= 26.2 {
/*import net.mat0u5.lifeseries.client.LifeSeriesClient;
import net.mat0u5.lifeseries.client.render.ClientRenderer;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}
//? if >= 26.3 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.mat0u5.lifeseries.client.render.inbetween.InBetweenShaders;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
//?}
//? if > 26.3 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.LevelTargetBundle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//?}

@Mixin(value = LevelRenderer.class, priority = 1)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class LevelRendererMixin {
    /**
     * For >= 26.3, located in:
     * {@link CloudRendererMixin}
     */
    //? if >= 1.21.11 <= 26.2 {
    /*//? if neoforge {
    /^@ModifyVariable(method = "addCloudsPass*", at = @At("HEAD"), index = 7, argsOnly = true)
    ^///?} else {
    @ModifyVariable(method = "addCloudsPass", at = @At("HEAD"), index = 7, argsOnly = true)
    //?}
    private int setCloudColor(int value) {
        return ClientRenderer.modifyColor(value, LifeSeriesClient.cloudColor, LifeSeriesClient.cloudColorSetMode, LifeSeriesClient.cachedFogRenderColor);
    }
    *///?}

    //? if = 26.3 {
    /*@WrapMethod(method = "executeClassicTransparency")
    private void copyInBetweenDepth(ChunkSectionsToRender chunks, FeatureRenderDispatcher.PreparedFrame frame, RenderPass renderPass, Operation<Void> original) {
        InBetweenShaders.copySceneDepth(renderPass, pass -> {}, pass -> original.call(chunks, frame, pass));
    }
    *///?} else if > 26.3 {
    @Shadow @Final private LevelTargetBundle targets;

    @WrapMethod(method = "executeClassicTransparency")
    private void copyInBetweenDepth(ChunkSectionsToRender chunks, ChunkSectionsToRender.ImprovedFogTextures fog, FeatureRenderDispatcher.PreparedFrame frame, RenderPass renderPass, boolean hasWaterMask, Operation<Void> original) {
        InBetweenShaders.copySceneDepth(renderPass,
                pass -> pass.setUniform("WaterMaskSampler", targets.waterMask.get().getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)),
                pass -> original.call(chunks, fog, frame, pass, hasWaterMask));
    }
    //?}

    //? if <= 1.21.6 {
    /*@Inject(method = "renderEntity", at = @At("TAIL"))
    private void submitGhoseEntities(Entity entity, double camX, double camY, double camZ, float partialTick, PoseStack poseStack, MultiBufferSource buffers, CallbackInfo ci) {
        if (DashClient.hasTrail(entity)) ls$renderGhosts(entity, camX, camY, camZ, partialTick, poseStack);
    }

    @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
    private void translucentPlayers(Entity entity, double camX, double camY, double camZ, float partialTick, PoseStack poseStack, MultiBufferSource buffers, CallbackInfo ci) {
        if (!InvisibilityClient.isTranslucent(entity)) return;
        ci.cancel();
        ls$renderGhosts(entity, camX, camY, camZ, partialTick, poseStack);
    }

    @Unique
    private void ls$renderGhosts(Entity entity, double camX, double camY, double camZ, float partialTick, PoseStack poseStack) {
        double x = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double y = Mth.lerp(partialTick, entity.yOld, entity.getY());
        double z = Mth.lerp(partialTick, entity.zOld, entity.getZ());
        //? if <= 1.21 {
        /^float yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        ^///?}
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        int light = dispatcher.getPackedLightCoords(entity, partialTick);
        Matrix4f pose = new Matrix4f(poseStack.last().pose());
        Matrix3f normal = new Matrix3f(poseStack.last().normal());
        Runnable render = () -> {
            PoseStack ghostPoseStack = new PoseStack();
            ghostPoseStack.last().pose().set(pose);
            ghostPoseStack.last().normal().set(normal);
            MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
            bufferSource.endBatch();
            DashClient.GhostRenderer renderer = (dx, dy, dz) -> {
                //? if <= 1.21 {
                /^dispatcher.render(entity, x - camX + dx, y - camY + dy, z - camZ + dz, yRot, partialTick, ghostPoseStack, bufferSource, light);
                ^///?} else {
                dispatcher.render(entity, x - camX + dx, y - camY + dy, z - camZ + dz, partialTick, ghostPoseStack, bufferSource, light);
                //?}
            };
            if (InvisibilityClient.isTranslucent(entity)) {
                DashClient.renderTranslucent(InvisibilityClient.getAlpha(entity), () -> {
                    renderer.render(0, 0, 0);
                    bufferSource.endBatch();
                });
            }
            DashClient.forEachGhost(entity, x, y, z, renderer, bufferSource::endBatch);
        };
        if (Minecraft.useShaderTransparency()) {
            render.run();
        }
        else {
            DashClient.deferGhosts(render);
        }
    }
    *///?} else {
    //? if <= 1.21.11 {
    /*@WrapOperation(method = "submitEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"))
    *///?} else {
    @WrapOperation(method = "submitEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/client/renderer/state/level/CameraRenderState;DDDLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V"))
    //?}
    private void submitGhoseEntities(EntityRenderDispatcher dispatcher, EntityRenderState state, CameraRenderState camera, double x, double y, double z, PoseStack poseStack, SubmitNodeCollector collector, Operation<Void> original) {
        Entity entity = state instanceof IEntityRenderState accessor ? accessor.ml$getEntity() : null;
        boolean translucent = InvisibilityClient.isTranslucent(entity);
        if (!translucent) original.call(dispatcher, state, camera, x, y, z, poseStack, collector);
        if (entity == null || (!translucent && !DashClient.hasTrail(entity))) return;
        Runnable render = () -> {
            DashClient.GhostRenderer renderer = (dx, dy, dz) -> dispatcher.submit(state, camera, x + dx, y + dy, z + dz, new PoseStack(), collector);
            if (translucent) DashClient.renderTranslucent(InvisibilityClient.getAlpha(entity), () -> renderer.render(0, 0, 0));
            DashClient.forEachGhost(entity, state.x, state.y, state.z, renderer, () -> {});
        };
        //? if <= 26.1 {
        /*DashClient.deferGhosts(render);
        *///?} else {
        render.run();
        //?}
    }
    //?}
}
