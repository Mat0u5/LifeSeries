package net.mat0u5.lifeseries.client.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.client.features.abilities.ParryClient;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import net.mat0u5.lifeseries.client.features.abilities.ThrowEndCrystalsClient;
import net.mat0u5.lifeseries.client.features.abilities.ThrowWeaponsClient;
import net.mat0u5.lifeseries.client.features.abilities.TridentClient;
import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if <= 1.21 {
/*import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Unique;
import java.util.List;
*///?} else {
import net.mat0u5.matlib.client.utils.interfaces.IEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.LivingEntity;
//?}

@Mixin(value = HumanoidModel.class, priority = 1)
@MixinEnvironment(value = "client", type = MixinEnvironment.Env.CLIENT)
public class HumanoidModelMixin {
	//? if <= 1.21 {
	/*@Unique
	private boolean ls$wasEmerging;

	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
	private void resetEmergingPose(LivingEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, CallbackInfo ci) {
		HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
		if (ls$wasEmerging) {
			List.of(model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg).forEach(ModelPart::resetPose);
		}
		ls$wasEmerging = SummonClient.isBeingSummoned(entity);
	}

	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void emergeAnimation(LivingEntity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, CallbackInfo ci) {
		TridentClient.poseSpinningArm((HumanoidModel<?>) (Object) this, entity);
		ThrowEndCrystalsClient.poseHoldingArms((HumanoidModel<?>) (Object) this, entity);
		ThrowWeaponsClient.posePullingArm((HumanoidModel<?>) (Object) this, entity);
		ParryClient.poseArm((HumanoidModel<?>) (Object) this, entity);
		SummonClient.modelProgress = SummonClient.getMaterializeProgress(entity);
		if (age == 0) return;
		if (SummonClient.isBeingSummoned(entity)) {
			SummonClient.animateEntity((HumanoidModel<?>) (Object) this, entity);
		}
	}
	*///?} else {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
	private void emergeAnimation(HumanoidRenderState state, CallbackInfo ci) {
		if (!(state instanceof IEntityRenderState accessor)) return;
		SummonClient.modelProgress = SummonClient.getMaterializeProgress(accessor.ml$getEntity());
		if (accessor.ml$getEntity() instanceof LivingEntity entity) {
			TridentClient.poseSpinningArm((HumanoidModel<?>) (Object) this, entity);
			ThrowEndCrystalsClient.poseHoldingArms((HumanoidModel<?>) (Object) this, entity);
			ThrowWeaponsClient.posePullingArm((HumanoidModel<?>) (Object) this, entity);
			ParryClient.poseArm((HumanoidModel<?>) (Object) this, entity);
		}
		if (!SummonClient.isBeingSummoned(accessor.ml$getEntity())) return;
		SummonClient.animateEntity((HumanoidModel<?>) (Object) this, accessor.ml$getEntity());
	}
	//?}
}
