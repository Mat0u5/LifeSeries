package net.mat0u5.lifeseries.seasons.season.finallife.boogeyman;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.events.Events;
import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLife;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeLivesManager;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility;
import net.mat0u5.lifeseries.seasons.session.SessionTranscript;
import net.mat0u5.lifeseries.seasons.util.LivesManager;
import net.mat0u5.lifeseries.seasons.util.WatcherManager;
import net.mat0u5.lifeseries.utils.enums.BoogeymanColor;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.LifeSkinsManager;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.lifeseries.utils.player.ProfileManager;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.events.EventResult;
import net.mat0u5.matlib.utils.other.Time;
import net.mat0u5.matlib.utils.other.Triple;
import net.mat0u5.matlib.utils.player.PermissionManager;
import net.mat0u5.matlib.utils.player.PlayerReference;
import net.mat0u5.matlib.utils.player.ScoreboardUtils;
import net.mat0u5.matlib.utils.player.TeamUtils;
import net.mat0u5.matlib.utils.resource.ResourceHandler;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;

import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static net.mat0u5.lifeseries.LifeSeries.currentSeason;
import static net.mat0u5.lifeseries.LifeSeries.currentSession;
import static net.mat0u5.lifeseries.LifeSeries.livesManager;
import static net.mat0u5.matlib.MatLib.server;

//? if <= 26.1 {
/*import net.minecraft.ChatFormatting;
*///?} else {
import net.minecraft.world.scores.TeamColor;
//?}
//? if >= 1.20.5 {
import net.minecraft.core.Holder;
//?}

public class FinalLifeBoogeymanManager {
	public static final String SCOREBOARD_NAME = "finallife_boogeyman";
	public static final String HEARTBEAT_SCOREBOARD_NAME = "finallife_boogeyman_heartbeat_off";
	public static final String TEAM_NAME = "finallife_boogeyman";
	public static final String DEFAULT_USERNAME = "The_Boogeyman";
	private static final int SCOREBOARD_STATUS_ALIVE = 1;
	private static final int SCOREBOARD_STATUS_DEAD = 2;
	private static final int SCOREBOARD_STATUS_KILLED = 3;
	private static final int HEARTBEAT_DELAY_FAR = 40;
	private static final int HEARTBEAT_DELAY_CLOSE = 10;
	private static final float HEARTBEAT_VOLUME_FAR = 0.2f;
	private static final float HEARTBEAT_VOLUME_CLOSE = 1;
	private static final double HEARTBEAT_MAX_DISTANCE = 5;
	private static final int SAFE_SPAWN_RANGE = 5;
	public static boolean hideAdvancementMessage = false;
	public final ConfigRef<Double> SPAWN_MINUTE = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_LIFE_BOOGEYMAN_SPAWN_MINUTE);
	public final ConfigRef<Boolean> BOOGEYMAN_ENABLED = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_LIFE_BOOGEYMAN);
	public final ConfigRef<List<String>> BOOGEYMAN_LIST = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_LIFE_BOOGEYMAN_LIST);
	public final ConfigRef<Boolean> BOOGEYMAN_HIDE_IN_TAB = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_LIFE_BOOGEYMAN_HIDE_IN_TAB);
	public static final ConfigRef<Boolean> BOOGEYMAN_HIDE_ARMOR = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_LIFE_BOOGEYMAN_HIDE_ARMOR); // Synced value
	public final ConfigRef<Boolean> UNBREAKABLE_ITEMS = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_LIFE_BOOGEYMAN_UNBREAKABLE_ITEMS);
	public final ConfigRef<Boolean> HEARTBEAT = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_LIFE_BOOGEYMAN_HEARTBEAT);
	public final ConfigRef<Double> HEARTBEAT_RANGE = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_LIFE_BOOGEYMAN_HEARTBEAT_RANGE);
	public final ConfigRef<BoogeymanColor> COLOR = ConfigRef.of(() -> FinalLifeConfig.get().FINAL_LIFE_BOOGEYMAN_NAME_COLOR);

	//? if <= 1.20.3 {
	/*private static final MobEffect SPEED_EFFECT = MobEffects.SPEED;
	*///?} else {
	private static final Holder<MobEffect> SPEED_EFFECT = MobEffects.SPEED;
	//?}

	private List<UUID> boogeymen = new ArrayList<>();
	private final Set<UUID> disguised = new HashSet<>();
	private final Map<UUID, GameType> hiddenGameModes = new HashMap<>();
	private final Map<UUID, Integer> lastHeartbeats = new HashMap<>();
	private final Map<UUID, Boolean> sentHeartbeatIcons = new HashMap<>();

	public boolean isEnabled() {
		return BOOGEYMAN_ENABLED.get();
	}

	public void onReload() {
		List<UUID> newBoogeymen = new ArrayList<>();
		for (String uuidStr : BOOGEYMAN_LIST.get()) {
			try {
				UUID uuid = UUID.fromString(uuidStr);
				if (!newBoogeymen.contains(uuid)) newBoogeymen.add(uuid);
			}catch(Exception ignored) {}
		}
		boogeymen = newBoogeymen;
		PlayerUtils.getAllPlayers().forEach(player -> checkBoogeymanStatus(player, true));
		updateAnonymizer();
	}

	private void updateAnonymizer() {
		BoogeymanLogFilter.create();
		List<UUID> hidden = isEnabled() ? boogeymen : List.of();
		if (server != null && livesManager instanceof FinalLifeLivesManager flLivesManager) {
			hidden.forEach(uuid -> flLivesManager.migrateBoogeymanLives(uuid, getRealName(uuid)));
		}
		BoogeymanAnonymizer.update(hidden, getBoogeymanUsername());
	}

	//~ if >= 26.2 'ChatFormatting' -> 'TeamColor' {
	public String getTeamForPlayer(ServerPlayer player) {
		TeamColor color = getTeamColor(player);
		String teamName = TEAM_NAME + "_" + color.getSerializedName();
		if (TeamUtils.createTeam(teamName, "Boogeyman", color)) {
			PlayerTeam team = TeamUtils.getTeam(teamName);
			if (team != null) {
				team.setNameTagVisibility(Team.Visibility.NEVER);
			}
		}
		return teamName;
	}

	private TeamColor getTeamColor(ServerPlayer player) {
		BoogeymanColor setting = COLOR.get();
		if (setting == BoogeymanColor.LIVES) {
			return livesManager.getColorForLives(player);
		}
		if (setting == BoogeymanColor.MAX_UNTIL_LAST_LIFE) {
			Integer lives = livesManager.getPlayerLives(player);
			Set<Integer> livesTeams = livesManager.getLivesTeams().keySet();
			if ((lives != null && lives <= 1) || livesTeams.isEmpty()) {
				return livesManager.getColorForLives(lives);
			}
			return livesManager.getColorForLives(Collections.max(livesTeams));
		}
		return LivesManager.parseColor(setting.name().toLowerCase(Locale.ROOT));
	}
	//~}

	public void deleteUnusedBoogeymanTeams() {
		Collection<PlayerTeam> allTeams = TeamUtils.getAllTeams();
		if (allTeams == null) return;
		for (PlayerTeam team : new ArrayList<>(allTeams)) {
			if (isBoogeymanTeam(team.getName()) && team.getPlayers().isEmpty()) {
				TeamUtils.deleteTeam(team.getName());
			}
		}
	}

	public static boolean isBoogeymanTeam(String teamName) {
		return teamName != null && teamName.startsWith(TEAM_NAME);
	}

	public void createScoreboardsIfNecessary() {
		ScoreboardUtils.createObjective(SCOREBOARD_NAME);
		ScoreboardUtils.createObjective(HEARTBEAT_SCOREBOARD_NAME);
	}

	public void resetScoreboard() {
		ScoreboardUtils.removeObjective(SCOREBOARD_NAME);
		createScoreboardsIfNecessary();
	}

	public void onPlayerJoin(ServerPlayer player) {
		PlayerReference ref = PlayerReference.of(player);
		if (isBoogeyman(player) && !player.isSpectator()) {
			// To hide them before their profile is finished loading
			hiddenGameModes.put(player.getUUID(), player.gameMode.getGameModeForPlayer());
			player.setGameMode(GameType.SPECTATOR);
			PlayerUtils.updatePlayerLists();
		}
		TaskScheduler.scheduleTask(1, () -> checkBoogeymanStatus(ref.get(), false));
	}

	public void onPlayerDisconnect(ServerPlayer player) {
		disguised.remove(player.getUUID());
		hiddenGameModes.remove(player.getUUID());
		lastHeartbeats.remove(player.getUUID());
		sentHeartbeatIcons.remove(player.getUUID());
	}

	public EventResult onPlayerPreDeath(ServerPlayer player, DamageSource source) {
		if (!isBoogeyman(player)) return EventResult.PASS;
		if (isStoredAlive(player.getUUID())) {
			setStoredStatus(player.getUUID(), SCOREBOARD_STATUS_KILLED);
			announceLeave(player);
			onBoogeymanDeath(player, source);
		}
		// The death is cancelled, so the player would otherwise stay at 0 health
		player.setHealth(player.getMaxHealth());
		player.clearFire();
		player.removeAllEffects();
		if (!isStoredDead(player.getUUID())) setStoredStatus(player.getUUID(), SCOREBOARD_STATUS_DEAD);
		checkBoogeymanGameMode(player);
		return EventResult.DENY;
	}

	private void onBoogeymanDeath(ServerPlayer boogey, DamageSource source) {
		if (boogey.getKillCredit() instanceof ServerPlayer killer && killer != boogey) {
			//? if <= 1.21.2 {
			/*killer.awardKillScore(boogey, 1, source);
			*///?} else {
			killer.awardKillScore(boogey, source);
			//?}
			SessionTranscript.onPlayerKilledByPlayer(boogey, killer);
		}
		if (livesManager.hasAssignedLives(boogey) && livesManager.canChangeLivesNoExclusions(boogey)) {
			livesManager.addToLivesNoUpdate(boogey, -1);
			livesManager.onPlayerLivesChanged(boogey);
		}
	}

	public void onLivesChanged(ServerPlayer player) {
		if (isOutOfLives(player) && !isDeadBoogeyman(player)) {
			despawnBoogeyman(player.getUUID());
		}
	}

	public void onSessionStart() {
		//? if <= 1.20.2 {
		/*for (Score entry : ScoreboardUtils.getScores(SCOREBOARD_NAME)) {
			if (entry.getScore() == SCOREBOARD_STATUS_KILLED) {
				ScoreboardUtils.setScore(entry.getOwner(), SCOREBOARD_NAME, SCOREBOARD_STATUS_DEAD);
			}
		*///?} else {
		for (PlayerScoreEntry entry : ScoreboardUtils.getScores(SCOREBOARD_NAME)) {
			if (entry.value() == SCOREBOARD_STATUS_KILLED) {
				ScoreboardUtils.setScore(entry.owner(), SCOREBOARD_NAME, SCOREBOARD_STATUS_DEAD);
			}
		//?}
		}
	}

	public void onSessionEnd() {
		//? if <= 1.20.2 {
        /*for (Score entry : ScoreboardUtils.getScores(SCOREBOARD_NAME)) {
            String uuid = entry.getOwner();
            int score = entry.getScore();
        *///?} else {
		for (PlayerScoreEntry entry : ScoreboardUtils.getScores(SCOREBOARD_NAME)) {
			String uuid = entry.owner();
			int score = entry.value();
			//?}
			if (score == SCOREBOARD_STATUS_ALIVE) {
				ScoreboardUtils.setScore(uuid, SCOREBOARD_NAME, SCOREBOARD_STATUS_DEAD);
				try {
					UUID uuidReal = UUID.fromString(uuid);
					ServerPlayer player = PlayerUtils.getPlayer(uuidReal);
					if (player != null && isBoogeyman(player)) {
						checkBoogeymanGameMode(player);
						announceLeave(player);
					}
				} catch (Exception ignored) {}
			}
		}
	}

	public void switchOutOfSeason() {
		for (UUID uuid : new ArrayList<>(disguised)) {
			ServerPlayer player = PlayerUtils.getPlayer(uuid);
			if (player != null) removeDisguise(player);
		}
		disguised.clear();
		hiddenGameModes.clear();
		lastHeartbeats.clear();
		for (Map.Entry<UUID, Boolean> entry : sentHeartbeatIcons.entrySet()) {
			ServerPlayer player = PlayerUtils.getPlayer(entry.getKey());
			if (player != null && entry.getValue()) SimplePackets.BOOGEYMAN_HEARTBEAT.sendToClient(false, player);
		}
		sentHeartbeatIcons.clear();
		resetScoreboard();
		BoogeymanAnonymizer.update(List.of(), getBoogeymanUsername());
	}

	public void tick() {
		if (server.getTickCount() % 20 == 0) {
			PlayerUtils.getAllPlayers().forEach(this::syncHeartbeatIcon);
		}
		if (!isEnabled()) return;

		if (HEARTBEAT.get()) {
			tickHeartbeats();
		}
		if (server.getTickCount() % 20 == 0) {
			showSpawnHints();
		}
	}

	public boolean hasHeartbeatOn(UUID uuid) {
		Integer off = ScoreboardUtils.getScore(uuid.toString(), HEARTBEAT_SCOREBOARD_NAME);
		return off == null || off == 0;
	}

	public boolean toggleHeartbeat(ServerPlayer player) {
		boolean isOn = !hasHeartbeatOn(player.getUUID());
		if (isOn) {
			ScoreboardUtils.resetScore(player.getUUID().toString(), HEARTBEAT_SCOREBOARD_NAME);
		}
		else {
			ScoreboardUtils.setScore(player.getUUID().toString(), HEARTBEAT_SCOREBOARD_NAME, 1);
		}
		syncHeartbeatIcon(player);
		return isOn;
	}

	private void syncHeartbeatIcon(ServerPlayer player) {
		boolean show = isEnabled() && HEARTBEAT.get() && isBoogeyman(player) && hasHeartbeatOn(player.getUUID());
		Boolean sent = sentHeartbeatIcons.put(player.getUUID(), show);
		if (sent == null ? show : sent != show) {
			SimplePackets.BOOGEYMAN_HEARTBEAT.sendToClient(show, player);
		}
	}

	private void showSpawnHints() {
		Component hint = getSpawnHint();
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			if (!isSpectatingBoogeyman(player)) continue;
			if (isOutOfLives(player)) {
				((IPlayer) player).ls$message(ModifiableText.FINALLIFE_BOOGEYMAN_SPAWN_NO_LIVES.get(), true);
			}
			else if (hint != null && !isStoredKilled(player.getUUID())) {
				((IPlayer) player).ls$message(hint, true);
			}
		}
	}

	@Nullable
	private Component getSpawnHint() {
		if (!currentSession.statusStarted()) {
			return ModifiableText.FINALLIFE_BOOGEYMAN_SPAWN_WAITING.get();
		}
		Time remaining = getSpawnTime().diff(currentSession.getPassedTime());
		if (remaining.getMicros() > 0) {
			return ModifiableText.FINALLIFE_BOOGEYMAN_SPAWN_COUNTDOWN.get(remaining.format());
		}

		return ModifiableText.FINALLIFE_BOOGEYMAN_SPAWN_HINT.get(Component.keybind("key.lifeseries.triggerability"));
	}

	private Time getSpawnTime() {
		return Time.minutes(SPAWN_MINUTE.get());
	}

	private boolean isSpectatingBoogeyman(ServerPlayer player) {
		return isDeadBoogeyman(player) && player.isSpectator() && disguised.contains(player.getUUID()) && !InBetweenManager.isInInBetween(player);
	}

	private boolean isWaitingToSpawn(ServerPlayer player) {
		return isSpectatingBoogeyman(player) && !isStoredKilled(player.getUUID()) && !isOutOfLives(player);
	}

	private boolean canSpawnThemselves(ServerPlayer player) {
		return currentSession.statusStarted() && currentSession.getPassedTime().isLargerThan(getSpawnTime()) && isWaitingToSpawn(player);
	}

	public static boolean onTriggerKey(ServerPlayer player) {
		if (!(currentSeason instanceof FinalLife finalLife)) return false;
		FinalLifeBoogeymanManager bm = finalLife.finalLifeBoogeymanManager;
		if (!bm.canSpawnThemselves(player)) return false;
		((IPlayer) player).ls$message(Component.empty(), true);
		bm.spawnBoogeyman(player.getUUID());
		return true;
	}

	private void tickHeartbeats() {
		List<ServerPlayer> activeBoogeymen = PlayerUtils.getAllPlayers();
		activeBoogeymen.removeIf(player -> !isBoogeyman(player) || !canHeartbeat(player) || !hasHeartbeatOn(player.getUUID()));
		if (activeBoogeymen.isEmpty()) return;

		int now = server.getTickCount();
		double range = HEARTBEAT_RANGE.get();
		for (ServerPlayer player : PlayerUtils.getAllFunctioningPlayers()) {
			if (isBoogeyman(player) || !canHeartbeat(player)) continue;
			double distance = Double.MAX_VALUE;
			for (ServerPlayer boogeyman : activeBoogeymen) {
				if (boogeyman.level() == player.level()) {
					distance = Math.min(distance, boogeyman.distanceTo(player));
				}
			}
			if (distance >= range) continue;

			float closePercentage = (float) Math.min(1, (range - distance) / (range - Math.min(range, HEARTBEAT_MAX_DISTANCE)));
			Integer lastHeartbeat = lastHeartbeats.get(player.getUUID());
			if (lastHeartbeat != null && now - lastHeartbeat < Mth.lerp(closePercentage, HEARTBEAT_DELAY_FAR, HEARTBEAT_DELAY_CLOSE)) continue;
			lastHeartbeats.put(player.getUUID(), now);
			float volume = Mth.lerp(closePercentage, HEARTBEAT_VOLUME_FAR, HEARTBEAT_VOLUME_CLOSE);
			ModifiableSound.FINALLIFE_BOOGEYMAN_HEARTBEAT.playWithSource(List.of(player), player, SoundSource.PLAYERS, volume, 1);
		}
	}

	private static boolean canHeartbeat(ServerPlayer player) {
		return player.isAlive() && !player.isSpectator();
	}

	public static void disguiseBeforeJoin(ServerPlayer player) {
		if (!(currentSeason instanceof FinalLife finalLife)) return;
		FinalLifeBoogeymanManager bm = finalLife.finalLifeBoogeymanManager;
		if (!bm.isBoogeyman(player)) return;
		ProfileManager.renameBeforeJoin(player, bm.getBoogeymanUsername());
		BoogeymanAnonymizer.setHidden(player, true);
	}

	public static boolean overwriteConnectionMessage(ServerPlayer player, boolean joined) {
		if (player == null) return false;
		if (!(currentSeason instanceof FinalLife finalLife)) return false;
		FinalLifeBoogeymanManager bm = finalLife.finalLifeBoogeymanManager;
		if (!bm.isBoogeyman(player)) return false;
		if (bm.isStoredAlive(player.getUUID())) {
			if (joined) {
				bm.announceJoin();
			}
			else {
				bm.announceLeave(player);
			}
		}
		return true;
	}

	public static boolean canMessage(CommandSourceStack source, Collection<ServerPlayer> targets) {
		if (!(currentSeason instanceof FinalLife finalLife)) return true;
		ServerPlayer sender = source.getPlayer();
		if (sender == null || PermissionManager.isAdmin(sender)) return true;
		for (ServerPlayer target : targets) {
			if (target != sender && (finalLife.finalLifeBoogeymanManager.isBoogeyman(target) || SummonAbility.isAwaitingSummon(target))) return false;
		}
		return true;
	}

	public void saveBoogeymenList() {
		List<String> newValue = boogeymen.stream().map(UUID::toString).collect(Collectors.toList());
		LifeSeriesNetworkHandlerServer.updatedConfigThisTickFromCommand = true;
		BOOGEYMAN_LIST.value().set(newValue);
	}

	public boolean anyBoogeymen() {
		return !boogeymen.isEmpty();
	}

	public boolean isBoogeyman(UUID uuid) {
		return uuid != null && isEnabled() && boogeymen.contains(uuid);
	}

	public boolean isBoogeyman(ServerPlayer player) {
		return player != null && isBoogeyman(player.getUUID());
	}

	public static boolean isFinalLifeBoogeyman(ServerPlayer player) {
		return currentSeason instanceof FinalLife finalLife && finalLife.finalLifeBoogeymanManager.isBoogeyman(player);
	}

	public static boolean hasUnbreakableItems(ServerPlayer player) {
		return isFinalLifeBoogeyman(player) && ((FinalLife) currentSeason).finalLifeBoogeymanManager.UNBREAKABLE_ITEMS.get();
	}

	public boolean isDeadBoogeyman(ServerPlayer player) {
		return player != null && isDeadBoogeyman(player.getUUID());
	}

	public List<UUID> getBoogeymen() {
		return boogeymen;
	}

	public boolean addBoogeyman(UUID uuid) {
		if (uuid == null || boogeymen.contains(uuid)) return false;
		boogeymen.add(uuid);
		saveBoogeymenList();
		checkBoogeymanStatus(PlayerUtils.getPlayer(uuid), true);
		updateAnonymizer();
		return true;
	}

	public boolean removeBoogeyman(UUID uuid) {
		if (uuid == null || !boogeymen.contains(uuid)) return false;
		boogeymen.remove(uuid);
		saveBoogeymenList();
		checkBoogeymanStatus(PlayerUtils.getPlayer(uuid), true);
		updateAnonymizer();
		return true;
	}

	public void clearBoogeymen() {
		List<UUID> oldBoogeymen = new ArrayList<>(boogeymen);
		boogeymen.clear();
		saveBoogeymenList();
		for (UUID uuid : oldBoogeymen) {
			checkBoogeymanStatus(PlayerUtils.getPlayer(uuid), true);
		}
		updateAnonymizer();
	}

	public boolean isDeadBoogeyman(UUID uuid) {
		return isBoogeyman(uuid) && isStoredDead(uuid);
	}

	public void spawnBoogeyman(UUID uuid) {
		setStoredStatus(uuid, SCOREBOARD_STATUS_ALIVE);
		ServerPlayer player = PlayerUtils.getPlayer(uuid);
		if (player == null || !isBoogeyman(player)) return;
		checkBoogeymanGameMode(player);
		LevelUtils.summonHarmlessLightning(player);
		announceJoin();
	}

	public void despawnBoogeyman(UUID uuid) {
		boolean wasAlive = isStoredAlive(uuid);
		setStoredStatus(uuid, SCOREBOARD_STATUS_DEAD);
		ServerPlayer player = PlayerUtils.getPlayer(uuid);
		if (player == null) return;
		hiddenGameModes.remove(uuid);
		checkBoogeymanGameMode(player);
		if (wasAlive) announceLeave(player);
	}

	public void reloadDisguises() {
		if (!isEnabled()) return;
		LifeSkinsManager.reloadCache();
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			if (isBoogeyman(player) && disguised.contains(player.getUUID())) {
				applyDisguise(player);
			}
		}
		updateAnonymizer();
	}

	public void checkBoogeymanStatus(ServerPlayer player, boolean announce) {
		if (player == null || player.hasDisconnected()) return;
		boolean wasDead = !isStoredAlive(player.getUUID()) && hasStoredStatus(player.getUUID());
		updateStoredStatus(player);
		updateDisguise(player, announce, wasDead);
	}

	private void updateStoredStatus(ServerPlayer player) {
		if (!isEnabled()) return;
		UUID uuid = player.getUUID();
		boolean wasBoogeyman = hasStoredStatus(uuid);
		boolean wasDead = isStoredDead(uuid);
		boolean isBoogeyman = isBoogeyman(uuid);

		if (isBoogeyman && !wasBoogeyman) {
			setStoredStatus(uuid, SCOREBOARD_STATUS_DEAD);
			onBecameBoogeyman(player);
		}
		else if (!isBoogeyman && wasBoogeyman) {
			clearStoredStatus(uuid);
			onStoppedBeingBoogeyman(player, wasDead);
		}
	}

	private void checkBoogeymanGameMode(ServerPlayer player) {
		UUID uuid = player.getUUID();
		GameType hiddenGameMode = hiddenGameModes.remove(uuid);
		if (isOutOfLives(player)) {
			setStoredStatus(uuid, SCOREBOARD_STATUS_DEAD);
		}
		if (InBetweenManager.isInInBetween(player)) {
			InBetweenManager.exitInBetween(player, null);
		}
		if (isDeadBoogeyman(player)) {
			if (!player.isSpectator()) {
				player.setGameMode(GameType.SPECTATOR);
			}
			return;
		}
		if (player.isSpectator()) {
			if (hiddenGameMode != null && hiddenGameMode != GameType.SPECTATOR) {
				player.setGameMode(hiddenGameMode);
			}
			else {
				Integer safeY = findSafeY(player.level(), player.blockPosition());
				if (safeY != null) {
					player.teleportTo(player.getX(), safeY, player.getZ());
				}
				player.setGameMode(GameType.SURVIVAL);
			}
		}
	}

	@Nullable
	private static Integer findSafeY(Level level, BlockPos start) {
		BlockPos.MutableBlockPos pos = start.mutable();
		int minY = level.getMinY();
		int maxY = minY + level.getHeight();
		int startY = start.getY();
		// First look +-SAFE_SPAWN_RANGE blocks
		for (int offset = 0; offset <= SAFE_SPAWN_RANGE; offset++) {
			if (isSafeY(level, pos, startY - offset, minY, maxY)) return startY - offset;
			if (isSafeY(level, pos, startY + offset, minY, maxY)) return startY + offset;
		}
		// If that fails, look all the way up
		for (int y = startY + SAFE_SPAWN_RANGE + 1; y < maxY; y++) {
			if (isSafeY(level, pos, y, minY, maxY)) return y;
		}
		// If that fails, look all the way down
		for (int y = startY - SAFE_SPAWN_RANGE - 1; y > minY; y--) {
			if (isSafeY(level, pos, y, minY, maxY)) return y;
		}
		return null;
	}

	private static boolean isSafeY(Level level, BlockPos.MutableBlockPos pos, int y, int minY, int maxY) {
		if (y <= minY || y >= maxY) return false;
		pos.setY(y);
		return LevelUtils.isSafeSpot(level, pos);
	}

	private boolean isOutOfLives(ServerPlayer player) {
		return livesManager.hasAssignedLives(player) && livesManager.isDead(player);
	}

	private void restoreNormalGameMode(ServerPlayer player) {
		GameType hiddenGameMode = hiddenGameModes.remove(player.getUUID());
		if (!player.isSpectator()) return;
		if (WatcherManager.isWatcher(player)) return;
		if (livesManager.hasAssignedLives(player) && !livesManager.isAlive(player)) return;
		if (hiddenGameMode != null && hiddenGameMode != GameType.SPECTATOR) {
			player.setGameMode(hiddenGameMode);
		}
		else {
			PlayerUtils.safelyPutIntoSurvival(player);
		}
	}

	private void updateDisguise(ServerPlayer player, boolean announce, boolean wasDead) {
		boolean shouldBeDisguised = isBoogeyman(player);
		boolean isDisguised = disguised.contains(player.getUUID());
		if (shouldBeDisguised && !isDisguised) {
			applyDisguise(player);
			if (announce && !isDeadBoogeyman(player)) announceJoin();
		}
		else if (!shouldBeDisguised && isDisguised) {
			removeDisguise(player);
			if (announce && !wasDead) announceLeave(player);
		}
		else if (shouldBeDisguised) {
			checkBoogeymanGameMode(player);
		}
	}

	private void onBecameBoogeyman(ServerPlayer player) {
		((IPlayer)player).ls$message(ModifiableText.FINALLIFE_BOOGEYMAN_NOTICE_ADDED.get());
	}

	private void onStoppedBeingBoogeyman(ServerPlayer player, boolean wasDead) {
		((IPlayer)player).ls$message(ModifiableText.FINALLIFE_BOOGEYMAN_NOTICE_REMOVED.get());
		restoreNormalGameMode(player);
	}

	private Integer getStoredStatus(UUID uuid) {
		return ScoreboardUtils.getScore(uuid.toString(), SCOREBOARD_NAME);
	}

	private boolean hasStoredStatus(UUID uuid) {
		Integer status = getStoredStatus(uuid);
		return status != null && (status == SCOREBOARD_STATUS_ALIVE || status == SCOREBOARD_STATUS_DEAD || status == SCOREBOARD_STATUS_KILLED);
	}

	private boolean isStoredAlive(UUID uuid) {
		Integer status = getStoredStatus(uuid);
		return status != null && status == SCOREBOARD_STATUS_ALIVE;
	}

	private boolean isStoredDead(UUID uuid) {
		Integer status = getStoredStatus(uuid);
		return status != null && (status == SCOREBOARD_STATUS_DEAD || status == SCOREBOARD_STATUS_KILLED);
	}

	private boolean isStoredKilled(UUID uuid) {
		Integer status = getStoredStatus(uuid);
		return status != null && status == SCOREBOARD_STATUS_KILLED;
	}

	private void setStoredStatus(UUID uuid, int status) {
		ScoreboardUtils.setScore(uuid.toString(), SCOREBOARD_NAME, status);
	}

	private void clearStoredStatus(UUID uuid) {
		ScoreboardUtils.resetScore(uuid.toString(), SCOREBOARD_NAME);
	}

	private void applyDisguise(ServerPlayer player) {
		disguised.add(player.getUUID());
		var matchUser = ProfileManager.ProfileChange.set(getBoogeymanUsername());
		ProfileManager.modifyProfile(player, matchUser, matchUser, () -> BoogeymanAnonymizer.setHidden(player, true))
				.thenRun(() -> afterProfileChange(player));
	}

	private void removeDisguise(ServerPlayer player) {
		disguised.remove(player.getUUID());
		ProfileManager.modifyProfile(player, ProfileManager.ProfileChange.original(), ProfileManager.ProfileChange.original(), () -> BoogeymanAnonymizer.setHidden(player, false))
				.thenRun(() -> afterProfileChange(player));
	}

	private void afterProfileChange(ServerPlayer player) {
		if (player.hasDisconnected()) return;
		if (isBoogeyman(player)) {
			checkBoogeymanGameMode(player);
		}
		else {
			restoreNormalGameMode(player);
		}
		currentSeason.reloadPlayerTeam(player);
		Events.updatePlayerListsNextTick = true;
	}

	@NotNull
	public String getBoogeymanUsername() {
		String username = ModifiableText.FINALLIFE_BOOGEYMAN_USERNAME.getString().replaceAll("[^A-Za-z0-9_]", "");
		if (username.length() > PlayerUtils.MAX_USERNAME_LENGTH) {
			username = username.substring(0, PlayerUtils.MAX_USERNAME_LENGTH);
		}
		if (username.isEmpty()) {
			username = DEFAULT_USERNAME;
		}
		return username;
	}

	private void announceJoin() {
		PlayerUtils.broadcastMessage(ModifiableText.FINALLIFE_BOOGEYMAN_MESSAGE_JOIN.get(Component.literal(getBoogeymanUsername())));
		ModifiableSound.FINALLIFE_BOOGEYMAN_JOIN.broadcast();
	}

	private void announceLeave(ServerPlayer player) {
		PlayerUtils.broadcastMessage(ModifiableText.FINALLIFE_BOOGEYMAN_MESSAGE_LEAVE.get(Component.literal(getBoogeymanUsername())));
		LevelUtils.summonHarmlessLightning(player);
	}

	public static String getRealName(UUID uuid) {
		String originalName = ProfileManager.getOriginalName(uuid);
		if (originalName != null && !originalName.isEmpty()) return originalName;
		return PlayerUtils.getNameFromUUIDOrRaw(uuid);
	}

	public UUID resolvePlayer(String nameOrUUID) {
		if (nameOrUUID == null || nameOrUUID.isEmpty()) return null;
		try {
			return UUID.fromString(nameOrUUID);
		}catch(Exception ignored) {}

		for (UUID uuid : boogeymen) {
			if (getRealName(uuid).equalsIgnoreCase(nameOrUUID)) return uuid;
		}
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			if (getRealName(player.getUUID()).equalsIgnoreCase(nameOrUUID)) return player.getUUID();
		}

		UUID uuid = PlayerUtils.getUUIDFromName(nameOrUUID);
		if (uuid == null) return null;
		if (PlayerUtils.getPlayer(uuid) != null) return null;
		return uuid;
	}

	public List<String> getAddSuggestions() {
		List<String> result = new ArrayList<>();
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			if (boogeymen.contains(player.getUUID())) continue;
			result.add(getRealName(player.getUUID()));
		}
		return result;
	}

	public List<String> getRemoveSuggestions() {
		List<String> result = new ArrayList<>();
		for (UUID uuid : boogeymen) {
			result.add(getRealName(uuid));
		}
		return result;
	}

	public List<String> getSpawnSuggestions(boolean spawn) {
		List<String> result = new ArrayList<>();
		for (UUID uuid : boogeymen) {
			if (isStoredDead(uuid) == spawn) result.add(getRealName(uuid));
		}
		return result;
	}

	/*
		Boogeyman Skin
	 */
	private static final String FINAL_LIFE_CONFIG = "config/lifeseries/finallife";
	private static final String FINAL_LIFE_BOOGEY_FILE = "boogeyman.png";
	private static final String FINAL_LIFE_BOOGEY_FILE_SLIM = "boogeyman_slim.png";
	public void copyBoogeymanSkin(ResourceHandler handler) {
		File finalLifeConfig = new File(FINAL_LIFE_CONFIG);
		try {
			Files.createDirectories(finalLifeConfig.toPath());
		}catch(Exception e) {
			e.printStackTrace();
		}
		File boogeyFileSlim = finalLifeConfig.toPath().resolve(FINAL_LIFE_BOOGEY_FILE_SLIM).toFile();
		File boogeyFile = finalLifeConfig.toPath().resolve(FINAL_LIFE_BOOGEY_FILE).toFile();
		if (!boogeyFile.exists() && !boogeyFileSlim.exists()) {
			handler.copyBundledSingleFile("/files/finallife/boogeyman.png", boogeyFile.toPath());
		}
	}

	@Nullable
	public File getBoogeymanSkin() {
		File fileSlim = new File(FINAL_LIFE_CONFIG).toPath().resolve(FINAL_LIFE_BOOGEY_FILE_SLIM).toFile();
		if (fileSlim != null && fileSlim.exists() && fileSlim.isFile()) {
			return fileSlim;
		}
		File file = new File(FINAL_LIFE_CONFIG).toPath().resolve(FINAL_LIFE_BOOGEY_FILE).toFile();
		if (file != null && file.exists() && file.isFile()) {
			return file;
		}
		return null;
	}

	public void onGatherSkinData() {
		if (!isEnabled()) return;
		String boogeymanUsername = getBoogeymanUsername();
		File skinFile = getBoogeymanSkin();
		if (skinFile == null) return;
		String skinName = skinFile.getName();
		if (!skinName.toLowerCase(Locale.ROOT).endsWith(".png")) return;
		LifeSkinsManager.upgradeSkinIfNeeded(boogeymanUsername, skinFile, false);
		int dotIndex = skinName.lastIndexOf('.');
		if (dotIndex > 0) {
			skinName = skinName.substring(0, dotIndex);
		}
		Map<String, Triple<Boolean, File, Integer>> skins = new HashMap<>();
		boolean isSlim = skinName.endsWith("_slim");
		skins.put(TEAM_NAME, Triple.of(isSlim, skinFile, null));
		LifeSkinsManager.getCache().put(boogeymanUsername, skins);
	}
}
