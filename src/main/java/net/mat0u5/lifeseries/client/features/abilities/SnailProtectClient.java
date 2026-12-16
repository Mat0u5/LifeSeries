package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.client.features.SnailSkinsClient;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SnailProtectAbility;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SnailProtectClient {
	public static final float SNAIL_SHOULDER_SIZE = 0.45F; // Compared to normal snail

	private static Map<UUID, ShoulderSnail> shoulderSnails = new HashMap<>(); // Player -> snail

	// healedAt is in nanos
	public record ShoulderSnail(long healedAt, String skinName) {
		public float calculateGrowthPercentage() {
			float secondsLeft = (healedAt - System.nanoTime()) / 1.0E9F;
			return 1 - OtherUtils.clamp(secondsLeft / SnailProtectAbility.HEAL_SECONDS.get(), 0, 1);
		}

		public Identifier texture() {
			return SnailSkinsClient.getTextureOrDefault(skinName);
		}
	}

	public static void onShoulderSnailsPayload(List<String> payload) {
		Map<UUID, ShoulderSnail> newSnails = new HashMap<>();
		for (String str : payload) {
			try {
				String[] split = str.split(";", 3);
				long healedAt = System.nanoTime() + Integer.parseInt(split[1]) * 1_000_000_000L;
				newSnails.put(UUID.fromString(split[0]), new ShoulderSnail(healedAt, split[2]));
			} catch (Exception ignored) {}
		}
		shoulderSnails = newSnails;
	}

	@Nullable
	public static ShoulderSnail getShoulderSnail(Entity player) {
		return player == null || player.isInvisible() ? null : shoulderSnails.get(player.getUUID());
	}

	public static void reset() {
		shoulderSnails = new HashMap<>();
	}
}
