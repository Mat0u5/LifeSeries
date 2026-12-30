package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.client.particle.SummonPetalParticle;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility.SummonType;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.definitions.WardenAnimation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SummonClient {
	private static final float POSITION_SCALE = 0.52F; // Since the warden is much taller
	private static final float HIPS = 12;
	private static final Map<Integer, Long> summonStarts = new HashMap<>(); // Entity id -> nanos

	private static final float WHITE_IN = 1;
	private static final float WHITE_OUT = 0.5F;
	private static final float WATCH_START = 1;
	private static final float WATCH_AFTER_LANDING = 1.5F;
	private static final float SUN_FADE_OUT = 0.5F;
	private static final float WATCH_TURN_TIME = 0.5F;

	private static final float PETALS_FULL = 5;
	private static final float WHIRLWIND_START = 9;
	private static final float WHIRLWIND_FULL = 13;
	private static final float MATERIALIZE_START = 16;
	private static final float MATERIALIZE_TIME = 4.5F;
	private static final float PETALS_END = 19.5F;
	private static final float ITEMS_PROGRESS = 0.7F;

	public static float modelProgress = 1;
	private static int sunPlayerId;
	private static long sunStart = -1;
	private static long sunFade = -1;
	private static long sunLanding = -1;

	public static void tick(LocalPlayer localPlayer) {
		for (Player player : localPlayer.level().players()) {
			if (!isBeingSummoned(player)) {
				summonStarts.remove(player.getId());
				continue;
			}
			summonStarts.putIfAbsent(player.getId(), System.nanoTime());
			if (player.hasPose(SummonType.CHERRY.pose)) {
				spawnPetals(player);
			}
		}

		if (sunStart < 0) return;

		if (sunLanding < 0 && getSecondsSince(sunStart) > WHITE_IN && !isBeingSummoned(localPlayer.level().getEntity(sunPlayerId))) {
			sunLanding = System.nanoTime();
			if (sunFade < 0) {
				sunFade = sunLanding;
			}
		}
		if (sunLanding >= 0 && getSecondsSince(sunLanding) > WATCH_AFTER_LANDING + SUN_FADE_OUT) {
			sunStart = -1;
		}
	}

	private static void spawnPetals(Player player) {
		float seconds = getSummonSeconds(player);
		if (seconds > PETALS_END) return;
		ClientLevel level = Minecraft.getInstance().level;
		int petals = Math.round(35 * Math.min(seconds / PETALS_FULL, 1));
		for (int i = 0; i < petals; i++) {
			SummonPetalParticle.spawn(level, player.position(), 24 * Math.sqrt(Math.random()), 12 + 14 * Math.random(), 0.13, 220);
		}
		int whirlwind = Math.round(50 * OtherUtils.clamp((seconds - WHIRLWIND_START) / (WHIRLWIND_FULL - WHIRLWIND_START), 0, 1));
		for (int i = 0; i < whirlwind; i++) {
			double height = 18 * Math.random();
			double width = 0.7 + 0.07 * height;
			SummonPetalParticle.spawn(level, player.position(), (0.4 + 0.7 * Math.random()) * width, height, 0.06, 40);
		}
	}

	public static void onSunPayload(int playerId) {
		if (sunStart >= 0 && sunFade < 0 && playerId == sunPlayerId) {
			sunFade = System.nanoTime();
			return;
		}
		sunPlayerId = playerId;
		sunStart = System.nanoTime();
		sunFade = -1;
		sunLanding = -1;
	}

	private static float getSecondsSince(long nanos) {
		return (System.nanoTime() - nanos) / 1.0E9F;
	}

	private static float getSummonSeconds(Entity entity) {
		return getSecondsSince(summonStarts.getOrDefault(entity.getId(), System.nanoTime()));
	}

	public static boolean isBeingSummoned(Entity entity) {
		return SummonAbility.isBeingSummoned(entity);
	}

	// 0 to 1
	public static float getMaterializeProgress(Entity entity) {
		if (!(entity instanceof Player) || !entity.hasPose(SummonType.CHERRY.pose)) return 1;
		return OtherUtils.clamp((getSummonSeconds(entity) - MATERIALIZE_START) / MATERIALIZE_TIME, 0, 1);
	}

	public static boolean hidesItems(Entity entity) {
		return getMaterializeProgress(entity) < ITEMS_PROGRESS;
	}

	public static boolean isSunEffectActive() {
		return sunStart >= 0;
	}

	public static boolean isWatchingFall() {
		LocalPlayer player = Minecraft.getInstance().player;
		return sunStart >= 0 && (sunLanding < 0 || getSecondsSince(sunLanding) < WATCH_AFTER_LANDING) && player != null && player.getId() != sunPlayerId;
	}

	public static boolean isMovementLocked() {
		return isWatchingFall() || isBeingSummoned(Minecraft.getInstance().player);
	}

	public static void forceCameraLook(float partialTick) {
		if (!isWatchingFall() || sunFade < 0 || getSecondsSince(sunFade) < WATCH_START) return;

		LocalPlayer player = Minecraft.getInstance().player;
		Entity target = player.level().getEntity(sunPlayerId);
		if (target == null) return;

		Vec3 look = target.getEyePosition(partialTick).subtract(player.getEyePosition(partialTick));
		float yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance()));
		float turn = (float) Math.pow(Math.min((getSecondsSince(sunFade) - WATCH_START) / WATCH_TURN_TIME, 1), 3);
		player.setYRot(Mth.rotLerp(turn, player.getYRot(), yaw));
		player.setXRot(Mth.lerp(turn, player.getXRot(), pitch));
	}

	//red = white screen, green = effect strength, blue = blur
	public static int getSunEffectColor() {
		float whiteIn = Math.min(getSecondsSince(sunStart) / WHITE_IN, 1);
		float white = sunFade < 0 ? (float) Math.pow(whiteIn, 1.6) : Math.max(1 - getSecondsSince(sunFade)/WHITE_OUT, 0);
		float strength = whiteIn < 1 ? 0 : 1;
		if (sunLanding >= 0) strength = OtherUtils.clamp(1 - (getSecondsSince(sunLanding) - WATCH_AFTER_LANDING) / SUN_FADE_OUT,0,1);
		return 0xFF000000 | Math.round(white * 255) << 16 | Math.round(strength * 255) << 8 | Math.round(white*strength*255);
	}

	public static float getSunHeight() {
		Minecraft client = Minecraft.getInstance();
		double angle = Math.toRadians(Math.min(90 + client.player.getXRot(), 85));
		return (float) (Math.tan(angle) / Math.tan(Math.toRadians(client.options.fov().get() / 2.0)) / 2);
	}

	public static void reset() {
		sunStart = -1;
		summonStarts.clear();
	}

	public static void animateEntity(HumanoidModel<?> model, Entity entity) {
		if (!entity.hasPose(SummonType.WARDEN.pose)) return;
		float seconds = getSummonSeconds(entity);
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
