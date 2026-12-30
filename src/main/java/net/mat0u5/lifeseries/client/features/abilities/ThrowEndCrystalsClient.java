package net.mat0u5.lifeseries.client.features.abilities;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ThrowEndCrystalsClient {
	private static final float ARM_SPREAD = 0.05F;
	private static final long RELEASE_NANOS = 300_000_000L;

	private static Set<Integer> holding = new HashSet<>();
	private static final Map<Integer, Long> releases = new HashMap<>();

	public static void tick(LocalPlayer player) {
		long now = System.nanoTime();
		releases.values().removeIf(start -> now - start > RELEASE_NANOS);
		Set<Integer> nowHolding = new HashSet<>();
		for (Player other : player.level().players()) {
			if (isHolding(other)) {
				nowHolding.add(other.getId());
			}
			else if (holding.contains(other.getId())) {
				releases.putIfAbsent(other.getId(), now);
			}
		}
		holding = nowHolding;
	}

	private static boolean isHolding(LivingEntity entity) {
		return entity.getFirstPassenger() instanceof EndCrystal;
	}

	public static void poseHoldingArms(HumanoidModel<?> model, LivingEntity entity) {
		float raise = 1;
		if (!isHolding(entity)) {
			Long start = releases.get(entity.getId());
			if (start == null) {
				if (!holding.remove(entity.getId())) return;
				start = System.nanoTime();
				releases.put(entity.getId(), start);
			}
			float progress = (System.nanoTime() - start) / (float) RELEASE_NANOS;
			if (progress >= 1) return;
			raise = (1 - progress) * (1 - progress);
		}
		model.rightArm.xRot = Mth.lerp(raise, model.rightArm.xRot, -Mth.PI);
		model.leftArm.xRot = Mth.lerp(raise, model.leftArm.xRot, -Mth.PI);
		model.rightArm.yRot = Mth.lerp(raise, model.rightArm.yRot, 0);
		model.leftArm.yRot = Mth.lerp(raise, model.leftArm.yRot, 0);
		model.rightArm.zRot = Mth.lerp(raise, model.rightArm.zRot, -ARM_SPREAD);
		model.leftArm.zRot = Mth.lerp(raise, model.leftArm.zRot, ARM_SPREAD);
	}

	public static void reset() {
		holding.clear();
		releases.clear();
	}
}
