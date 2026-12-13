package net.mat0u5.lifeseries.seasons.util;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.seasons.season.doublelife.DoubleLife;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.utils.player.ScoreboardUtils;
import net.mat0u5.matlib.utils.player.TeamUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerScoreEntry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static net.mat0u5.lifeseries.LifeSeries.*;

//? if <= 26.1 {
/*import net.minecraft.ChatFormatting;
*///?} else {
import net.minecraft.world.scores.TeamColor;
//?}

public class WatcherManager {
    public static final String SCOREBOARD_NAME = "Watchers";
    public static final String TEAM_NAME = "watcher";
    public static final String TEAM_DISPLAY_NAME = "Watcher";
    private static List<String> watchers = new ArrayList<>();
    public static ConfigRef<Boolean> WATCHERS_IN_TAB = ConfigRef.of(() -> LifeSeries.seasonConfig.WATCHERS_IN_TAB);
    public static ConfigRef<Boolean> WATCHERS_SEE_BOOGEY_AND_SOCIETY = ConfigRef.of(() -> LifeSeries.seasonConfig.WATCHERS_SEE_BOOGEY_AND_SOCIETY);
    public static ConfigRef<Boolean> WATCHERS_LATEJOIN = ConfigRef.of(() -> LifeSeries.seasonConfig.WATCHERS_LATEJOIN);

    public static void onPlayerJoin(ServerPlayer player) {
        if (WATCHERS_LATEJOIN.get() && !isWatcher(player) && (currentSession.statusStarted() || currentSession.statusPaused())) {
            if (!((IPlayer) player).ls$hasAssignedLives()) {
                addWatcher(player);
                TaskScheduler.schedulePriorityTask(1, () -> {
                    PlayerUtils.broadcastMessageToAdmins(ModifiableText.WATCHER_LATEJOIN.get(player));
                    player.setGameMode(GameType.SPECTATOR);
                });
            }
        }
    }

    public static void createTeams() {
        //~ if >= 26.2 'ChatFormatting' -> 'TeamColor' {
        TeamUtils.createTeam(WatcherManager.TEAM_NAME, WatcherManager.TEAM_DISPLAY_NAME, TeamColor.DARK_GRAY);
        //~}
    }

    public static void createScoreboards() {
        ScoreboardUtils.createObjective(WatcherManager.SCOREBOARD_NAME);
    }

    public static void reloadWatchers() {
        watchers.clear();
        //? if <= 1.20.2 {
        /*Collection<Score> entries = ScoreboardUtils.getScores(SCOREBOARD_NAME);
        if (entries == null || entries.isEmpty()) return;
        for (Score entry : entries) {
            if (entry.getScore() <= 0) continue;
            watchers.add(entry.getOwner());
        }
        *///?} else {
        Collection<PlayerScoreEntry> entries = ScoreboardUtils.getScores(SCOREBOARD_NAME);
        if (entries == null || entries.isEmpty()) return;
        for (PlayerScoreEntry entry : entries) {
            if (entry.value() <= 0) continue;
            watchers.add(entry.owner());
        }
        //?}
    }

    public static void addWatcher(ServerPlayer player) {
        watchers.add(player.getScoreboardName());
        ScoreboardUtils.setScore(player, SCOREBOARD_NAME, 1);
        livesManager.resetPlayerLife(player);
        player.setGameMode(GameType.SPECTATOR);
        if (currentSeason instanceof DoubleLife doubleLife) {
            doubleLife.resetSoulmate(player);
        }
        ((IPlayer) player).ls$message(ModifiableText.WATCHER_JOIN.get());
        PlayerUtils.resendCommandTree(player);
    }

    public static void removeWatcher(ServerPlayer player) {
        watchers.remove(player.getScoreboardName());
        ScoreboardUtils.resetScore(player, SCOREBOARD_NAME);
        livesManager.resetPlayerLife(player);
        ((IPlayer) player).ls$message(ModifiableText.WATCHER_LEAVE.get());
        PlayerUtils.resendCommandTree(player);
    }

    public static boolean isWatcher(Player player) {
        return watchers.contains(player.getScoreboardName());
    }

    public static boolean isWatcher(String playerName) {
        return watchers.contains(playerName);
    }

    public static List<String> getWatchers() {
        return watchers;
    }

    public static List<ServerPlayer> getWatcherPlayers() {
        List<ServerPlayer> watcherPlayers = PlayerUtils.getAllPlayers();
        watcherPlayers.removeIf(player -> !isWatcher(player));
        return watcherPlayers;
    }
}
