package net.mat0u5.lifeseries.client.mixin;

//? if <= 1.21 {
/*import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import net.mat0u5.lifeseries.client.render.MaterializingVertexConsumer;
import net.minecraft.client.model.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerModel.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class PlayerModelMixin {
	@ModifyVariable(method = "renderCloak", at = @At("HEAD"), argsOnly = true)
	private VertexConsumer materializeCloak(VertexConsumer consumer, @Local(argsOnly = true) PoseStack poseStack) {
		if (SummonClient.modelProgress >= 1) {
			return consumer;
		}
		return new MaterializingVertexConsumer(consumer, poseStack.last(), SummonClient.modelProgress);
	}
}
*///?} else {
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MinecraftServer.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class PlayerModelMixin {
	//Empty class to avoid mixin errors
}
//?}
