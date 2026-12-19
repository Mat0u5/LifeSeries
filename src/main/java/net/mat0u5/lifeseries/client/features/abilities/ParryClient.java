package net.mat0u5.lifeseries.client.features.abilities;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ParryClient {
	public static final float SHADER_MODE = 100;
	private static final float STANCE_IN = 0.12F;
	private static final float JAB_IN = 0.08F;
	private static final float JAB_OUT = 0.2F;
	private static final float JAB_LENGTH = 0.6F;
	private static final float EFFECT_FADE = 0.2F;
	private static final float SHAKE_PERIOD = 0.5F;
	private static final float SHAKE_LENGTH = 0.3F;
	private static final float MIN_FOV = 30;
	private static final Vector3f STANCE_OFFSET = new Vector3f(-0.111F, 0.084F, 0.07F);
	private static final Quaternionf STANCE_ROTATION = new Quaternionf().rotationXYZ(-112 * Mth.DEG_TO_RAD, 15 * Mth.DEG_TO_RAD, 90 * Mth.DEG_TO_RAD);
	private static final Vector3f STANCE_ARM_POSE = new Vector3f(-35 * Mth.DEG_TO_RAD, -35 * Mth.DEG_TO_RAD, 10 * Mth.DEG_TO_RAD);
	private static final Vector3f JAB_OFFSET = new Vector3f(-0.08F, 0.08F, -0.45F);
	private static final Quaternionf JAB_ROTATION = new Quaternionf().rotationX(-55 * Mth.DEG_TO_RAD);
	private static final Vector3f JAB_ARM_POSE = new Vector3f(-80 * Mth.DEG_TO_RAD, -10 * Mth.DEG_TO_RAD, 0);
	private static final Map<UUID, Long> stances = new HashMap<>();
	private static final Map<UUID, Long> jabs = new HashMap<>();
	private static long discombobulatedStart = -1;
	private static long discombobulatedEnd = -1;

	public static void onParryPayload(List<String> payload) {
		UUID uuid = UUID.fromString(payload.get(0));
		long now = System.nanoTime();
		switch (payload.get(1)) {
			case "stance" -> stances.put(uuid, now);
			case "end" -> stances.remove(uuid);
			case "jab" -> {
				stances.remove(uuid);
				jabs.put(uuid, now);
			}
			case "discombobulated" -> {
				if (!isDiscombobulated()) discombobulatedStart = now;
				discombobulatedEnd = now + Integer.parseInt(payload.get(2)) * 50_000_000L;
			}
		}
	}

	private static float seconds(long since) {
		return (System.nanoTime() - since) / 1.0E9F;
	}

	private static float fade(float seconds, float fadeIn, float secondsLeft, float fadeOut) {
		return OtherUtils.clamp(Math.min(seconds / fadeIn, secondsLeft / fadeOut), 0, 1);
	}

	private static float getStance(UUID uuid) {
		Long start = stances.get(uuid);
		return start == null ? 0 : OtherUtils.clamp(seconds(start) / STANCE_IN, 0, 1);
	}

	private static float getJab(UUID uuid) {
		Long start = jabs.get(uuid);
		if (start == null) return 0;
		float seconds = seconds(start);
		return fade(seconds, JAB_IN, JAB_LENGTH - seconds, JAB_OUT);
	}

	public static void applyFirstPerson(PoseStack poseStack, InteractionHand hand) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || hand != InteractionHand.MAIN_HAND) return;
		transformFirstPerson(poseStack, player, STANCE_OFFSET, STANCE_ROTATION, getStance(player.getUUID()));
		transformFirstPerson(poseStack, player, JAB_OFFSET, JAB_ROTATION, getJab(player.getUUID()));
	}

	private static void transformFirstPerson(PoseStack poseStack, LocalPlayer player, Vector3f offset, Quaternionf target, float progress) {
		if (progress <= 0) return;
		int invert = ThrowWeaponsClient.isRightArm(player, InteractionHand.MAIN_HAND) ? 1 : -1;
		Quaternionf rotation = new Quaternionf().slerp(target, progress);
		rotation.set(rotation.x, invert * rotation.y, invert * rotation.z, rotation.w);
		poseStack.translate(invert * offset.x * progress, offset.y * progress, offset.z * progress);
		//? if <= 26.2 {
		/*poseStack.mulPose(rotation);
		*///?} else {
		poseStack.rotate(rotation);
		//?}
	}

	public static void poseArm(HumanoidModel<?> model, LivingEntity entity) {
		poseArm(model, entity, STANCE_ARM_POSE, 0, 0, getStance(entity.getUUID()));
		poseArm(model, entity, JAB_ARM_POSE, model.head.xRot, model.head.yRot, getJab(entity.getUUID()));
	}

	private static void poseArm(HumanoidModel<?> model, LivingEntity entity, Vector3f pose, float addX, float addY, float progress) {
		if (progress <= 0) return;
		boolean right = ThrowWeaponsClient.isRightArm(entity, InteractionHand.MAIN_HAND);
		ModelPart arm = right ? model.rightArm : model.leftArm;
		int invert = right ? 1 : -1;
		arm.xRot = Mth.lerp(progress, arm.xRot, pose.x + addX);
		arm.yRot = Mth.lerp(progress, arm.yRot, invert * pose.y + addY);
		arm.zRot = Mth.lerp(progress, arm.zRot, invert * pose.z);
	}

	public static boolean isParrying() {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && stances.containsKey(player.getUUID());
	}

	public static boolean isDiscombobulated() {
		return discombobulatedEnd > System.nanoTime();
	}

	public static void onKeyPress() {
		Minecraft client = Minecraft.getInstance();
		if (shouldCancelAttack()) while (client.options.keyAttack.consumeClick()) {}
		if (isDiscombobulated()) while (client.options.keyUse.consumeClick()) {}
	}

	public static boolean shouldCancelAttack() {
		return isParrying() || isDiscombobulated();
	}

	public static float modifyFov(AbstractClientPlayer player, float original) {
		if (player != Minecraft.getInstance().player || !isDiscombobulated()) {
			return original;
		}
		return MIN_FOV / Math.max(MIN_FOV, Minecraft.getInstance().options.fov().get());
	}

	// 0 to 1
	public static float getEffectStrength() {
		return fade(seconds(discombobulatedStart), EFFECT_FADE, -seconds(discombobulatedEnd), EFFECT_FADE);
	}

	// -1 to 1
	public static float getShake() {
		float phase = seconds(discombobulatedStart) % SHAKE_PERIOD / SHAKE_LENGTH;
		return phase >= 1 ? 0 : (float) (Math.sin(phase * Math.PI * 2) * Math.sin(phase * Math.PI));
	}

	public static void reset() {
		stances.clear();
		jabs.clear();
		discombobulatedStart = -1;
		discombobulatedEnd = -1;
	}
}
