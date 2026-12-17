package net.mat0u5.lifeseries.client.mixin;

//? if <= 1.21.11 {
/*import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.DashClient;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Material.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class MaterialMixin {
	@Shadow
	@Final
	private Identifier atlasLocation;

	@Inject(method = "renderType", at = @At("HEAD"), cancellable = true)
	private void ghostRenderType(CallbackInfoReturnable<RenderType> cir) {
		if (DashClient.isRenderingGhost()) {
			cir.setReturnValue(DashClient.ghostRenderType(atlasLocation));
		}
	}
}
*///?} else {
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MinecraftServer.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class MaterialMixin {
	//Empty class to avoid mixin errors
}
//?}
