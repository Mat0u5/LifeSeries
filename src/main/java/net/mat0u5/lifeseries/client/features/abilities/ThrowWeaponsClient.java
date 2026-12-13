package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.utils.other.OtherUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeaponManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

public class ThrowWeaponsClient {
	private static final long TICK_NANOS = 50_000_000L;
	private static final int MIN_PULL_TICKS = 3;
	private static final Vector3f AXE_OFFSET = new Vector3f(0.012F, 0.156F, 0.031F);
	private static final Quaternionf AXE_ROTATION = new Quaternionf().rotationX(rad(38.7F));
	private static final Vector3f SWORD_OFFSET = new Vector3f(-0.487F+0.3F, 0.276F-0.05F, -0.208F+0.1F);
	private static final Quaternionf SWORD_ROTATION = new Quaternionf().rotationXYZ(rad(7.0F), rad(-16.0F), rad(-80.0F));
	private static final Vector3f ARM_POSE = new Vector3f(rad(-18.12F), rad(-16.5441F), rad(42.464F));

	private static final Map<LivingEntity, Long> pullStarts = new WeakHashMap<>();

	private static float rad(float degrees) {
		return degrees * Mth.DEG_TO_RAD;
	}

	private static float getPullProgress(LivingEntity entity) {
		if (!entity.isUsingItem() || !ThrownWeaponManager.isThrowableWeapon(entity.getUseItem())) {
			pullStarts.remove(entity);
			return 0;
		}
		long now = System.nanoTime();
		long expected = now - entity.getTicksUsingItem() * TICK_NANOS;
		Long start = pullStarts.get(entity);
		if (start == null || Math.abs(start - expected) > 3 * TICK_NANOS) {
			start = expected;
			pullStarts.put(entity, start);
		}
		int pullTicks = Math.max(MIN_PULL_TICKS, ThrownWeaponManager.getSyncedChargeTicks(entity.getUseItem()));
		float progress = OtherUtils.clamp((now - start) / (float) (pullTicks * TICK_NANOS), 0, 1);
		return 1 - (1 - progress) * (1 - progress);
	}

	private static boolean isRightArm(LivingEntity entity, InteractionHand hand) {
		return (hand == InteractionHand.MAIN_HAND) == (entity.getMainArm() == HumanoidArm.RIGHT);
	}

	public static void applyFirstPersonPull(PoseStack poseStack, InteractionHand hand) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || player.getUsedItemHand() != hand) return;
		float progress = getPullProgress(player);
		if (progress <= 0) return;
		boolean axe = ThrownWeaponManager.isAxe(player.getUseItem());
		Vector3f offset = axe ? AXE_OFFSET : SWORD_OFFSET;
		Quaternionf rotation = new Quaternionf().slerp(axe ? AXE_ROTATION : SWORD_ROTATION, progress);
		int invert = 1;
		if (!isRightArm(player, hand)) {
			invert = -1;
			rotation.set(rotation.x, -rotation.y, -rotation.z, rotation.w);
		}
		poseStack.translate(invert * offset.x * progress, offset.y * progress, offset.z * progress);
		//? if <= 26.2 {
		/*poseStack.mulPose(rotation);
		*///?} else {
		poseStack.rotate(rotation);
		//?}
	}

	public static void posePullingArm(HumanoidModel<?> model, LivingEntity entity) {
		float progress = getPullProgress(entity);
		if (progress <= 0) return;
		boolean right = isRightArm(entity, entity.getUsedItemHand());
		ModelPart arm = right ? model.rightArm : model.leftArm;
		int invert = right ? 1 : -1;
		arm.xRot = Mth.lerp(progress, arm.xRot, ARM_POSE.x);
		arm.yRot = Mth.lerp(progress, arm.yRot, invert * ARM_POSE.y);
		arm.zRot = Mth.lerp(progress, arm.zRot, invert * ARM_POSE.z);
	}
}
