package net.mat0u5.lifeseries.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenCreditsClient;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyboardInput.class)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class KeyboardInputMixin {
	@ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
	private boolean preventMovement(boolean down) {
		return down && !SummonClient.isMovementLocked() && !InBetweenCreditsClient.isActive();
	}
}
