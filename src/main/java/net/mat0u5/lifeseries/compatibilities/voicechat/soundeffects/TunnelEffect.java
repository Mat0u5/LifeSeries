package net.mat0u5.lifeseries.compatibilities.voicechat.soundeffects;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TunnelEffect {
	private static final int SAMPLE_RATE = 48000;
	private static final float[] COMB_DELAY_MS = {19.7F, 25.3F, 31.1F, 37.9F};
	private static final float COMB_FEEDBACK = 0.5F;
	private static final float COMB_DAMPING = 0.5F;
	private static final float[] ALLPASS_DELAYS_MS = {5.0F, 1.7F};
	private static final float ALLPASS_GAIN = 0.5F;
	private static final float LOW_PASS_HZ = 1600;
	private static final float LOW_PASS_ALPHA = (float) (1 - Math.exp(-2 * Math.PI * LOW_PASS_HZ / SAMPLE_RATE));

	private static volatile boolean enabled = false;
	private static volatile Set<UUID> invisiblePlayers = Set.of();
	private static final Map<UUID, Tunnel> tunnels = new ConcurrentHashMap<>();

	private static class Delay {
		private final float[] buffer;
		private int position;
		private float damped;

		private Delay(float millis) {
			buffer = new float[Math.max(1, Math.round(SAMPLE_RATE * millis / 1000))];
		}

		private float read() {
			return buffer[position];
		}

		private void write(float value) {
			buffer[position] = value;
			position = (position + 1) % buffer.length;
		}
	}

	public static class Tunnel {
		private final Delay[] combs = new Delay[COMB_DELAY_MS.length];
		private final Delay[] allpasses = new Delay[ALLPASS_DELAYS_MS.length];
		public float lowPass1;
		public float lowPass2;

		private Tunnel() {
			for (int i = 0; i < combs.length; i++) {
				combs[i] = new Delay(COMB_DELAY_MS[i]);
			}
			for (int i = 0; i < allpasses.length; i++) {
				allpasses[i] = new Delay(ALLPASS_DELAYS_MS[i]);
			}
		}

		private float process(float input) {
			float wet = 0;
			for (Delay comb : combs) {
				float delayed = comb.read();
				comb.damped += (delayed - comb.damped) * (1 - COMB_DAMPING);
				comb.write(input + comb.damped * COMB_FEEDBACK);
				wet += delayed;
			}
			for (Delay allpass : allpasses) {
				float delayed = allpass.read();
				float written = wet + delayed * ALLPASS_GAIN;
				allpass.write(written);
				wet = delayed - written * ALLPASS_GAIN;
			}
			float mixed = input * 0.75F + wet * 0.22F;
			lowPass1 += (mixed - lowPass1) * LOW_PASS_ALPHA;
			lowPass2 += (lowPass1 - lowPass2) * LOW_PASS_ALPHA;
			return lowPass2 * 1.3F;
		}
	}

	public static boolean isActive(UUID sender) {
		return enabled || invisiblePlayers.contains(sender);
	}

	public static short[] applyEffect(UUID sender, short[] audio) {
		if (!isActive(sender) || audio == null || audio.length == 0) {
			tunnels.remove(sender);
			return audio;
		}
		Tunnel tunnel = tunnels.computeIfAbsent(sender, uuid -> new Tunnel());
		short[] result = new short[audio.length];
		for (int i = 0; i < audio.length; i++) {
			float processed = tunnel.process(audio[i]);
			result[i] = (short) Math.max(Math.min(processed, Short.MAX_VALUE),Short.MIN_VALUE);
		}
		return result;
	}

	public static void setEnabled(boolean value) {
		if (value != enabled) {
			tunnels.clear();
		}
		enabled = value;
	}

	public static void setInvisiblePlayers(Set<UUID> players) {
		invisiblePlayers = players;
	}

	public static void reset() {
		enabled = false;
		invisiblePlayers = Set.of();
		tunnels.clear();
	}
}
