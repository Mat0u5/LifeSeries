package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.compatibilities.voicechat.soundeffects.TunnelEffect;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;

public class InvisibilityClient {
	private static final float GLASS_FADE = 0.15F;
	private static boolean invisible;
	private static long startTime = -1;
	private static long endTime = -1;

	public static void tick() {
		boolean nowInvisible = AbilityChargesClient.isBeingUsed(Abilities.INVISIBILITY);
		if (nowInvisible != invisible) {
			invisible = nowInvisible;
			long now = System.nanoTime();
			if (invisible) {
				startTime = now;
				endTime = -1;
			}
			else {
				endTime = now;
			}
		}
		TunnelEffect.setEnabled(invisible);
	}

	public static boolean isInvisible() {
		return invisible;
	}

	public static float getGlassEffectStrength() {
		if (startTime < 0) return 0;
		long now = System.nanoTime();
		float fadeIn = OtherUtils.clamp((now - startTime) / 1.0E9F / GLASS_FADE, 0, 1);
		if (endTime < 0) return fadeIn;
		float fadeOut = 1 - (now - endTime) / 1.0E9F / GLASS_FADE;
		if (fadeOut <= 0) {
			startTime = -1;
			endTime = -1;
			return 0;
		}
		return Math.min(fadeIn, fadeOut);
	}

	public static float getGlassTime() {
		return startTime < 0 ? 0 : (System.nanoTime() - startTime) / 1.0E9F;
	}

	public static void reset() {
		invisible = false;
		endTime = -1;
		startTime = -1;
		TunnelEffect.reset();
	}
}
