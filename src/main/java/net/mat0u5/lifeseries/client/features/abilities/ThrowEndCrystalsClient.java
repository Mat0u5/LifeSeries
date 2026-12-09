package net.mat0u5.lifeseries.client.features.abilities;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

public class ThrowEndCrystalsClient {
	private static final float ARM_SPREAD = 0.05F;

	public static void poseHoldingArms(HumanoidModel<?> model, LivingEntity entity) {
		if (!(entity.getFirstPassenger() instanceof EndCrystal)) return;
		model.rightArm.xRot = -Mth.PI;
		model.leftArm.xRot = -Mth.PI;
		model.rightArm.yRot = 0;
		model.leftArm.yRot = 0;
		model.rightArm.zRot = -ARM_SPREAD;
		model.leftArm.zRot = ARM_SPREAD;
	}
}
