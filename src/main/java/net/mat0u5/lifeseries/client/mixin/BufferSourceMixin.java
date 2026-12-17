package net.mat0u5.lifeseries.client.mixin;

//? if <= 1.21.6 {
/*import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.DashClient;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = MultiBufferSource.BufferSource.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class BufferSourceMixin {
	@ModifyVariable(method = "getBuffer", at = @At("HEAD"), argsOnly = true)
	private RenderType ghostBlockItems(RenderType renderType) {
		return DashClient.isRenderingGhost() && renderType == Sheets.cutoutBlockSheet() ? DashClient.ghostRenderType(TextureAtlas.LOCATION_BLOCKS) : renderType;
	}
}
*///?} else {
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = MinecraftServer.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class BufferSourceMixin {
	//Empty class to avoid mixin errors
}
//?}
