package net.mat0u5.lifeseries.seasons.season.finallife;

import net.mat0u5.lifeseries.seasons.util.LivesManager;
import net.mat0u5.lifeseries.utils.player.ProfileManager;
import net.mat0u5.matlib.utils.player.ScoreboardUtils;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static net.mat0u5.lifeseries.LifeSeries.currentSeason;

//? if <= 26.1 {
/*import net.minecraft.ChatFormatting;
*///?} else {
import net.minecraft.world.scores.TeamColor;
//?}

public class FinalLifeLivesManager extends LivesManager {
	//~ if >= 26.2 'ChatFormatting' -> 'TeamColor' {
	@Override
	public List<LivesTeam> getDefaultTeams() {
		return List.of(
				new LivesTeam("lives_null", "Unassigned", TeamColor.GRAY),
				new LivesTeam("lives_0", "Dead", TeamColor.DARK_GRAY),
				new LivesTeam("lives_1", "Dark Red", TeamColor.DARK_RED),
				new LivesTeam("lives_2", "Red", TeamColor.RED),
				new LivesTeam("lives_3", "Orange", TeamColor.GOLD),
				new LivesTeam("lives_4", "Yellow", TeamColor.YELLOW),
				new LivesTeam("lives_5", "Green", TeamColor.GREEN),
				new LivesTeam("lives_6", "Dark Green", TeamColor.DARK_GREEN)
		);
	}
	//~}

	@Override
	public String getLivesScoreboardName(ServerPlayer player) {
		if (isBoogeyman(player)) {
			migrateBoogeymanLives(player.getUUID(), ProfileManager.getOriginalName(player.getUUID()));
			return player.getStringUUID();
		}
		return super.getLivesScoreboardName(player);
	}

	public void migrateBoogeymanLives(UUID uuid, String realName) {
		String key = uuid.toString();
		if (realName == null || realName.isEmpty() || realName.equals(key) || ScoreboardUtils.getScore(key, SCOREBOARD_NAME) != null) return;
		Integer lives = ScoreboardUtils.getScore(realName, SCOREBOARD_NAME);
		if (lives == null) return;
		ScoreboardUtils.setScore(key, SCOREBOARD_NAME, lives);
		ScoreboardUtils.resetScore(realName, SCOREBOARD_NAME);
	}

	@Override
	public boolean isExcludedFromLivesSystem(ServerPlayer player) {
		if (isBoogeyman(player)) return true;
		return super.isExcludedFromLivesSystem(player);
	}

	@Override
	public void setPlayerLives(ServerPlayer player, int lives, boolean ignoreFinalDeath) {
		if (!isBoogeyman(player) || !(currentSeason instanceof FinalLife finalLife)) {
			super.setPlayerLives(player, lives, ignoreFinalDeath);
			return;
		}
		// No extra logic for boogeyman lives change.
		Integer livesBefore = getPlayerLives(player);
		if (!LIVES_SYSTEM_DISABLED.get()) ScoreboardUtils.setScore(getLivesScoreboardName(player), SCOREBOARD_NAME, lives);
		if (!Objects.equals(lives, livesBefore)) onPlayerLivesChanged(player);
		finalLife.finalLifeBoogeymanManager.onLivesChanged(player);
	}

	private static boolean isBoogeyman(ServerPlayer player) {
		return currentSeason instanceof FinalLife finalLife && finalLife.finalLifeBoogeymanManager.isBoogeyman(player);
	}
}
