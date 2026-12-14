package net.mat0u5.lifeseries.seasons.util;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.boogeyman.advanceddeaths.AdvancedDeathsManager;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.limitedlife.LimitedLifeLivesManager;
import net.mat0u5.lifeseries.seasons.season.secretlife.SecretLife;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.superpower.Necromancy;
import net.mat0u5.lifeseries.seasons.session.SessionAction;
import net.mat0u5.lifeseries.seasons.session.SessionTranscript;
import net.mat0u5.lifeseries.seasons.subin.SubInManager;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.LifeSkinsManager;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.lifeseries.utils.world.AnimationUtils;
import net.mat0u5.lifeseries.utils.world.DatapackIntegration;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.mat0u5.matlib.utils.other.Time;
import net.mat0u5.matlib.utils.other.Tuple;
import net.mat0u5.matlib.utils.player.PlayerListReference;
import net.mat0u5.matlib.utils.player.ScoreboardUtils;
import net.mat0u5.matlib.utils.player.TeamUtils;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static net.mat0u5.lifeseries.LifeSeries.*;
import static net.mat0u5.lifeseries.seasons.util.WatcherManager.isWatcher;

//? if <= 26.1 {
/*import net.minecraft.ChatFormatting;
*///?} else {
import net.minecraft.world.scores.TeamColor;
//?}
//? if >= 26.4
import net.minecraft.network.chat.Style;

public class LivesManager {
    public static final String SCOREBOARD_NAME = "Lives";
    public final ConfigRef<Boolean> FINAL_DEATH_LIGHTNING = ConfigRef.of(() -> LifeSeries.seasonConfig.FINAL_DEATH_LIGHTNING);
    public final ConfigRef<Boolean> SHOW_DEATH_TITLE = ConfigRef.of(() -> LifeSeries.seasonConfig.FINAL_DEATH_TITLE_SHOW);
    public final ConfigRef<Boolean> DEATH_TITLE_MATCH_DEATH_MESSAGE = ConfigRef.of(() -> LifeSeries.seasonConfig.DEATH_TITLE_MATCH_DEATH_MESSAGE);
    public final ConfigRef<Boolean> ONLY_CHANGE_LIVES_IN_SESSION = ConfigRef.of(() -> LifeSeries.seasonConfig.ONLY_CHANGE_LIVES_IN_SESSION);
    public final ConfigRef<Boolean> SEE_FRIENDLY_INVISIBLE_PLAYERS = ConfigRef.of(() -> LifeSeries.seasonConfig.SEE_FRIENDLY_INVISIBLE_PLAYERS);
    public static int MAX_TAB_NUMBER = 4;
    public final ConfigRef<Boolean> LIVES_SYSTEM_DISABLED = ConfigRef.of(() -> LifeSeries.seasonConfig.LIVES_SYSTEM_DISABLED);
    public final ConfigRef<Boolean> ROLL_LIVES = ConfigRef.of(() -> LifeSeries.seasonConfig.LIVES_RANDOMIZE);
    public final ConfigRef<Boolean> ROLL_LIVES_PSEUDORANDOM = ConfigRef.of(() -> LifeSeries.seasonConfig.LIVES_RANDOMIZE_PSEUDORANDOM);
    public int ROLL_MIN_LIVES = 2;
    public int ROLL_MAX_LIVES = 6;
    public final ConfigRef<Double> LIVES_RANDOMIZE_MINUTE = ConfigRef.of(() -> LifeSeries.seasonConfig.LIVES_RANDOMIZE_MINUTE);
    public final ConfigRef<Boolean> SHOW_LIFE_DIFF = ConfigRef.of(() -> LifeSeries.seasonConfig.LIVES_LIFE_DIFF_MESSAGE);
    public final ConfigRef<Boolean> LIVES_LOSE_KILLS_ONLY = ConfigRef.of(() -> LifeSeries.seasonConfig.LIVES_LOSE_KILLS_ONLY);
    public final ConfigRef<Boolean> CUSTOM_AVERAGE_ENABLED = ConfigRef.of(() -> LifeSeries.seasonConfig.LIVES_RANDOMIZE_CUSTOMAVG);
    public final ConfigRef<Double> CUSTOM_AVERAGE = ConfigRef.of(() -> LifeSeries.seasonConfig.LIVES_RANDOMIZE_AVERAGE);

    public boolean assignedLives = false;
    public boolean assignedLivesFinished = false;
    public Random rnd = new Random();

    public void reload() {
        updateTeams();

        int minLivesConfig = seasonConfig.LIVES_RANDOMIZE_MIN.get();
        int maxLivesConfig = seasonConfig.LIVES_RANDOMIZE_MAX.get();
        ROLL_MIN_LIVES = Math.min(minLivesConfig, maxLivesConfig);
        ROLL_MAX_LIVES = Math.max(minLivesConfig, maxLivesConfig);
    }

    public Map<Integer, PlayerTeam> getLivesTeams() {
        Map<Integer, PlayerTeam> result = new TreeMap<>();
        Collection<PlayerTeam> allTeams = TeamUtils.getAllTeams();
        if (allTeams != null) {
            for (PlayerTeam team : allTeams) {
                String name = team.getName();
                if (name.startsWith("lives_")) {
                    try {
                        int number = Integer.parseInt(name.replace("lives_",""));
                        result.put(number, team);
                    }catch(Exception e) {}
                }
            }
        }
        return result;
    }

    public void updateTeams() {
        MAX_TAB_NUMBER = 4;
        for (Map.Entry<Integer, PlayerTeam> entry : getLivesTeams().entrySet()) {
            MAX_TAB_NUMBER = Math.max(MAX_TAB_NUMBER, entry.getKey());
            entry.getValue().setSeeFriendlyInvisibles(SEE_FRIENDLY_INVISIBLE_PLAYERS.get());
        }
        SimplePackets.TAB_LIST_LIVES_CUTOFF.sendToAllClients(MAX_TAB_NUMBER);
    }

    public Integer getTeamCanKill(String teamName) {
        Integer teamConfig = seasonConfig.getOrCreateInt("team_cankill-"+teamName, defaultTeamCanKill(teamName));
        if (teamConfig <= -1) {
            teamConfig = defaultTeamCanKill(teamName);
            seasonConfig.setProperty("team_cankill-"+teamName, String.valueOf(teamConfig));
        }
        if (teamConfig <= -1) teamConfig = null;
        return teamConfig;
    }

    public Integer getTeamGainLives(String teamName) {
        String keyOld = "team_gainlvies-"+teamName;
        String key = "team_gainlives-"+teamName;

        String oldValue = seasonConfig.getProperty(keyOld);
        if (oldValue != null && seasonConfig.getProperty(key) == null) {
            seasonConfig.removeProperty(keyOld);
            seasonConfig.setProperty(key, oldValue);
        }

        Integer teamConfig = seasonConfig.getOrCreateInt(key, defaultTeamGainLife(teamName));
        if (teamConfig <= -1) {
            teamConfig = defaultTeamGainLife(teamName);
            seasonConfig.setProperty(key, String.valueOf(teamConfig));
        }
        if (teamConfig <= -1) teamConfig = null;
        return teamConfig;
    }

    public int defaultTeamCanKill(String teamName) {
        if (LifeSeries.isSeason(Seasons.FINAL_LIFE)) {
            if (teamName.equals("lives_2")) {
                return 3;
            }
            if (teamName.equals("lives_3") || teamName.equals("lives_4")) {
                return 5;
            }
        }
        if (LifeSeries.isSeason(Seasons.WILD_LIFE)) {
            if (teamName.equals("lives_2")) {
                return 3;
            }
        }
        if (LifeSeries.isSeason(Seasons.LIMITED_LIFE)) {
            if (teamName.equals("lives_2")) {
                return LimitedLifeLivesManager.YELLOW_TIME.get();
            }
        }
        if (teamName.equals("lives_1")) {
            return 1;
        }
        return -1;
    }

    public int defaultTeamGainLife(String teamName) {
        if (LifeSeries.isSeason(Seasons.FINAL_LIFE)) {
            //TODO - unknown
        }
        if (LifeSeries.isSeason(Seasons.WILD_LIFE)) {
            if (teamName.equals("lives_1") || teamName.equals("lives_2")) {
                return 4;
            }
        }
        if (LifeSeries.isSeason(Seasons.LIMITED_LIFE)) {
            if (teamName.equals("lives_1")) {
                return 1;
            }
            if (teamName.equals("lives_2")) {
                return LimitedLifeLivesManager.YELLOW_TIME.get();
            }
        }
        return -1;
    }

    public void updateTeamConfig(String teamName, Integer canKill, Integer gainLife) {
        if (canKill == null) canKill = -1;
        if (gainLife == null) gainLife = -1;
        seasonConfig.setProperty("team_cankill-"+teamName, String.valueOf(canKill));
        seasonConfig.setProperty("team_gainlives-"+teamName, String.valueOf(gainLife));
    }

    private static final String CONFIG_TEAM_LIST_KEY = "team_list";

    //~ if >= 26.2 'ChatFormatting' -> 'TeamColor' {
    public record LivesTeam(String name, String displayName, TeamColor color) {}

    public List<LivesTeam> getDefaultTeams() {
        return List.of(
                new LivesTeam("lives_null", "Unassigned", TeamColor.GRAY),
                new LivesTeam("lives_0", "Dead", TeamColor.DARK_GRAY),
                new LivesTeam("lives_1", "Red", TeamColor.RED),
                new LivesTeam("lives_2", "Yellow", TeamColor.YELLOW),
                new LivesTeam("lives_3", "Green", TeamColor.GREEN),
                new LivesTeam("lives_4", "Dark Green", TeamColor.DARK_GREEN)
        );
    }

    public void createTeams() {
        // Triggers on reload - updates all teams.
        if (TeamUtils.getAllTeams() == null) return;
        List<String> teamNames = getTeamList();
        for (String teamName : teamNames) {
            String displayName = seasonConfig.getProperty("team_name-" + teamName);
            TeamColor color = parseColor(seasonConfig.getProperty("team_color-" + teamName));
            createOrUpdateTeam(teamName, displayName == null ? teamName : displayName, color);
        }
        for (PlayerTeam team : new ArrayList<>(TeamUtils.getAllTeams())) {
            if (team.getName().startsWith("lives_") && !teamNames.contains(team.getName())) {
                TeamUtils.deleteTeam(team.getName());
            }
        }
    }

    public void setTeam(String teamName, String displayName, TeamColor color) {
        List<String> teamNames = getTeamList();
        if (!teamNames.contains(teamName)) {
            teamNames.add(teamName);
            seasonConfig.setProperty(CONFIG_TEAM_LIST_KEY, String.join(",", teamNames));
        }
        seasonConfig.setProperty("team_name-" + teamName, displayName);
        seasonConfig.setProperty("team_color-" + teamName, color.getSerializedName());
        createOrUpdateTeam(teamName, displayName, color);
    }

    public void removeTeam(String teamName) {
        if (isDefaultTeam(teamName)) return;
        List<String> teamNames = getTeamList();
        if (teamNames.remove(teamName)) {
            seasonConfig.setProperty(CONFIG_TEAM_LIST_KEY, String.join(",", teamNames));
        }
        seasonConfig.removeProperty("team_name-" + teamName);
        seasonConfig.removeProperty("team_color-" + teamName);
        TeamUtils.deleteTeam(teamName);
    }

    public boolean isDefaultTeam(String teamName) {
        return getDefaultTeam(teamName) != null;
    }

    @Nullable
    public LivesTeam getDefaultTeam(String teamName) {
        for (LivesTeam team : getDefaultTeams()) {
            if (team.name().equals(teamName)) return team;
        }
        return null;
    }

    private List<String> getTeamList() {
        String teamList = seasonConfig.getProperty(CONFIG_TEAM_LIST_KEY);
        List<String> teams = new ArrayList<>();
        if (teamList != null) {
            for (String teamName : teamList.split(",")) {
                String trimmed = teamName.trim();
                if (!trimmed.isEmpty() && !teams.contains(trimmed)) {
                    teams.add(trimmed);
                }
            }
        }

        // Restore any missing default teams
        boolean changed = teamList == null;
        for (LivesTeam team : getDefaultTeams()) {
            if (teams.contains(team.name())) continue;
            teams.add(team.name());
            changed = true;
            seasonConfig.setProperty("team_name-" + team.name(), team.displayName());
            seasonConfig.setProperty("team_color-" + team.name(), team.color().getSerializedName());
        }

        if (changed) {
            seasonConfig.setProperty(CONFIG_TEAM_LIST_KEY, String.join(",", teams));
        }
        return teams;
    }

    private void createOrUpdateTeam(String teamName, String displayName, TeamColor color) {
        if (TeamUtils.createTeam(teamName, displayName, color)) return;
        PlayerTeam team = TeamUtils.getTeam(teamName);
        if (team == null) return;
        //? if <= 26.1 {
        /*team.setColor(color);
        team.setDisplayName(Component.literal(displayName).withStyle(color));
        *///?} else {
        team.setColor(Optional.of(color));
        team.setDisplayName(Component.literal(displayName).withColor(color.textColor()));
        //?}
    }

    private TeamColor parseColor(@Nullable String name) {
        TeamColor color = null;
        if (name != null) {
            //? if <= 26.1 {
            /*color = TeamColor.getByName(name);
            *///?} else {
            color = TeamColor.byName(name);
            //?}
        }
        return color == null ? TeamColor.WHITE : color;
    }
    //~}

    public void createScoreboards() {
        ScoreboardUtils.createObjective(SCOREBOARD_NAME);
    }

    //~ if >= 26.2 'ChatFormatting' -> 'TeamColor' {
    public TeamColor getColorForLives(ServerPlayer player) {
        var team = player.getTeam();
        if (currentSeason.isTeamsSystemDisabledFor(player) && team != null) {
            //? if <= 26.1 {
            /*return team.getColor();
            *///?} else {
            return team.getColor().orElse(TeamColor.WHITE);
            //?}
        }
        return getColorForLives(getPlayerLives(player));
    }

    public TeamColor getColorForLives(Integer lives) {
        PlayerTeam team = TeamUtils.getTeam(getTeamForLives(lives));
        if (team != null) {
            //? if <= 26.1 {
            /*TeamColor color = team.getColor();
            if (color != null) {
                return color;
            }
            *///?} else {
            var color = team.getColor();
            if (color.isPresent()) {
                return color.get();
            }
            //?}
        }
        return TeamColor.DARK_GRAY;
    }

    public Component getFormattedLives(ServerPlayer player) {
        Integer lives = getPlayerLives(player);
        if (lives == null) {
            lives = 0;
        }
        TeamColor color = getColorForLives(player);
        //~ if >= 26.2 '.withStyle(color)' -> '.withColor(color.textColor())' {
        return Component.literal(String.valueOf(lives)).withColor(color.textColor());
        //~}
    }

    public Component getFormattedLives(@Nullable Integer lives) {
        if (lives == null) {
            lives = 0;
        }
        TeamColor color = getColorForLives(lives);
        //~ if >= 26.2 '.withStyle(color)' -> '.withColor(color.textColor())' {
        return Component.literal(String.valueOf(lives)).withColor(color.textColor());
        //~}
    }
    //~}

    public String getTeamForPlayer(ServerPlayer player) {
        if (LIVES_SYSTEM_DISABLED.get()) {
            return null;
        }
        Integer lives = getPlayerLives(player);
        return getTeamForLives(lives);
    }

    public String getTeamForLives(Integer lives) {
        String prefix = "lives_";
        String nullTeam = prefix+"null";
        if (lives == null) {
            return nullTeam;
        }
        List<Integer> livesTeams = new ArrayList<>();
        Collection<PlayerTeam> allTeams = TeamUtils.getAllTeams();
        if (allTeams != null) {
            for (PlayerTeam team : allTeams) {
                String name = team.getName();
                if (name.startsWith(prefix)) {
                    try {
                        int index = Integer.parseInt(name.replaceAll(prefix,""));
                        if (index == lives) {
                            return name;
                        }
                        livesTeams.add(index);
                    }catch(Exception ignored) {}
                }
            }
        }
        if (!livesTeams.isEmpty()) {
            Collections.sort(livesTeams);

            if (lives <= livesTeams.get(0)) {
                return prefix + livesTeams.get(0);
            }
            Collections.reverse(livesTeams);
            for (int i : livesTeams) {
                if (lives >= i) {
                    return prefix + i;
                }
            }
        }
        return nullTeam;
    }

    public String getLivesScoreboardName(ServerPlayer player) {
        return SubInManager.getLivesName(player);
    }

    @Nullable
    public Integer getPlayerLives(ServerPlayer player) {
        if (player == null) return null;
        if (isWatcher(player)) return null;
        return ScoreboardUtils.getScore(getLivesScoreboardName(player), SCOREBOARD_NAME);
    }

    public boolean hasAssignedLives(ServerPlayer player) {
        Integer lives = getPlayerLives(player);
        return lives != null;
    }

    public boolean isAlive(ServerPlayer player) {
        Integer lives = getPlayerLives(player);
        if (lives == null) return false;
        if (!hasAssignedLives(player)) return false;
        return lives > 0;
    }

    public boolean isDead(ServerPlayer player) {
        return !isAlive(player);
    }

    public void removePlayerLife(ServerPlayer player) {
        addToPlayerLives(player,-1);
    }

    public void resetPlayerLife(ServerPlayer player) {
        boolean livesChanged = ((IPlayer) player).ls$getLives() != null;
        ScoreboardUtils.resetScore(getLivesScoreboardName(player), SCOREBOARD_NAME);
        currentSeason.reloadPlayerTeam(player);
        currentSeason.assignDefaultLives(player);

        if (livesChanged) {
            LifeSkinsManager.refreshLifeSkin(player);
        }
    }

    public void resetAllPlayerLivesInner() {
        createScoreboards();
        //? if <= 1.20.2 {
        /*for (Score entry : ScoreboardUtils.getScores(SCOREBOARD_NAME)) {
            ScoreboardUtils.resetScore(entry.getOwner(), SCOREBOARD_NAME);
        }
        *///?} else {
        for (PlayerScoreEntry entry : ScoreboardUtils.getScores(SCOREBOARD_NAME)) {
            ScoreboardUtils.resetScore(entry.owner(), SCOREBOARD_NAME);
        }
        //?}

        currentSeason.reloadAllPlayerTeams();
    }

    public void resetAllPlayerLives() {
        resetAllPlayerLivesInner();
        PlayerUtils.getAllPlayers().forEach(currentSeason::assignDefaultLives);
    }

    public void addPlayerLife(ServerPlayer player) {
        addToPlayerLives(player,1);
    }

    public void addToPlayerLives(ServerPlayer player, int amount) {
        if (amount == 0) return;
        setPlayerLives(player, getAddLivesResult(player, amount));
    }

    public int getAddLivesResult(ServerPlayer player, int amount) {
        if (amount == 0) return 0;
        Integer currentLives = getPlayerLives(player);
        if (currentLives == null) currentLives = 0;
        int lives = currentLives + amount;
        if (lives < 0 && !Necromancy.isRessurectedPlayer(player)) lives = 0;
        return lives;
    }

    public void addToLivesNoUpdate(ServerPlayer player, int amount) {
        if (isWatcher(player)) return;
        Integer currentLives = getPlayerLives(player);
        if (currentLives == null) currentLives = 0;
        int lives = currentLives + amount;
        if (lives < 0) lives = 0;
        SessionTranscript.addRecordIfMissing(player);
        if (!LIVES_SYSTEM_DISABLED.get()) ScoreboardUtils.setScore(getLivesScoreboardName(player), SCOREBOARD_NAME, lives);
    }

    public void receiveLifeFromOtherPlayer(Component playerName, ServerPlayer target, boolean isRevive) {
        if (target == null) return;
        ModifiableSound.LIVES_RECEIVE.play(target, 10, 1);
        if (seasonConfig.GIVELIFE_BROADCAST.get()) {
            PlayerUtils.broadcastMessageExcept(ModifiableText.GIVELIFE_RECEIVE_OTHER.get(target, playerName), target);
        }
        ((IPlayer) target).ls$message(ModifiableText.GIVELIFE_RECEIVE_SELF.get(playerName));
        PlayerUtils.sendTitleWithSubtitle(target, ModifiableText.GIVELIFE_RECEIVE_SELF_TITLE.get(), ModifiableText.GIVELIFE_RECEIVE_SELF_TITLE_SUBTITLE.get(playerName), 10, 60, 10);
        AnimationUtils.createSpiral(target, 175);
        currentSeason.reloadPlayerTeam(target);
        SessionTranscript.givelife(playerName, target);
        if (isRevive && isAlive(target)) {
            PlayerUtils.safelyPutIntoSurvival(target);
        }
    }

    public void setPlayerLives(ServerPlayer player, int lives) {
        setPlayerLives(player, lives, false);
    }

    public void setPlayerLives(ServerPlayer player, int lives, boolean ignoreFinalDeath) {
        if (player == null || isWatcher(player)) return;
        Integer livesBefore = getPlayerLives(player);
        boolean livesChanged = !Objects.equals(lives, livesBefore);
        SessionTranscript.addRecordIfMissing(player);
        if (!LIVES_SYSTEM_DISABLED.get()) ScoreboardUtils.setScore(getLivesScoreboardName(player), SCOREBOARD_NAME, lives);
        if (lives <= 0 && !ignoreFinalDeath) {
            playerLostAllLives(player, livesBefore);
        }
        else if (player.isSpectator()) {
            PlayerUtils.safelyPutIntoSurvival(player);
        }
        currentSeason.reloadPlayerTeam(player);

        if (SubInManager.isSubbingIn(player.getUUID())) {
            String substitutedPlayerName = OtherUtils.profileName(SubInManager.getSubstitutedPlayer(player.getUUID()));
            setScore(substitutedPlayerName, lives);
        }
        if (livesChanged) {
            onPlayerLivesChanged(player);
        }
    }

    public void onPlayerLivesChanged(ServerPlayer player) {
        LifeSkinsManager.refreshLifeSkin(player);
    }

    public void setScore(String playerName, int lives) {
        if (LIVES_SYSTEM_DISABLED.get()) return;
        ScoreboardUtils.setScore(playerName, SCOREBOARD_NAME, lives);
        currentSeason.reloadAllPlayerTeams();
    }

    @Nullable
    public Integer getScoreLives(String playerName) {
        return ScoreboardUtils.getScore(playerName, SCOREBOARD_NAME);
    }

    @Nullable
    public Boolean isOnLastLife(ServerPlayer player) {
        return isOnSpecificLives(player, 1);
    }

    public boolean isOnLastLife(ServerPlayer player, boolean fallback) {
        Boolean isOnLastLife = isOnLastLife(player);
        if (isOnLastLife == null) return fallback;
        return isOnLastLife;
    }

    @Nullable
    public Boolean isOnSpecificLives(ServerPlayer player, int check) {
        if (isDead(player)) return null;
        Integer lives = getPlayerLives(player);
        if (lives == null) return null;
        return lives == check;
    }

    public boolean isOnSpecificLives(ServerPlayer player, int check, boolean fallback) {
        Boolean isOnLife = isOnSpecificLives(player, check);
        if (isOnLife == null) return fallback;
        return isOnLife;
    }

    @Nullable
    public Boolean isOnAtLeastLives(ServerPlayer player, int check) {
        if (isDead(player)) return null;
        Integer lives = getPlayerLives(player);
        if (lives == null) return null;
        return lives >= check;
    }

    public boolean isOnAtLeastLives(ServerPlayer player, int check, boolean fallback) {
        Boolean isOnAtLeast = isOnAtLeastLives(player, check);
        if (isOnAtLeast == null) return fallback;
        return isOnAtLeast;
    }


    public void playerLostAllLives(ServerPlayer player, Integer livesBefore) {
        if (livesBefore != null) {
            player.setGameMode(GameType.SPECTATOR);
        }
        Vec3 pos = player.position();
        HashMap<Vec3, List<Float>> info = new HashMap<>();
        info.put(pos, List.of(player.getYRot(),player.getXRot()));
        currentSeason.respawnPositions.put(player.getUUID(), info);
        currentSeason.dropItemsOnLastDeath(player);
        if (livesBefore != null) {
            if (FINAL_DEATH_LIGHTNING.get()) {
                LevelUtils.summonHarmlessLightning(player);
            }
            if (livesBefore > 0) {
                Necromancy.clearedPlayers.remove(player.getUUID());
                ModifiableSound.DEATH_FINAL.broadcast();
                TaskScheduler.schedulePriorityTask(1, () -> showDeathTitle(player));
                DatapackIntegration.EVENT_PLAYER_FINAL_DEATH.trigger(new DatapackIntegration.Events.MacroEntry("Player", player.getScoreboardName()));
                SessionTranscript.onPlayerLostAllLives(player);
            }
        }
        currentSeason.boogeymanManager.playerLostAllLives(player);
    }

    public void showDeathTitle(ServerPlayer player) {
        if (player == null) return;
        if (SHOW_DEATH_TITLE.get()) {
            List<ServerPlayer> otherPlayers = PlayerUtils.getAllPlayers();
            otherPlayers.remove(player);
            UUID uuid = player.getUUID();
            boolean showedDeathTitle = false;
            if (latestDeathMessages.containsKey(uuid) && DEATH_TITLE_MATCH_DEATH_MESSAGE.get()) {
                Tuple<Boolean, Component> latestDeathMessage = removeFirstPlayerComponent(latestDeathMessages.get(uuid));
                if (Objects.equals(latestDeathMessage.x, true)) {
                    PlayerUtils.sendTitleWithSubtitleToPlayers(otherPlayers, ModifiableText.FINAL_DEATH_TITLE.get(player), latestDeathMessage.y, 20, 80, 20);
                    showedDeathTitle = true;
                }
            }
            if (!showedDeathTitle) {
                PlayerUtils.sendTitleWithSubtitleToPlayers(otherPlayers, ModifiableText.FINAL_DEATH_TITLE.get(player), ModifiableText.FINAL_DEATH_TITLE_SUBTITLE.get(), 20, 80, 20);
            }
            PlayerUtils.sendTitleWithSubtitleToPlayers(List.of(player), ModifiableText.FINAL_DEATH_SELF_TITLE.get(), ModifiableText.FINAL_DEATH_SELF_TITLE_SUBTITLE.get(), 20, 80, 20);
        }
        Component deathMessage = ModifiableText.FINAL_DEATH.get(player);
        if (!deathMessage.getString().isEmpty()) {
            if (SHOW_LIFE_DIFF.get()) {
                TaskScheduler.schedulePriorityTask(1, () -> {
                    PlayerUtils.broadcastMessage(deathMessage);
                });
            }
            else {
                PlayerUtils.broadcastMessage(deathMessage);
            }
        }
    }

    public List<ServerPlayer> getNonAssignedPlayers() {
        List<ServerPlayer> players = PlayerUtils.getAllFunctioningPlayers();
        players.removeIf(player -> getPlayerLives(player) != null);
        return players;
    }

    public List<ServerPlayer> getNonRedPlayers() {
        List<ServerPlayer> players = PlayerUtils.getAllFunctioningPlayers();
        players.removeIf(player -> isOnLastLife(player, true));
        return players;
    }

    public List<ServerPlayer> getPlayersOnLives(int lives) {
        List<ServerPlayer> players = PlayerUtils.getAllFunctioningPlayers();
        players.removeIf(player -> !isOnSpecificLives(player, lives, false));
        return players;
    }

    public List<ServerPlayer> getRedPlayers() {
        List<ServerPlayer> players = PlayerUtils.getAllFunctioningPlayers();
        players.removeIf(player -> !isOnLastLife(player, false));
        return players;
    }

    public List<ServerPlayer> getAlivePlayers() {
        List<ServerPlayer> players = PlayerUtils.getAllFunctioningPlayers();
        players.removeIf(this::isDead);
        return players;
    }

    public List<ServerPlayer> getDeadPlayers() {
        List<ServerPlayer> players = PlayerUtils.getAllFunctioningPlayers();
        players.removeIf(this::isAlive);
        return players;
    }

    public boolean canChangeLives(ServerPlayer player) {
        if (isExcludedFromLivesSystem(player)) return false;
        return canChangeLivesNoExclusions(player);
    }

    public boolean canChangeLivesNoExclusions(ServerPlayer player) {
        if (ONLY_CHANGE_LIVES_IN_SESSION.get() && currentSession != null && !AdvancedDeathsManager.hasQueuedDeath(player)) {
            return currentSession.statusStarted();
        }
        return true;
    }

    public boolean isExcludedFromLivesSystem(ServerPlayer player) {
        return false;
    }

    public boolean anyPlayersOnLives(int lives) {
        for (ServerPlayer player : getAlivePlayers()) {
            if (isOnSpecificLives(player, lives, false)) return true;
        }
        return false;
    }

    public boolean anyPlayersAtLeastLives(int lives) {
        for (ServerPlayer player : getAlivePlayers()) {
            if (isOnAtLeastLives(player, lives, false)) return true;
        }
        return false;
    }

    public void addSessionActions() {
        if (ROLL_LIVES.get()) {
            currentSession.addSessionAction(new SessionAction(Time.minutes(LIVES_RANDOMIZE_MINUTE.get()), ModifiableText.SESSION_ACTION_ASSIGN_LIVES.getString()) {
                @Override
                public void trigger() {
                    assignRandomLivesToUnassignedPlayers();
                }
            });
        }
    }

    public void assignRandomLivesToUnassignedPlayers() {
        if (!ROLL_LIVES.get()) return;
        assignedLives = true;
        List<ServerPlayer> assignTo = new ArrayList<>();
        for (ServerPlayer player : PlayerUtils.getAllFunctioningPlayers()) {
            if (((IPlayer) player).ls$hasAssignedLives()) continue;
            assignTo.add(player);
        }
        if (assignTo.isEmpty()) return;
        assignRandomLives(assignTo);
    }

    public void assignRandomLives(List<ServerPlayer> players) {
        players.forEach(this::resetPlayerLife);
        PlayerUtils.sendTitleToPlayers(players, ModifiableText.LIVES_RANDOMIZE_TITLE.get(), 10, 40, 10);
        PlayerListReference ref = PlayerListReference.of(players);
        TaskScheduler.scheduleTask(Time.seconds(3), ()-> rollLives(ref.get()));
    }

    public Map<ServerPlayer, Integer> getFinalRandomLives(List<ServerPlayer> players) {
        Map<ServerPlayer, Integer> lives = new HashMap<>();

        int totalSize = players.size();

        if (CUSTOM_AVERAGE_ENABLED.get()) {
            int targetTotal = (int) Math.round(totalSize * CUSTOM_AVERAGE.get());
            int minTotal = totalSize * ROLL_MIN_LIVES;
            int maxTotal = totalSize * ROLL_MAX_LIVES;

            targetTotal = Math.max(minTotal, Math.min(targetTotal, maxTotal));

            for (ServerPlayer player : players) {
                lives.put(player, ROLL_MIN_LIVES);
            }

            int remaining = targetTotal - minTotal;
            List<ServerPlayer> playerList = new ArrayList<>(players);

            while (remaining > 0 && !playerList.isEmpty()) {
                ServerPlayer player = playerList.get(rnd.nextInt(playerList.size()));
                int current = lives.get(player);
                if (current < ROLL_MAX_LIVES) {
                    lives.put(player, current + 1);
                    remaining--;
                }
                else {
                    playerList.remove(player);
                }
            }
            return lives;
        }

        int chosenNotRandomly = ROLL_MIN_LIVES;
        for (ServerPlayer player : players) {
            if (ROLL_LIVES_PSEUDORANDOM.get()) {
                int diff = ROLL_MAX_LIVES-ROLL_MIN_LIVES+2;
                if (chosenNotRandomly <= ROLL_MAX_LIVES && totalSize > diff) {
                    lives.put(player, chosenNotRandomly);
                    chosenNotRandomly++;
                    continue;
                }
            }

            int randomLives = getRandomLife();
            lives.put(player, randomLives);
        }
        return lives;
    }

    public void rollLives(List<ServerPlayer> players) {
        if (players == null || players.isEmpty()) return;
        int delay = showRandomNumbers(players) + 20;

        Map<ServerPlayer, Integer> lives = getFinalRandomLives(players);

        PlayerListReference ref = PlayerListReference.of(players);
        TaskScheduler.scheduleTask(delay, () -> {
            //Show the actual amount of lives for one cycle
            for (Map.Entry<ServerPlayer, Integer> playerEntry : lives.entrySet()) {
                Integer livesNum = playerEntry.getValue();
                ServerPlayer player = playerEntry.getKey();
                Component textLives = getFormattedLives(livesNum);
                PlayerUtils.sendTitle(player, textLives, 0, 25, 0);
            }
            ModifiableSound.LIVES_ROLL.play(ref.get());
        });

        delay += 20;

        TaskScheduler.scheduleTask(delay, () -> {
            //Show "x lives." screen
            for (Map.Entry<ServerPlayer, Integer> playerEntry : lives.entrySet()) {
                Integer livesNum = playerEntry.getValue();
                ServerPlayer player = playerEntry.getKey();
                String lifeOrLives = TextUtils.pluralize("life","lives", livesNum);
                Component textLives = ModifiableText.LIVES_RANDOMIZE_RESULT.get(getFormattedLives(livesNum), lifeOrLives);
                PlayerUtils.sendTitle(player, textLives, 0, 60, 20);
                SessionTranscript.assignRandomLives(player, livesNum);
                setPlayerLives(player, livesNum);
            }
            ModifiableSound.LIVES_ROLL_ASSIGN.play(lives.keySet());
            currentSeason.reloadAllPlayerTeams();
            rollLivesFinished();
        });
    }

    public void rollLivesFinished() {
        assignedLivesFinished = true;
    }

    public int showRandomNumbers(List<ServerPlayer> players) {
        int currentDelay = 0;
        int lastLives = -1;
        for (int i = 0; i < 80; i++) {
            if (i >= 75) currentDelay += 20;
            else if (i >= 65) currentDelay += 8;
            else if (i >= 50) currentDelay += 4;
            else if (i >= 30) currentDelay += 2;
            else currentDelay += 1;

            int lives = getRandomLife(lastLives);
            lastLives = lives;

            PlayerListReference ref = PlayerListReference.of(players);
            TaskScheduler.scheduleTask(currentDelay, () -> {
                var listNew = ref.get();
                PlayerUtils.sendTitleToPlayers(listNew, getFormattedLives(lives), 0, 25, 0);
                ModifiableSound.LIVES_ROLL.play(listNew);
            });
        }

        return currentDelay;
    }

    public int getRandomLife() {
        int minLives = ROLL_MIN_LIVES;
        int maxLives = ROLL_MAX_LIVES;
        return rnd.nextInt(minLives, maxLives+1);
    }

    public boolean onlyOnePossibleLife() {
        return ROLL_MIN_LIVES == ROLL_MAX_LIVES;
    }

    public int getRandomLife(int except) {
        if (!onlyOnePossibleLife()){
            int tries = 0;
            while (tries < 100) {
                tries++;
                int lives = getRandomLife();
                if (lives != except) {
                    return lives;
                }
            }
        }
        return getRandomLife();
    }

    public void onPlayerFinishJoining(ServerPlayer player) {
        if (!ROLL_LIVES.get()) return;
        if (!assignedLives) return;
        if (hasAssignedLives(player)) return;
        if (((IPlayer) player).ls$isWatcher()) return;
        PlayerUtils.broadcastMessageToAdmins(ModifiableText.LIVES_RANDOMIZE_SINGLE.get(player));
        assignRandomLives(new ArrayList<>(List.of(player)));
    }

    public Map<UUID, Integer> lastPlayerLives = new HashMap<>();
    public static Map<UUID, Double> lastPlayerHealth = new HashMap<>();
    public void updateLastStats() {
        for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
            lastPlayerLives.put(player.getUUID(), ((IPlayer) player).ls$getLives());
            if (currentSeason instanceof SecretLife secretLife) {
                lastPlayerHealth.put(player.getUUID(), secretLife.getPlayerHealth(player));
            }
        }

    }

    public Component modifyBroadcastDeathMessage(Component original) {
        try {
            MutableComponent result = Component.empty();
            for (Component part : toFlatList(original)) {
                result.append(part);
                //? if <= 1.21.4 {
                /*if (part.getStyle().getClickEvent() != null && part.getStyle().getClickEvent().getAction() == ClickEvent.Action.SUGGEST_COMMAND) {
                    String command = part.getStyle().getClickEvent().getValue();
                *///?} else {
                if (part.getStyle().getClickEvent() instanceof ClickEvent.SuggestCommand suggestCommandEvent) {
                    String command = suggestCommandEvent.command();
                //?}
                    String playerName = command.replaceFirst("/tell ", "").strip();
                     ServerPlayer player = PlayerUtils.getPlayer(playerName);
                    if (player != null) {
                        Component add = getDeathMessageAdd(player);
                        if (add != null) result.append(add);
                    }
                }
            }
            return result;
        }catch(Exception ignored) {}
        return original;
    }

    public Tuple<Boolean, Component> removeFirstPlayerComponent(Component original) {
        boolean removed = false;
        try {
            MutableComponent result = Component.empty();
            int partNum = 0;
            for (Component part : toFlatList(original)) {
                if (partNum == 0) {
                    //? if <= 1.21.4 {
                    /*if (part.getStyle().getClickEvent() != null && part.getStyle().getClickEvent().getAction() == ClickEvent.Action.SUGGEST_COMMAND) {
                        String command = part.getStyle().getClickEvent().getValue();
                    *///?} else {
                    if (part.getStyle().getClickEvent() instanceof ClickEvent.SuggestCommand suggestCommandEvent) {
                        String command = suggestCommandEvent.command();
                    //?}
                        if (command.startsWith("/tell ")) {
                            removed = true;
                        }
                    }
                }
                if (partNum > 0 || !removed)  {
                    result.append(part);
                }
                partNum++;
            }
            return Tuple.of(removed, result);
        }catch(Exception ignored) {}
        return Tuple.of(false, original);
    }

    private static List<Component> toFlatList(Component component) {
        //? if <= 26.3 {
        /*return component.toFlatList();
         *///?} else {
        List<Component> result = new ArrayList<>();
        component.visitWithoutResult((style, contents) -> {
            if (!contents.isEmpty()) {
                result.add(Component.literal(contents).withStyle(style));
            }
            return Optional.empty();
        }, Style.EMPTY);
        return result;
        //?}
    }

    public Component getDeathMessageAdd(ServerPlayer player) {
        Integer lastLives = lastPlayerLives.get(player.getUUID());
        Integer currentLives = ((IPlayer) player).ls$getLives();

        if (lastLives == null || currentLives == null) return null;
        int livesDiff = currentLives - lastLives;
        String message = livesManager.getFormattedLives(Math.abs(livesDiff)).getString();
        if (livesDiff == 0 && currentSeason instanceof SecretLife secretLife && lastPlayerHealth.containsKey(player.getUUID())) {
            double healthDiff = secretLife.getPlayerHealth(player) - lastPlayerHealth.get(player.getUUID());
            livesDiff = (int)(healthDiff/2.0);
            message = livesManager.getFormattedLives(Math.abs(livesDiff)).getString() + "❤";
        }

        if (livesDiff == 0) return null;
        if (livesDiff > 0) {
            return ModifiableText.LIVES_SHOW_DIFF_GAIN.get(message);
        }
        else {
            return ModifiableText.LIVES_SHOW_DIFF_LOSS.get(message);
        }
    }

    private Map<UUID, Component> latestDeathMessages = new ConcurrentHashMap<>();
    public void deathMessage(ServerPlayer player, Component component) {
        if (player == null) return;
        UUID uuid = player.getUUID();
        latestDeathMessages.put(uuid, component);
        TaskScheduler.scheduleTask(10, () -> latestDeathMessages.remove(uuid));
    }
}
