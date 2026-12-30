package net.mat0u5.lifeseries.compatibilities.voicechat.soundeffects;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ReverbEffect {
	private static final int SAMPLE_RATE = 48000;
	private static final float BASS_ALPHA = alpha(220);
	private static final float BASS_BOOST = 0.6F;
	private static final float TOP_ALPHA = alpha(5000);
	private static final int[] ROOM_DELAYS = {1433, 1601, 1867, 2053, 2251, 2399, 2617, 2797};
	private static final int[] DIFFUSER_DELAYS = {229, 157, 89};
	private static final float DIFFUSER_GAIN = 0.6F;
	private static final float ROOM_RT60 = 1.1F;
	private static final float ROOM_DAMPING_ALPHA = alpha(2500);
	private static final float WET = 0.55F;
	private static final float GAIN = 0.73F;
	private static final long RESET_AFTER_NANOS = 400_000_000L;

	private static volatile boolean enabled = false;
	private static volatile Set<UUID> invisiblePlayers = Set.of();
	private static final Map<UUID, Voice> voices = new ConcurrentHashMap<>();

	private static float alpha(float hz) {
		return (float) (1 - Math.exp(-2 * Math.PI * hz / SAMPLE_RATE));
	}

	private static class Room {
		private final float[][] lines = new float[ROOM_DELAYS.length][];
		private final int[] linePositions = new int[ROOM_DELAYS.length];
		private final float[] lineGains = new float[ROOM_DELAYS.length];
		private final float[] lineDamped = new float[ROOM_DELAYS.length];
		private final float[] lineOutputs = new float[ROOM_DELAYS.length];
		private final float[][] diffusers = new float[DIFFUSER_DELAYS.length][];
		private final int[] diffuserPositions = new int[DIFFUSER_DELAYS.length];

		private Room() {
			for (int i = 0; i < lines.length; i++) {
				lines[i] = new float[ROOM_DELAYS[i]];
				lineGains[i] = (float) Math.pow(10, -3.0 * ROOM_DELAYS[i] / (SAMPLE_RATE * ROOM_RT60));
			}
			for (int i = 0; i < diffusers.length; i++) {
				diffusers[i] = new float[DIFFUSER_DELAYS[i]];
			}
		}

		private float process(float input) {
			for (int i = 0; i < diffusers.length; i++) {
				float delayed = diffusers[i][diffuserPositions[i]];
				float written = input + delayed * DIFFUSER_GAIN;
				diffusers[i][diffuserPositions[i]] = written;
				diffuserPositions[i] = (diffuserPositions[i] + 1) % diffusers[i].length;
				input = delayed - written * DIFFUSER_GAIN;
			}
			float sum = 0;
			for (int i = 0; i < lines.length; i++) {
				lineDamped[i] += (lines[i][linePositions[i]] - lineDamped[i]) * ROOM_DAMPING_ALPHA;
				lineOutputs[i] = lineDamped[i] * lineGains[i];
				sum += lineOutputs[i];
			}
			float householder = sum * 2 / lines.length;
			float output = 0;
			for (int i = 0; i < lines.length; i++) {
				lines[i][linePositions[i]] = input + lineOutputs[i] - householder;
				linePositions[i] = (linePositions[i] + 1) % lines[i].length;
				output += (i % 2 == 0) ? lineOutputs[i] : -lineOutputs[i];
			}
			return output * 0.35F;
		}
	}

	private static class Voice {
		private final Room room = new Room();
		private float bass;
		private float top;
		private long lastFrame = System.nanoTime();

		private float process(float input) {
			bass += (input - bass) * BASS_ALPHA;
			float value = input + bass * BASS_BOOST;
			value += room.process(value) * WET;
			top += (value - top) * TOP_ALPHA;
			return top * GAIN;
		}
	}

	public static boolean isActive(UUID sender) {
		return enabled || invisiblePlayers.contains(sender);
	}

	public static short[] applyEffect(UUID sender, short[] audio) {
		if (!isActive(sender) || audio == null || audio.length == 0) {
			voices.remove(sender);
			return audio;
		}
		long now = System.nanoTime();
		Voice voice = voices.get(sender);
		if (voice == null || now - voice.lastFrame > RESET_AFTER_NANOS) {
			voice = new Voice();
			voices.put(sender, voice);
		}
		voice.lastFrame = now;
		short[] result = new short[audio.length];
		for (int i = 0; i < audio.length; i++) {
			float processed = voice.process(audio[i]);
			result[i] = (short) Math.max(Math.min(processed, Short.MAX_VALUE), Short.MIN_VALUE);
		}
		return result;
	}

	public static void setEnabled(boolean value) {
		if (value != enabled) {
			voices.clear();
		}
		enabled = value;
	}

	public static void setInvisiblePlayers(Set<UUID> players) {
		invisiblePlayers = players;
	}

	public static void reset() {
		enabled = false;
		invisiblePlayers = Set.of();
		voices.clear();
	}
}
