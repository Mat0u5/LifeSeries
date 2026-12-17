package net.mat0u5.lifeseries.compatibilities.voicechat.soundeffects;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MuffledEffect {
	private static final int SAMPLE_RATE = 48000;
	private static final float LOW_PASS_HZ = 450;
	private static final float LOW_PASS_ALPHA = (float) (1 - Math.exp(-2*Math.PI * LOW_PASS_HZ /SAMPLE_RATE));
	private static final float[] ROOM_DELAYS_MS = {11.3F, 17.9F};
	private static final float ROOM_FEEDBACK = 0.35F;
	private static final float ROOM_MIX = 0.3F;
	private static final float WET_GAIN = 0.8F;
	private static final float FADE_OUT_SECONDS = 1;

	private static final Map<UUID, Long> fadeOutStarts = new ConcurrentHashMap<>(); // -1 = in the smoke
	private static volatile UUID self;
	private static final Map<UUID, Muffler> mufflers = new ConcurrentHashMap<>();

	private static class Muffler {
		private final float[][] rooms = new float[ROOM_DELAYS_MS.length][];
		private final int[] positions = new int[ROOM_DELAYS_MS.length];
		private float lowPass1;
		private float lowPass2;
		private float lastStrength;

		private Muffler(float strength) {
			for (int i = 0; i < rooms.length; i++) {
				rooms[i] = new float[Math.round(SAMPLE_RATE * ROOM_DELAYS_MS[i] / 1000)];
			}
			lastStrength = strength;
		}

		private float process(float input, float strength) {
			lowPass1 += (input - lowPass1) * LOW_PASS_ALPHA;
			lowPass2 += (lowPass1 - lowPass2) * LOW_PASS_ALPHA;
			float room = 0;
			for (int i = 0; i < rooms.length; i++) {
				float delayed = rooms[i][positions[i]];
				rooms[i][positions[i]] = lowPass2 + delayed * ROOM_FEEDBACK;
				positions[i] = (positions[i] + 1) % rooms[i].length;
				room += delayed;
			}
			float wet = (lowPass2 + room * ROOM_MIX) * WET_GAIN;
			return input + (wet - input) * strength;
		}
	}

	public static boolean isActive(UUID sender) {
		return currentStrength(sender) > 0;
	}

	private static float currentStrength(UUID sender) {
		return Math.max(playerStrength(sender), playerStrength(self));
	}

	private static float playerStrength(UUID uuid) {
		Long fadeOutStart = uuid == null ? null : fadeOutStarts.get(uuid);
		if (fadeOutStart == null) return 0;
		if (fadeOutStart < 0) return 1;
		return Math.max(0, 1 - (System.nanoTime() - fadeOutStart)/1.0E9F / FADE_OUT_SECONDS);
	}

	public static short[] applyEffect(UUID sender, short[] audio) {
		float strength = currentStrength(sender);
		if (strength <= 0 || audio == null || audio.length == 0) {
			mufflers.remove(sender);
			return audio;
		}
		Muffler muffler = mufflers.computeIfAbsent(sender, uuid -> new Muffler(strength));
		float startStrength = muffler.lastStrength;
		short[] result = new short[audio.length];
		for (int i = 0; i < audio.length; i++) {
			float sampleStrength = startStrength + (strength - startStrength) * (i + 1) / audio.length;
			float processed = muffler.process(audio[i], sampleStrength);
			result[i] = (short) Math.max(Math.min(processed, Short.MAX_VALUE),Short.MIN_VALUE);
		}
		muffler.lastStrength = strength;
		return result;
	}

	public static void setPlayers(Set<UUID> muffled, UUID selfUUID) {
		self = selfUUID;
		long now = System.nanoTime();
		fadeOutStarts.replaceAll((uuid, fadeOutStart) -> fadeOutStart < 0 && !muffled.contains(uuid) ? Long.valueOf(now) : fadeOutStart);
		muffled.forEach(uuid -> fadeOutStarts.put(uuid, -1L));
	}

	public static void reset() {
		fadeOutStarts.clear();
		mufflers.clear();
	}
}
