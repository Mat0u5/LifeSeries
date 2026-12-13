package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.definitions.WardenAnimation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SummonClient {
	private static final float POSITION_SCALE = 0.52F; // Since the warden is much taller
	private static final float HIPS = 12;
	private static final Map<Integer, Long> emergeStarts = new HashMap<>(); // Entity id -> nanos

	public static void tick(LocalPlayer localPlayer) {
		for (Player player : localPlayer.level().players()) {
			if (player.hasPose(Pose.EMERGING)) {
				emergeStarts.putIfAbsent(player.getId(), System.nanoTime());
			}
			else {
				emergeStarts.remove(player.getId());
			}
		}
	}

	public static boolean isEmergingPlayer(Entity entity) {
		return entity instanceof Player && entity.hasPose(Pose.EMERGING);
	}

	public static void animateEntity(HumanoidModel<?> model, Entity entity) {
		long now = System.nanoTime();
		float seconds = (now - emergeStarts.getOrDefault(entity.getId(), now)) / 1.0E9F;
		Map<String, ModelPart> parts = Map.of("head", model.head, "body", model.body, "right_arm", model.rightArm, "left_arm", model.leftArm, "right_leg", model.rightLeg, "left_leg", model.leftLeg);
		parts.forEach((name, part) -> {
			for (AnimationChannel channel : WardenAnimation.WARDEN_EMERGE.boneAnimations().get(name)) {
				animateEntity(part, channel, seconds);
			}
		});

		Vector3f offset = new Vector3f(model.body.x, model.body.y + HIPS, model.body.z);
		Quaternionf rotation = new Quaternionf().rotationZYX(model.body.zRot, model.body.yRot, model.body.xRot);
		model.body.setPos(0, 0, 0);
		model.body.setRotation(0, 0, 0);
		for (ModelPart part : List.of(model.body, model.head, model.rightArm, model.leftArm)) {
			Vector3f pos = rotation.transform(new Vector3f(part.x, part.y - HIPS, part.z)).add(offset);
			Vector3f angles = new Quaternionf(rotation).rotateZYX(part.zRot, part.yRot, part.xRot).getEulerAnglesZYX(new Vector3f());
			part.setPos(pos.x, pos.y, pos.z);
			part.setRotation(angles.x, angles.y, angles.z);
		}
		//? if <= 1.21
		//model.hat.copyFrom(model.head);
	}

	private static void animateEntity(ModelPart part, AnimationChannel channel, float seconds) {
		Keyframe[] keyframes = channel.keyframes();
		int next = 0;
		while (next < keyframes.length - 1 && keyframes[next].timestamp() < seconds) next++;
		int previous = Math.max(0, next - 1);
		float progress = next == previous ? 0 : OtherUtils.clamp(Mth.inverseLerp(seconds, keyframes[previous].timestamp(), keyframes[next].timestamp()), 0, 1);
		float scale = channel.target() == AnimationChannel.Targets.POSITION ? POSITION_SCALE : 1;
		channel.target().apply(part, keyframes[next].interpolation().apply(new Vector3f(), progress, keyframes, previous, next, scale));
	}
}
