package net.mat0u5.lifeseries.client.mixin;

//? if = 1.21.6 {
/*import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.DashClient;
import net.minecraft.client.renderer.DynamicUniforms;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = DynamicUniforms.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class DynamicUniformsMixin {
	@ModifyVariable(method = "writeTransform", at = @At("HEAD"), argsOnly = true)
	private Vector4fc ghostAlpha(Vector4fc color) {
		float alpha = DashClient.getShaderAlpha();
		return alpha < 1 ? new Vector4f(color.x(), color.y(), color.z(), color.w() * alpha) : color;
	}
}
*///?} else {
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MinecraftServer.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class DynamicUniformsMixin {
	//Empty class to avoid mixin errors
}
//?}
