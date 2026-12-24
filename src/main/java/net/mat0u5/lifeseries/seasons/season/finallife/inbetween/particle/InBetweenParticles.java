package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.particle;

import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.lifeseries.registries.ParticleRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenBuilder;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenFinalDeath;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenInstance;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class InBetweenParticles {
	private static final double RING_RADIUS = 1.5;
	private static final Random random = new Random();

	private final InBetweenInstance inBetween;
	public InBetweenParticles(InBetweenInstance inBetween) {
		this.inBetween = inBetween;
	}

	public void tick(ServerPlayer player) {
		if (!inBetween.isFinalDeath() || inBetween.age < InBetweenFinalDeath.PATH_PARTICLES_END) spawnPathParticles(player);
		spawnAmbientParticles(player);
		spawnRingParticles(player);
		if (inBetween.isFinalDeath()) spawnFinalDeathParticles(player);
	}

	@Nullable
	private Vec3 getPointNearPath(Vec3 playerPos, double maxDistance) {
		InBetweenBuilder builder = inBetween.inBetweenBuilder;
		if (builder.pathPoints.size() < 2) return null;
		double[] distanceMap = new double[builder.pathPoints.size()];
		for (int i = 1; i < builder.pathPoints.size(); i++) {
			distanceMap[i] = distanceMap[i - 1] + builder.pathPoints.get(i).distanceTo(builder.pathPoints.get(i - 1));
		}
		double totalLength = distanceMap[distanceMap.length - 1];
		if (totalLength <= 0) return null;

		double maxDistanceSqr = maxDistance * maxDistance;
		for (int attempt = 0; attempt < 6; attempt++) {
			double randomDistance = random.nextDouble() * totalLength;
			int segmentNumber = 1;
			while (segmentNumber < distanceMap.length-1 && distanceMap[segmentNumber] < randomDistance) {
				segmentNumber++;
			}

			double segmentLength = distanceMap[segmentNumber] - distanceMap[segmentNumber -1];
			double segmentProgress = segmentLength <= 0 ? 0 : (randomDistance - distanceMap[segmentNumber -1]) / segmentLength;
			Vec3 randomPoint = builder.pathPoints.get(segmentNumber - 1).lerp(builder.pathPoints.get(segmentNumber), segmentProgress);
			if (randomPoint.distanceToSqr(playerPos) <= maxDistanceSqr) {
				return randomPoint;
			}
		}
		return null;
	}

	private void spawnPathParticles(ServerPlayer player) {
		ParticleOptions particle = random.nextDouble() < 0.3 ? ParticleRegistry.IN_BETWEEN_PATH : ParticleRegistry.IN_BETWEEN_PATH_SMALL; // 30% large particles, 70% small.
		int countPerTick = 4;
		for (int i = 0; i < countPerTick; i++) {
			Vec3 point = getPointNearPath(player.position(), 50);
			if (point == null) return;
			double x = point.x + OtherUtils.clamp(random.nextGaussian(), -2, 2) * 0.4;
			double y = point.y + random.nextDouble() * 0.1;
			double z = point.z + OtherUtils.clamp(random.nextGaussian(), -2, 2) * 0.4;
			InBetweenParticles.sendParticle(player, particle, true, x, y, z, 1, 0, 0, 0, 0);
		}
	}

	private void spawnAmbientParticles(ServerPlayer player) {
		ParticleOptions particle = InBetweenManager.getAmbientParticles(inBetween);
		if (particle == null) return;
		int rangeXZ = 100;
		int rangeY = 50;
		for (int i = 0; i < 12; i++) {
			double x = player.getX() + (random.nextDouble() - 0.5) * rangeXZ;
			double y = player.getY() + (random.nextDouble() - 0.3) * rangeY;
			double z = player.getZ() + (random.nextDouble() - 0.5) * rangeXZ;
			InBetweenParticles.sendParticle(player, particle, false, x, y, z, 1, 0, 0, 0, 0);
		}
	}

	private void spawnFinalDeathParticles(ServerPlayer player) {
		double progress = Math.min(1, (inBetween.age - InBetweenFinalDeath.PARTICLES_START) / (double) (InBetweenFinalDeath.BLACK_SCREEN - InBetweenFinalDeath.PARTICLES_START));
		if (progress <= 0 || inBetween.age > InBetweenFinalDeath.BLACK_SCREEN + 20) return;
		Vec3 eyes = player.getEyePosition();
		Vec3 look = player.getLookAngle();
		for (int i = 0; i < 120 * progress * progress; i++) {
			double distance = (0.6 + random.nextDouble() * 31.4) * (1 - 0.4 * progress * progress * progress);
			Vec3 offset = randomDirection();
			if (offset.dot(look) < 0) offset = offset.scale(-1);
			Vec3 pos = eyes.add(offset.scale(distance));
			Vec3 velocity = randomDirection().cross(offset).normalize().scale((0.05 + distance * 0.015) * (0.5 + random.nextDouble())).subtract(0, 0.07, 0);
			sendParticle(player, ParticleRegistry.IN_BETWEEN_BACKGROUND, true, pos.x, pos.y, pos.z, 0, velocity.x, velocity.y, velocity.z, 1);
		}
	}

	private static Vec3 randomDirection() {
		return new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize();
	}

	private void spawnRingParticles(ServerPlayer player) {
		ParticleOptions ring = ParticleTypes.END_ROD;
		ParticleOptions accent = ParticleRegistry.IN_BETWEEN_RING_ACCENT;
		List<Vec3> centers = inBetween.choiceManager.getChoiceCenters();
		int ringCount = Math.min(inBetween.choiceManager.choices.size(), centers.size());
		//Calculate the middle position, to decide which way the choice rings should spin.
		double middleXPosition = 0;
		for (int i = 0; i < ringCount; i++) {
			middleXPosition += centers.get(i).x / ringCount;
		}
		for (int i = 0; i < ringCount; i++) {
			Vec3 center = centers.get(i);
			if (center.distanceToSqr(player.position()) > 64 * 64) continue;
			boolean rightSide = center.x > middleXPosition + 0.01;
			double baseAngle = inBetween.age * (1 / 36.0) * (Math.PI * 2); // 36 ticks per revolution
			if (!rightSide) {
				baseAngle = Math.PI - baseAngle;
			}

			/*
			int ageInterpolationCount = 2;
			for (int ageInterpolation = 0; ageInterpolation < ageInterpolationCount; ageInterpolation++) {
				double interpolatedAge = age + (1.0 / ageInterpolationCount)*ageInterpolation;
			}
			*/

			if (ring != null) {
				double angle = baseAngle;
				sendParticle(player, ring, true,
						center.x + Math.cos(angle) * RING_RADIUS, center.y + 0.05, center.z + Math.sin(angle) * RING_RADIUS,
						1, 0, 0, 0, 0);
			}
			if (accent != null) {
				double angle = baseAngle/2;
				sendParticle(player, accent, true,
						center.x + Math.cos(angle) * RING_RADIUS, center.y + 0.85, center.z + Math.sin(angle) * RING_RADIUS,
						1, 0, 0, 0, 0);
				double angle2 = angle + Math.PI;
				sendParticle(player, accent, true,
						center.x + Math.cos(angle2) * RING_RADIUS, center.y + 0.85, center.z + Math.sin(angle2) * RING_RADIUS,
						1, 0, 0, 0, 0);
			}
		}
	}

	public static boolean canSeeParticle(ServerPlayer player, ParticleOptions options) {
		Identifier id = BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType());
		if (id == null) return false;
		if (id.getNamespace().equals("minecraft")) return true;
		return LifeSeriesNetworkHandlerServer.wasHandshakeSuccessful(player);
	}

	public static void sendParticle(ServerPlayer player, ParticleOptions options, boolean force, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
		if (options == null || !canSeeParticle(player, options)) return;
		options = ParticleRegistry.toPacket(options);
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		//? if <= 1.21.2 {
		/*level.sendParticles(player, options, force, x, y, z, count, dx, dy, dz, speed);
		*///?} else {
		level.sendParticles(player, options, force, false, x, y, z, count, dx, dy, dz, speed);
		//?}
	}
}
