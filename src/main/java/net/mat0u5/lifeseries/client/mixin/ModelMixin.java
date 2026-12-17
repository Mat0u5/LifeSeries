package net.mat0u5.lifeseries.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import net.mat0u5.lifeseries.client.render.MaterializingVertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if <= 1.21 {
/*import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.PlayerModel;
@Mixin({AgeableListModel.class, PlayerModel.class})
*///?} else {
import net.minecraft.client.model.Model;
@Mixin(Model.class)
//?}
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class ModelMixin {
	//? if <= 1.20.5 {
	/*@ModifyVariable(method = {"renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V", "renderCloak"}, at = @At("HEAD"), argsOnly = true)
	*///?} else if <= 1.21 {
	/*@ModifyVariable(method = {"renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", "renderCloak"}, at = @At("HEAD"), argsOnly = true)
	*///?} else {
	@ModifyVariable(method = "renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", at = @At("HEAD"), argsOnly = true)
	//?}
	private VertexConsumer materializePlayer(VertexConsumer consumer, @Local(argsOnly = true) PoseStack poseStack) {
		if (SummonClient.modelProgress >= 1 || !((Object) this instanceof HumanoidModel)) {
			return consumer;
		}
		return new MaterializingVertexConsumer(consumer, poseStack.last(), SummonClient.modelProgress);
	}
}
