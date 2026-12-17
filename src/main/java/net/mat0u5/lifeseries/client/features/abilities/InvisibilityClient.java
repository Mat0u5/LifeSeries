package net.mat0u5.lifeseries.client.features.abilities;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.LifeSeriesClient;
import net.mat0u5.lifeseries.compatibilities.voicechat.soundeffects.TunnelEffect;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class InvisibilityClient {
	private static final float GLASS_FADE = 0.15F;
	private static final float GHOST_PLAYER_ALPHA = 0.5F;
	private static final float PLAYER_FADE_SECONDS = 0.5F;
	private static final Map<UUID, Long> fadeStarts = new HashMap<>();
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
		TunnelEffect.setInvisiblePlayers(LifeSeries.isSeason(Seasons.FINAL_LIFE) ? Set.copyOf(LifeSeriesClient.invisiblePlayers.keySet()) : Set.of());
	}

	public static void onInvisible(UUID uuid) {
		fadeStarts.put(uuid, System.nanoTime());
	}

	// 0 to 1
	public static float getAlpha(Entity entity) {
		if (!(entity instanceof Player) || !LifeSeriesClient.isInvisible(entity.getUUID())) return 1;
		if (!LifeSeries.isSeason(Seasons.FINAL_LIFE)) return 0;

		LocalPlayer self = Minecraft.getInstance().player;
		float endAlpha = self != null && LifeSeriesClient.isInvisible(self.getUUID()) ? GHOST_PLAYER_ALPHA : 0;
		float seconds = (System.nanoTime() - fadeStarts.getOrDefault(entity.getUUID(), 0L))/1.0E9F;
		return Mth.lerp(OtherUtils.clamp(seconds / PLAYER_FADE_SECONDS, 0, 1), 1, endAlpha);
	}

	public static boolean isTranslucent(Entity entity) {
		float alpha = getAlpha(entity);
		return alpha > 0 && alpha < 1;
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
		fadeStarts.clear();
		endTime = -1;
		startTime = -1;
		TunnelEffect.reset();
	}
}
