package net.mat0u5.lifeseries.seasons.season;

import com.mojang.datafixers.util.Pair;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.command.manager.CustomCommand;
import net.mat0u5.lifeseries.config.SeasonConfig;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSoundManager;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.config.modifiable.ModifiableTextManager;
import net.mat0u5.lifeseries.entity.snail.Snail;
import net.mat0u5.lifeseries.entity.triviabot.TriviaBot;
import net.mat0u5.lifeseries.events.Events;
import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.EffectRegistry;
import net.mat0u5.lifeseries.seasons.blacklist.Blacklist;
import net.mat0u5.lifeseries.seasons.boogeyman.BoogeymanManager;
import net.mat0u5.lifeseries.seasons.boogeyman.advanceddeaths.AdvancedDeathsManager;
import net.mat0u5.lifeseries.seasons.season.doublelife.DoubleLife;
import net.mat0u5.lifeseries.seasons.season.limitedlife.LimitedLife;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.Superpowers;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.SuperpowersWildcard;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.superpower.CreakingPower;
import net.mat0u5.lifeseries.seasons.secretsociety.SecretSociety;
import net.mat0u5.lifeseries.seasons.session.Session;
import net.mat0u5.lifeseries.seasons.session.SessionAction;
import net.mat0u5.lifeseries.seasons.session.SessionStatus;
import net.mat0u5.lifeseries.seasons.session.SessionTranscript;
import net.mat0u5.lifeseries.seasons.subin.SubInManager;
import net.mat0u5.lifeseries.seasons.util.LivesManager;
import net.mat0u5.lifeseries.seasons.util.WatcherManager;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.LifeSkinsManager;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.lifeseries.utils.world.DatapackIntegration;
import net.mat0u5.matlib.command.Command;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.events.EventResult;
import net.mat0u5.matlib.events.server.ServerEntityEvents;
import net.mat0u5.matlib.events.server.ServerPlayerEvents;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.mat0u5.matlib.utils.other.Time;
import net.mat0u5.matlib.utils.player.PermissionManager;
import net.mat0u5.matlib.utils.player.PlayerReference;
import net.mat0u5.matlib.utils.player.ScoreboardUtils;
import net.mat0u5.matlib.utils.player.TeamUtils;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.BorderStatus;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.*;

import static net.mat0u5.lifeseries.LifeSeries.*;
import static net.mat0u5.lifeseries.seasons.util.WatcherManager.isWatcher;
import static net.mat0u5.matlib.MatLib.server;

//? if <= 1.20
//import net.minecraft.world.scores.Scoreboard;
//? if > 1.20
import net.minecraft.world.scores.DisplaySlot;
//? if <= 26.1 {
/*import net.minecraft.ChatFormatting;
 *///?} else {
import net.minecraft.world.scores.TeamColor;
//?}

public abstract class Season {
    public static final String RESOURCEPACK_MAIN_URL = "https://github.com/Mat0u5/LifeSeries-Resources/releases/download/release-main-8bd2aff02339acae9820c5f1ae957d7251fb79d0/main.zip";
    public static final String RESOURCEPACK_MAIN_SHA = "7bb7149103c54c6b37f2238ea9bf00da1a604e52";
    public static final String RESOURCEPACK_SECRETLIFE_URL = "https://github.com/Mat0u5/LifeSeries-Resources/releases/download/release-secretlife-fc0fa2a3efe2aefdba5a3c0deda61039fc43a008/secretlife.zip";
    public static final String RESOURCEPACK_SECRETLIFE_SHA = "1befd668fa775f2b8715b348172e1ba776e57294";
    public static final String RESOURCEPACK_MINIMAL_ARMOR_URL = "https://github.com/Mat0u5/LifeSeries-Resources/releases/download/release-minimal_armor-4482ed6b3e98f03de1ba85293a3da59ad0000598/minimal_armor.zip";
    public static final String RESOURCEPACK_MINIMAL_ARMOR_SHA = "b86e10747eddb090a913f76053d960bfa66fc548";
    public static final String RESOURCEPACK_COMBINED_URL = "https://github.com/Mat0u5/LifeSeries-Resources/releases/download/release-combined-4482ed6b3e98f03de1ba85293a3da59ad0000598/combined.zip";
    public static final String RESOURCEPACK_COMBINED_SHA = "d3bcbcb22d439882de7a2d8ee0a690b84535de00";

    public final ConfigRef<Integer> GIVELIFE_MAX_LIVES = ConfigRef.of(() -> LifeSeries.seasonConfig.GIVELIFE_LIVES_MAX);
    public final ConfigRef<Boolean> TAB_LIST_SHOW_DEAD_PLAYERS = ConfigRef.of(() -> LifeSeries.seasonConfig.TAB_LIST_SHOW_DEAD_PLAYERS);
    public final ConfigRef<Boolean> TAB_LIST_SHOW_LIVES = ConfigRef.of(() -> LifeSeries.seasonConfig.TAB_LIST_SHOW_LIVES);
    public static final ConfigRef<Boolean> TAB_LIST_SHOW_EXACT_LIVES = ConfigRef.of(() -> LifeSeries.seasonConfig.TAB_LIST_SHOW_EXACT_LIVES);
    public static final ConfigRef<Boolean> SHOW_HEALTH_BELOW_NAME = ConfigRef.of(() -> LifeSeries.seasonConfig.SHOW_HEALTH_BELOW_NAME);
    public final ConfigRef<Boolean> MUTE_DEAD_PLAYERS = ConfigRef.of(() -> LifeSeries.seasonConfig.MUTE_DEAD_PLAYERS);
    public final ConfigRef<Boolean> MUTE_WATCHERS = ConfigRef.of(() -> LifeSeries.seasonConfig.WATCHERS_MUTED);
    public final ConfigRef<Boolean> MUTED_CHAT = ConfigRef.of(() -> LifeSeries.seasonConfig.MUTED_CHAT);
    public final ConfigRef<Boolean> MUTED_CHAT_ADMIN = ConfigRef.of(() -> LifeSeries.seasonConfig.MUTED_CHAT_ADMIN);
    public final ConfigRef<Boolean> ALLOW_SELF_DEFENSE = ConfigRef.of(() -> LifeSeries.seasonConfig.ALLOW_SELF_DEFENSE);
    public static final ConfigRef<Boolean> GIVELIFE_CAN_REVIVE = ConfigRef.of(() -> LifeSeries.seasonConfig.GIVELIFE_CAN_REVIVE);
    public final ConfigRef<Boolean> SHOW_LOGIN_COMMAND_INFO = ConfigRef.of(() -> LifeSeries.seasonConfig.SHOW_LOGIN_COMMAND_INFO);
    public final ConfigRef<Boolean> HIDE_UNJUSTIFIED_KILL_MESSAGES = ConfigRef.of(() -> LifeSeries.seasonConfig.HIDE_UNJUSTIFIED_KILL_MESSAGES);
    public static boolean reloadPlayerTeams = false;
    private static final ConfigRef<Boolean> BROADCAST_LIFE_GAIN = ConfigRef.of(() -> LifeSeries.seasonConfig.BROADCAST_LIFE_GAIN);
    public final ConfigRef<Boolean> LOCATOR_BAR = ConfigRef.of(() -> LifeSeries.seasonConfig.LOCATOR_BAR);
    private final ConfigRef<Double> ADDITIONAL_WITHER_SKULL_RATE = ConfigRef.of(() -> LifeSeries.seasonConfig.ADDITIONAL_WITHER_SKULL_RATE);
    public static final ConfigRef<Boolean> DISABLE_HELMET_RENDERING = ConfigRef.of(() -> LifeSeries.seasonConfig.DISABLE_HELMET_RENDERING); //Synced value
    public static Random rnd = new Random();
    public static Vec3 skyColor = null;
    public static boolean skyColorSetMode = false;
    public static Vec3 fogColor = null;
    public static boolean fogColorSetMode = false;
    public static Vec3 cloudColor = null;
    public static boolean cloudColorSetMode = false;
    public final ConfigRef<Boolean> TEAMS_SYSTEM_DISABLED = ConfigRef.of(() -> LifeSeries.seasonConfig.TEAMS_SYSTEM_DISABLED);
    public static final ConfigRef<Boolean> ONLY_LOSE_DURABILITY_IN_SESSION = ConfigRef.of(() -> LifeSeries.seasonConfig.ONLY_LOSE_DURABILITY_IN_SESSION);
    public static boolean ONLY_LOSE_HUNGER_IN_SESSION = false;
    public static ConfigRef<Boolean> ONLY_ADVANCE_TIME_IN_SESSION = ConfigRef.of(() -> seasonConfig.ONLY_ADVANCE_TIME_IN_SESSION);
    public static ConfigRef<Boolean> DISABLE_MINIMAL_ARMOR_PACK = ConfigRef.of(() -> LifeSeries.seasonConfig.DISABLE_MINIMAL_ARMOR_PACK);
    public final ConfigRef<Boolean> ENABLE_START_TELEPORT = ConfigRef.of(() -> LifeSeries.seasonConfig.ENABLE_START_TELEPORT);
    public static final String SCOREBOARD_RANDOMLY_TELEPORTED = "RandomlyTeleported";

    public BoogeymanManager boogeymanManager = createBoogeymanManager();
    public SecretSociety secretSociety = createSecretSociety();
    public LivesManager livesManager = createLivesManager();

    public static void registerEvents() {
        ServerPlayerEvents.DAMAGE.register((player, source, amount) -> {
            if (LifeSeries.isClientOrDisabled()) return;
            if (WatcherManager.isWatcher(player)) return;

            if (player instanceof ServerPlayer serverPlayer) {
                currentSeason.onPlayerDamage(serverPlayer, source, amount);
            }
        });
        ServerPlayerEvents.PRE_DAMAGE.register((player, source, amount) -> {
            if (LifeSeries.isClientOrDisabled() || WatcherManager.isWatcher(player)) return EventResult.PASS;

            if (player instanceof ServerPlayer serverPlayer) {
                return currentSeason.onPrePlayerDamage(serverPlayer, source, amount);
            }
            return EventResult.PASS;
        });
        ServerEntityEvents.HEAL.register((entity, amount) -> {
            if (LifeSeries.isClientOrDisabled()) return;
            if (entity instanceof ServerPlayer player) {
                if (((IPlayer) player).ls$isWatcher()) return;
                currentSeason.onPlayerHeal(player, amount);
            }
        });
    }

    public abstract Seasons getSeason();
    public abstract SeasonConfig createConfig();

    public void onConfigFilesReset() {
    }

    public Blacklist createBlacklist() {
        return new Blacklist();
    }

    public BoogeymanManager createBoogeymanManager() {
        return new BoogeymanManager();
    }
    public SecretSociety createSecretSociety() {
        return new SecretSociety();
    }

    public LivesManager createLivesManager() {
        return new LivesManager();
    }

    public Integer getDefaultLives() {
        if (livesManager.ROLL_LIVES.get()) {
            return null;
        }
        return seasonConfig.DEFAULT_LIVES.get();
    }

    public void initialize() {
        ModifiableTextManager.initialize();
        ModifiableSoundManager.initialize();
        reload();
    }

    public void seasonSwitched(Seasons changedTo) {
        if (changedTo != getSeason()) {
            switchOutOfSeason(changedTo);
        }
    }
    public void switchOutOfSeason(Seasons changedTo) {
        AdvancedDeathsManager.resetQueuedDeaths();
        ScoreboardUtils.removeObjective(SCOREBOARD_RANDOMLY_TELEPORTED);
    }

    public void reloadStart() {
    }

    public void postReload() {
        if (server == null) return;

        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld != null && overworld.getWorldBorder().getStatus() == BorderStatus.STATIONARY) overworld.getWorldBorder().setSize(seasonConfig.WORLDBORDER_SIZE.get());
        //? if >= 1.21.9 {
        ServerLevel nether = server.getLevel(Level.NETHER);
        ServerLevel end = server.getLevel(Level.END);
        if (nether != null && nether.getWorldBorder().getStatus() == BorderStatus.STATIONARY) nether.getWorldBorder().setSize(seasonConfig.WORLDBORDER_NETHER_SIZE.get());
        if (end != null && end.getWorldBorder().getStatus() == BorderStatus.STATIONARY) end.getWorldBorder().setSize(seasonConfig.WORLDBORDER_END_SIZE.get());
        //?}
        checkIncorrectSpawn();

        checkAdvanceTime();
        if (overworld != null) {
            OtherUtils.setBooleanGameRule(overworld, GameRules.KEEP_INVENTORY, seasonConfig.KEEP_INVENTORY.get());
            OtherUtils.setBooleanGameRule(overworld, GameRules.SHOW_ADVANCEMENT_MESSAGES, seasonConfig.SHOW_ADVANCEMENTS.get());
            OtherUtils.setBooleanGameRule(overworld, GameRules.NATURAL_HEALTH_REGENERATION, getSeason() != Seasons.SECRET_LIFE);

            //? if >= 1.21.6 {
            boolean locatorBarEnabled = LOCATOR_BAR.get();
            if (!locatorBarEnabled && this instanceof DoubleLife) {
                locatorBarEnabled = DoubleLife.SOULMATE_LOCATOR_BAR.get();
            }
            if (!locatorBarEnabled && boogeymanManager.BOOGEYMAN_ENABLED.get()) {
                locatorBarEnabled = boogeymanManager.BOOGEYMAN_LOCATOR_BAR.get();
            }
            OtherUtils.setBooleanGameRule(overworld, GameRules.LOCATOR_BAR, locatorBarEnabled);
            //?}
        }

        //? if <= 1.20 {
        /*int listSlot = Scoreboard.DISPLAY_SLOT_LIST;
        int belowNameSlot = Scoreboard.DISPLAY_SLOT_BELOW_NAME;
        *///?} else {
        DisplaySlot listSlot = DisplaySlot.LIST;
        DisplaySlot belowNameSlot = DisplaySlot.BELOW_NAME;
        //?}

        Objective currentListObjective = ScoreboardUtils.getObjectiveInSlot(listSlot);
        if (TAB_LIST_SHOW_LIVES.get()) {
            ScoreboardUtils.setObjectiveInSlot(listSlot, LivesManager.SCOREBOARD_NAME);
        }
        else if (currentListObjective != null) {
            if (currentListObjective.getName().equals(LivesManager.SCOREBOARD_NAME)) {
                ScoreboardUtils.setObjectiveInSlot(listSlot, null);
            }
        }

        Objective currentBelowNameObjective = ScoreboardUtils.getObjectiveInSlot(belowNameSlot);
        if (getSeason() == Seasons.LIMITED_LIFE && LimitedLife.SHOW_TIME_BELOW_NAME.get()) {
            ScoreboardUtils.setObjectiveInSlot(belowNameSlot, LivesManager.SCOREBOARD_NAME);
        }
        else if (SHOW_HEALTH_BELOW_NAME.get()) {
            ScoreboardUtils.setObjectiveInSlot(belowNameSlot, "HP");
        }
        else if (currentBelowNameObjective != null) {
            if (currentBelowNameObjective.getName().equals("HP")) {
                ScoreboardUtils.setObjectiveInSlot(belowNameSlot, null);
            }
            if (currentBelowNameObjective.getName().equals(LivesManager.SCOREBOARD_NAME)) {
                ScoreboardUtils.setObjectiveInSlot(belowNameSlot, null);
            }
        }

        if (getSeason() != Seasons.SIMPLE_LIFE) {
            OtherUtils.executeCommand("/kill @e[type=wandering_trader,tag=SimpleLifeTrader]");
        }
    }

    public static void checkIncorrectSpawn() {
        if (server == null || LifeSeries.modDisabled()) return;
        ServerLevel overworld = server.overworld();
        WorldBorder border = overworld.getWorldBorder();

        //? if <= 1.20.3 {
        /*BlockPos oldSpawn = new BlockPos(overworld.getLevelData().getXSpawn(), overworld.getLevelData().getYSpawn(), overworld.getLevelData().getZSpawn());
        *///?} else if <= 1.21.6 {
        /*BlockPos oldSpawn = overworld.getLevelData().getSpawnPos();
        *///?} else {
        LevelData.RespawnData respawnData = overworld.getLevelData().getRespawnData();
        if (respawnData.dimension() != Level.OVERWORLD) return;
        BlockPos oldSpawn = respawnData.pos();
        //?}
        if (border.isWithinBounds(oldSpawn)) return;

        BlockPos center = BlockPos.containing(border.getCenterX(), 0, border.getCenterZ());
        overworld.getChunk(center);
        BlockPos newSpawnPos = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, center);
        //? if <= 1.21.6 {
        /*overworld.setDefaultSpawnPos(newSpawnPos, overworld.getLevelData().getSpawnAngle());
        *///?} else {
        overworld.setRespawnData(LevelData.RespawnData.of(Level.OVERWORLD, newSpawnPos, respawnData.yaw(), respawnData.pitch()));
        //?}
        LifeSeries.LOGGER.info("Moved world spawn from {} (outside border) to {}.", oldSpawn.toShortString(), newSpawnPos.toShortString());
    }

    public void reload() {
        LifeSeriesNetworkHandlerServer.reload();
        ONLY_LOSE_HUNGER_IN_SESSION = seasonConfig.ONLY_LOSE_HUNGER_IN_SESSION.get();
        boogeymanManager.onReload();
        secretSociety.onReload();
        createTeams();
        createScoreboards();
        postReload();
        reloadAllPlayerTeams();
        reloadPlayers();
        Events.updatePlayerListsNextTick = true;
        WatcherManager.reloadWatchers();
        livesManager.reload();
        currentSession.checkTickFreeze();
        DatapackIntegration.reload();
        PlayerUtils.resendCommandTrees();
        SubInManager.reload();
        LifeSkinsManager.reloadCache();
        DatapackIntegration.setSeason(getSeason());
    }

    public static void setSkyColor(Vec3 color, boolean setMode) {
        skyColor = color;
        skyColorSetMode = setMode;
        LifeSeriesNetworkHandlerServer.sendUpdatePackets();
    }

    public static void setFogColor(Vec3 color, boolean setMode) {
        fogColor = color;
        fogColorSetMode = setMode;
        LifeSeriesNetworkHandlerServer.sendUpdatePackets();
    }

    public static void setCloudColor(Vec3 color, boolean setMode) {
        cloudColor = color;
        cloudColorSetMode = setMode;
        LifeSeriesNetworkHandlerServer.sendUpdatePackets();
    }

    public String getAdminCommands() {
        List<String> allCommands = new ArrayList<>();
        for (Command command : CustomCommand.getAllCommands()) {
            if (!command.isAllowed() || !(command instanceof CustomCommand customCommand)) continue;
            for (String commandStr : customCommand.getAdminCommands()) {
                if (commandStr.isEmpty()) continue;
                allCommands.add("/"+commandStr);
            }
        }
        return String.join(", ", allCommands);
    }

    public String getNonAdminCommands() {
        List<String> allCommands = new ArrayList<>();
        for (Command command : CustomCommand.getAllCommands()) {
            if (!command.isAllowed() || !(command instanceof CustomCommand customCommand)) continue;
            for (String commandStr : customCommand.getNonAdminCommands()) {
                allCommands.add("/"+commandStr);
            }
        }
        return String.join(", ", allCommands);
    }

    public void sendSetSeasonPacket(ServerPlayer player) {
        SimplePackets.SEASON_INFO.sendToClient(List.of(currentSeason.getSeason().getId(), currentSeason.getAdminCommands(), currentSeason.getNonAdminCommands()), player);
    }

    public void reloadPlayers() {
        PlayerUtils.getAllPlayers().forEach(PlayerUtils::resetAttributesOnPlayerJoin);
    }

    public void createTeams() {
        Collection<PlayerTeam> allTeams = TeamUtils.getAllTeams();
        if (allTeams != null) {
            if (!LifeSeries.isSeason(Seasons.WILD_LIFE) || CreakingPower.allCreatedEntities.isEmpty() || !SuperpowersWildcard.anyoneHasActivatedPower(Superpowers.CREAKING)) {
                for (PlayerTeam team : allTeams) {
                    if (team.getName().startsWith("creaking_")) {
                        TeamUtils.deleteTeam(team.getName());
                    }
                }
            }
        }

        WatcherManager.createTeams();
        livesManager.createTeams();
        //~ if >= 26.2 'ChatFormatting' -> 'TeamColor' {
        TeamUtils.createTeam("zombie", "Zombie", TeamColor.GRAY);
        //~}
    }


    public void createScoreboards() {
        ScoreboardUtils.createObjective("HP", "§c❤", ObjectiveCriteria.HEALTH);
        ScoreboardUtils.createObjective(SCOREBOARD_RANDOMLY_TELEPORTED);
        WatcherManager.createScoreboards();
        livesManager.createScoreboards();
        DatapackIntegration.createScoreboards();
    }

    public void reloadAllPlayerTeams() {
        PlayerUtils.getAllPlayers().forEach(this::reloadPlayerTeam);
        PlayerUtils.getAllPlayers().forEach(Season::updateClientPlayerTeam);
        LifeSkinsManager.sendTeamNumUpdates();
    }

    public void reloadPlayerTeam(ServerPlayer player) {
        reloadPlayerTeam(player, false);
    }

    private void reloadPlayerTeam(ServerPlayer player, boolean waited) {
        if (player == null) return;
        if (isTeamsSystemDisabledFor(player)) return;

        if (!player.isAlive() && !waited) {
            PlayerReference ref = PlayerReference.of(player);
            TaskScheduler.scheduleTask(1, () -> reloadPlayerTeam(ref.get(), true));
            return;
        }

        String team = getTeamForPlayer(player);
        Team currentTeam = player.getTeam();

        if (team != null && (currentTeam == null || !currentTeam.getName().equals(team))) {
            TeamUtils.addEntityToTeam(team, player);
            playerChangedTeam(player);
        }
    }

    public boolean isTeamsSystemDisabledFor(ServerPlayer player) {
        if (TEAMS_SYSTEM_DISABLED.get()) return true;
        //? if <= 1.21.11 {
        /*if (player.getTags().contains("lifeseries_disable_teams")) return true;
        *///?} else {
        if (player.entityTags().contains("lifeseries_disable_teams")) return true;
        //?}
        return false;
    }

    public void playerChangedTeam(ServerPlayer player) {
        Events.updatePlayerListsNextTick = true;
        updateClientPlayerTeam(player);
    }

    public static void updateClientPlayerTeam(ServerPlayer player) {
        LifeSkinsManager.sendTeamNumUpdatesFrom(player);
        Team team = player.getTeam();
        if (team != null) {
            SimplePackets.TEAM_NAME.sendToClient(team.getName(), player);
            //~ if >= 26.2 'team.getColor().getName()' -> 'team.getColor().orElse(TeamColor.WHITE).getSerializedName()' {
            SimplePackets.TEAM_COLOR.sendToClient(team.getColor().orElse(TeamColor.WHITE).getSerializedName(), player);
            //~}
        }
        else {
            SimplePackets.TEAM_NAME.sendToClient("", player);
            SimplePackets.TEAM_COLOR.sendToClient("", player);
        }
    }

    public String getTeamForPlayer(ServerPlayer player) {
        if (isWatcher(player)) {
            return WatcherManager.TEAM_NAME;
        }

        return livesManager.getTeamForPlayer(player);
    }

    public boolean modifyKeepInventory(ServerPlayer player, boolean originalKeepInventory) {
        return originalKeepInventory;
    }

    public void dropItemsOnLastDeath(ServerPlayer player) {
        boolean doDrop = seasonConfig.PLAYERS_DROP_ITEMS_ON_FINAL_DEATH.get();
        boolean keepInventory = OtherUtils.getBooleanGameRule(((IPlayer) player).ls$getServerLevel(), GameRules.KEEP_INVENTORY);

        if (doDrop && keepInventory) {
            for (ItemStack item : PlayerUtils.getPlayerInventory(player)) {
                //? if <= 1.21 {
                /*player.spawnAtLocation(item);
                *///?} else
                player.spawnAtLocation(((IPlayer) player).ls$getServerLevel(), item);
            }
            player.getInventory().clearContent();
        }
    }

    public boolean isAllowedToAttack(ServerPlayer attacker, ServerPlayer victim) {
        return isAllowedToAttack(attacker, victim, ALLOW_SELF_DEFENSE.get());
    }

    public boolean isAllowedToAttack(ServerPlayer attacker, ServerPlayer victim, boolean allowSelfDefense) {
        if (((IPlayer) attacker).ls$isOnLastLife(false)) {
            return true;
        }
        if (boogeymanManager.isBoogeymanThatCanBeCured(attacker, victim)) {
            return true;
        }
        if (allowSelfDefense) {
             if (attacker.getKillCredit() == victim && isAllowedToAttack(victim, attacker, false)) {
                 return true;
             }
        }

        Team team = attacker.getTeam();
        if (team != null) {
            Integer canKillLives = livesManager.getTeamCanKill(team.getName());
            if (canKillLives != null && ((IPlayer) victim).ls$isOnAtLeastLives(canKillLives, false)) {
                return true;
            }
        }

        return false;
    }

    public void sessionEnd() {
        boogeymanManager.sessionEnd();
        secretSociety.sessionEnd();
        livesManager.assignedLives = false;
        livesManager.assignedLivesFinished = false;
    }

    public boolean sessionStart() {
        boogeymanManager.resetBoogeymen();
        secretSociety.resetMembers();
        addSessionActions();
        livesManager.assignedLives = false;
        livesManager.assignedLivesFinished = false;
        return true;
    }

    public void sessionChangeStatus(SessionStatus newStatus) {
        LifeSeries.currentSeason().checkAdvanceTime();
    }

    private Time timer = Time.zero();
    public void tick(MinecraftServer server) {
        timer.tick();
        boogeymanManager.tick();
        secretSociety.tick();
        if (timer.isMultipleOf(Time.seconds(5)) || reloadPlayerTeams) {
            reloadPlayerTeams = false;
            reloadAllPlayerTeams();
        }
        if (timer.isMultipleOf(Time.seconds(1))) {
            LifeSeriesNetworkHandlerServer.sendSmallUpdatePackets();
        }
        if (timer.isMultipleOf(Time.seconds(60))) {
            LifeSeriesNetworkHandlerServer.sendUpdatePackets();
        }
    }
    public void tickSessionOn(MinecraftServer server) {}
    public void addSessionActions() {
        boogeymanManager.addSessionActions();
        secretSociety.addSessionActions();
        livesManager.addSessionActions();
        if (ENABLE_START_TELEPORT.get()) {
            currentSession.addSessionAction(new SessionAction(Time.ticks(5), ModifiableText.SESSION_ACTION_RANDOM_TP.getString()) {
                @Override
                public void trigger() {
                    distributePlayers();
                }
            });
        }
    }

    public List<ServerPlayer> getPlayersForDistribution() {
        List<ServerPlayer> players = PlayerUtils.getAllFunctioningPlayers();
        players.removeIf(Season::wasRandomlyTeleported);
        return players;
    }

    public static boolean wasRandomlyTeleported(ServerPlayer player) {
        Integer score = ScoreboardUtils.getScore(player, SCOREBOARD_RANDOMLY_TELEPORTED);
        return score != null && score > 0;
    }

    public void distributePlayers() {
        if (!ENABLE_START_TELEPORT.get()) return;
        if (server == null) return;
        List<ServerPlayer> players = getPlayersForDistribution();
        if (players.isEmpty()) return;
        ModifiableSound.SPREAD_PLAYERS_DISTRIBUTE.play(players);

        for (ServerPlayer player : PlayerUtils.getAllFunctioningPlayers()) {
            player.removeTag("tempTeleport");
        }

        for (ServerPlayer player : players) {
            player.addTag("tempTeleport");
            ScoreboardUtils.setScore(player, SCOREBOARD_RANDOMLY_TELEPORTED, 1);
            ((IPlayer) player).ls$message(ModifiableText.SPREAD_PLAYERS_TELEPORT.get());
        }
        WorldBorder border = server.overworld().getWorldBorder();
        OtherUtils.executeCommand(TextUtils.formatString("spreadplayers {} {} 0 {} false @a[tag=tempTeleport]", border.getCenterX(), border.getCenterZ(), (int)(border.getSize()/2)));
        PlayerUtils.broadcastMessageToAdmins(ModifiableText.SPREAD_PLAYERS_TELEPORT_SUCCESS.get());

        for (ServerPlayer player : PlayerUtils.getAllFunctioningPlayers()) {
            player.removeTag("tempTeleport");
        }
    }

    public void checkAdvanceTime() {
        boolean advanceTime = currentSession.statusStarted() || !ONLY_ADVANCE_TIME_IN_SESSION.get();
        OtherUtils.setBooleanGameRule(server.overworld(), GameRules.ADVANCE_TIME, advanceTime);
    }

    public void onPlayerDeath(ServerPlayer player, DamageSource source) {
        boolean soulmateKill = source.is(DoubleLife.SOULMATE_DAMAGE);
        SessionTranscript.onPlayerDeath(player, source);
        boolean killedByPlayer = false;
        if (source.getEntity() instanceof ServerPlayer serverAttacker) {
            if (player != source.getEntity() && !soulmateKill) {
                onPlayerKilledByPlayer(player, serverAttacker);
                killedByPlayer = true;
            }
        }
        if (player.getKillCredit() != null && !killedByPlayer) {
            if (player.getKillCredit() instanceof ServerPlayer serverAdversary) {
                if (player != player.getKillCredit() && !soulmateKill) {
                    onPlayerKilledByPlayer(player, serverAdversary);
                    killedByPlayer = true;
                }
            }
        }
        if (!killedByPlayer) {
            onPlayerDiedNaturally(player, source);
        }
        DatapackIntegration.EVENT_PLAYER_DEATH.trigger(new DatapackIntegration.Events.MacroEntry("Player", player.getScoreboardName()));
        if (!DatapackIntegration.EVENT_PLAYER_DEATH.isCanceled() && livesManager.canChangeLives(player) && ((IPlayer) player).ls$hasAssignedLives()) {
            if (killedByPlayer || !livesManager.LIVES_LOSE_KILLS_ONLY.get()) {
                ((IPlayer) player).ls$removeLife();
            }
        }
    }

    public EventResult onPlayerPreDeath(ServerPlayer player, DamageSource source) {
        return EventResult.PASS;
    }

    public void onPlayerDiedNaturally(ServerPlayer player, DamageSource source) {
        if (source.getEntity() instanceof TamableAnimal tamableAnimal) {
            //? if <= 1.21.4 {
            /*ServerPlayer owner = PlayerUtils.getPlayer(tamableAnimal.getOwnerUUID());
            *///?} else {
            ServerPlayer owner = null;
            if (tamableAnimal.getOwnerReference() != null) owner = PlayerUtils.getPlayer(tamableAnimal.getOwnerReference().getUUID());
            //?}
            if (owner != null) {
                //? if <= 1.21.2 {
                /*owner.awardKillScore(player, 1, source);
                *///?} else {
                owner.awardKillScore(player, source);
                //?}
            }
        }
        if (server == null) return;
        currentSession.playerNaturalDeathLog.remove(player.getUUID());
        currentSession.playerNaturalDeathLog.put(player.getUUID(), server.getTickCount());
    }

    public final Map<UUID, HashMap<Vec3,List<Float>>> respawnPositions = new HashMap<>();
    public void onPlayerRespawn(ServerPlayer player) {
        if (!respawnPositions.containsKey(player.getUUID())) return;
        HashMap<Vec3, List<Float>> info = respawnPositions.get(player.getUUID());
        respawnPositions.remove(player.getUUID());
        if (((IPlayer) player).ls$isAlive()) return;
        for (Map.Entry<Vec3, List<Float>> entry : info.entrySet()) {
            Vec3 pos = entry.getKey();
            int minY = ((IPlayer) player).ls$getServerLevel().getMinY();
            if (pos.y <= minY) continue;

            LevelUtils.teleport(player, ((IPlayer) player).ls$getServerLevel(), pos, entry.getValue().get(0), entry.getValue().get(1));
            break;
        }
    }

    public void onClaimKill(ServerPlayer killer, ServerPlayer victim) {
        SessionTranscript.claimKill(killer, victim);
        boolean isBoogeyCure = boogeymanManager.isBoogeymanThatCanBeCured(killer, victim);
        if (isBoogeyCure) {
            boogeymanManager.onBoogeymanKill(killer, victim);
        }

        DatapackIntegration.EVENT_CLAIM_KILL.trigger(List.of(
                new DatapackIntegration.Events.MacroEntry("Killer", killer.getScoreboardName()),
                new DatapackIntegration.Events.MacroEntry("Victim", victim.getScoreboardName())
        ));
        if (!DatapackIntegration.EVENT_CLAIM_KILL.isCanceled() && !isBoogeyCure && canGainLifeFromKill(killer, victim)) {
            tryClaimKillLifeGain(killer, victim);
        }

        //? if <= 1.21.2 {
        /*killer.awardKillScore(victim, 1, killer.damageSources().playerAttack(killer));
        *///?} else {
        killer.awardKillScore(victim, killer.damageSources().playerAttack(killer));
        //?}

        if (livesManager.LIVES_LOSE_KILLS_ONLY.get() && livesManager.canChangeLives(victim)) {
            ((IPlayer) victim).ls$removeLife();
        }
    }

    public boolean canGainLifeFromKill(ServerPlayer killer, ServerPlayer victim) {
        return livesManager.canChangeLives(killer) && !livesManager.isExcludedFromLivesSystem(victim);
    }

    public void tryClaimKillLifeGain(ServerPlayer killer, ServerPlayer victim) {
        Team team = killer.getTeam();
        if (team != null) {
            Integer canGainLife = livesManager.getTeamGainLives(team.getName());
            Integer victimLives = ((IPlayer)victim).ls$getLives();
            if (canGainLife != null && victimLives != null) {
                if (victimLives + 1 >= canGainLife) { // +1 because the victim already lost a life
                    broadcastLifeGain(killer, victim);
                    ((IPlayer) killer).ls$addLife();
                }
            }
        }
    }

    public void tryKillLifeGain(ServerPlayer killer, ServerPlayer victim) {
        Team team = killer.getTeam();
        if (team != null) {
            Integer canGainLife = livesManager.getTeamGainLives(team.getName());
            if (canGainLife != null && ((IPlayer) victim).ls$isOnAtLeastLives(canGainLife, false)) {
                broadcastLifeGain(killer, victim);
                ((IPlayer) killer).ls$addLife();
            }
        }
    }


    public void broadcastLifeGain(ServerPlayer player, ServerPlayer victim) {
        if (BROADCAST_LIFE_GAIN.get()) {
            PlayerUtils.broadcastMessage(ModifiableText.SEASON_KILL_GAINLIFE.get(player, victim));
        }
    }

    public void onPlayerDamage(ServerPlayer player, DamageSource source, float amount) {
        EffectRegistry.poisonAttack(source.getEntity(), player);
        DatapackIntegration.EVENT_PLAYER_TAKE_DAMAGE.trigger(List.of(
                new DatapackIntegration.Events.MacroEntry("Player", player.getScoreboardName()),
                new DatapackIntegration.Events.MacroEntry("Amount", String.valueOf(amount))
        ));
    }

    public EventResult onPrePlayerDamage(ServerPlayer player, DamageSource source, float amount) {
        if (source.is(DamageTypes.OUTSIDE_BORDER) && Session.WORLDBORDER_OUTSIDE_TELEPORT.get()) {
            return EventResult.DENY;
        }
        return EventResult.PASS;
    }

    public void onPlayerHeal(ServerPlayer player, float amount) {
    }

    public void onPlayerKilledByPlayer(ServerPlayer victim, ServerPlayer killer) {
        boolean isAllowedToAttack = isAllowedToAttack(killer, victim, false);
        boolean isBoogeyCure = boogeymanManager.isBoogeymanThatCanBeCured(killer, victim);

        List<DatapackIntegration.Events.MacroEntry> eventMacros = List.of(
                new DatapackIntegration.Events.MacroEntry("Killer", killer.getScoreboardName()),
                new DatapackIntegration.Events.MacroEntry("Victim", victim.getScoreboardName())
        );

        if (!isAllowedToAttack(killer, victim)) {
            if (!HIDE_UNJUSTIFIED_KILL_MESSAGES.get()) {
                if (livesManager.SHOW_LIFE_DIFF.get()) {
                    var msg = ModifiableText.SEASON_KILL_UNJUSTIFIED.get(victim, killer);
                    TaskScheduler.schedulePriorityTask(1, () -> PlayerUtils.broadcastMessageToAdmins(msg));
                }
                else {
                    PlayerUtils.broadcastMessageToAdmins(ModifiableText.SEASON_KILL_UNJUSTIFIED.get(victim, killer));
                }
            }
            DatapackIntegration.EVENT_UNJUSTIFIED_KILL.trigger(eventMacros);
        }
        else {
            DatapackIntegration.EVENT_JUSTIFIED_KILL.trigger(eventMacros);
        }

        if (isBoogeyCure) {
            boogeymanManager.onBoogeymanKill(killer, victim);
        }
        SessionTranscript.onPlayerKilledByPlayer(victim, killer);

        DatapackIntegration.EVENT_PLAYER_PVP_KILLED.trigger(eventMacros);
        if (!DatapackIntegration.EVENT_PLAYER_PVP_KILLED.isCanceled() && !isBoogeyCure && isAllowedToAttack && canGainLifeFromKill(killer, victim)) {
            tryKillLifeGain(killer, victim);
        }
    }

    public EventResult modifyEntityDrops(LivingEntity entity, DamageSource damageSource) {
        if (!entity.level().isClientSide() && (damageSource.getEntity() instanceof ServerPlayer)) {
            spawnEggChance(entity);
            if (entity instanceof WitherSkeleton && rnd.nextDouble() <= ADDITIONAL_WITHER_SKULL_RATE.get()) {
                ItemStack skullItem = Items.WITHER_SKELETON_SKULL.getDefaultInstance();
                //? if <=1.21 {
                /*entity.spawnAtLocation(skullItem);
                *///?} else
                entity.spawnAtLocation((ServerLevel) entity.level(), skullItem);
                return EventResult.DENY;
            }
        }
        return EventResult.PASS;
    }

    private void spawnEggChance(LivingEntity entity) {
        double chance = seasonConfig.SPAWN_EGG_DROP_CHANCE.get();
        boolean onlyNatural = seasonConfig.SPAWN_EGG_DROP_ONLY_NATURAL.get();
        if (chance <= 0) return;
        if (entity instanceof EnderDragon) return;
        if (entity instanceof WitherBoss) return;
        if (entity instanceof Warden) return;
        if (entity instanceof ElderGuardian) return;
        if (entity instanceof Snail) return;
        if (entity instanceof TriviaBot) return;
        //? if <= 1.21.11 {
        /*if (entity.getTags().contains("notNatural") && onlyNatural) return;
        *///?} else {
        if (entity.entityTags().contains("notNatural") && onlyNatural) return;
        //?}

        EntityType<?> entityType = entity.getType();

        //? if <= 1.21.11 {
        /*SpawnEggItem spawnEgg = SpawnEggItem.byId(entityType);
        if (spawnEgg == null) return;
        ItemStack spawnEggItem = spawnEgg.getDefaultInstance();
        *///?} else {
        ItemStack spawnEggItem = SpawnEggItem.byId(entityType).map(ItemStack::new).orElse(null);
        //?}

        if (spawnEggItem == null) return;
        if (spawnEggItem.isEmpty()) return;

        if (Math.random() <= chance) {
            //? if <=1.21 {
            /*entity.spawnAtLocation(spawnEggItem);
            *///?} else
            entity.spawnAtLocation((ServerLevel) entity.level(), spawnEggItem);
        }
    }

    public void learnRecipes() {
        OtherUtils.executeCommand("recipe give @a lifeseries:name_tag_recipe");
        OtherUtils.executeCommand("recipe give @a lifeseries:saddle_recipe");
        OtherUtils.executeCommand("recipe give @a lifeseries:spawner_recipe");
        OtherUtils.executeCommand("recipe give @a lifeseries:tnt_recipe_variation");
        OtherUtils.executeCommand("recipe give @a lifeseries:bundle_recipe");
        OtherUtils.executeCommand("recipe give @a lifeseries:moss_block_recipe");
        OtherUtils.executeCommand("recipe give @a lifeseries:spore_blossom_recipe");
        OtherUtils.executeCommand("recipe give @a lifeseries:magma_cream_recipe");
    }

    public void onPlayerJoin(ServerPlayer player) {
        PlayerUtils.resetAttributesOnPlayerJoin(player);
        reloadPlayerTeam(player);
        UUID uuid = player.getUUID();
        TaskScheduler.scheduleTask(2, () -> PlayerUtils.applyResourcepacks(uuid));
        if (!((IPlayer) player).ls$hasAssignedLives()) {
            assignDefaultLives(player);
        }
        if (shouldBeInSpectator(player)) {
            player.setGameMode(GameType.SPECTATOR);
        }

        PlayerReference ref = PlayerReference.of(player);
        TaskScheduler.scheduleTask(1, () -> {
            if (SubInManager.isBeingSubstituted(uuid)) {
                SubInManager.removeSubIn(ref.get());
            }
            if (SubInManager.isSubbingIn(uuid)) {
                SubInManager.reloadPlayerProfile(ref.get());
            }
        });
    }

    public boolean shouldBeInSpectator(ServerPlayer player) {
        if (!PermissionManager.isAdmin(player)) {
            if (((IPlayer) player).ls$hasAssignedLives() && ((IPlayer) player).ls$isDead()) {
                return true;
            }
            if (((IPlayer) player).ls$isWatcher()) {
                return true;
            }
        }
        return false;
    }

    public void assignDefaultLives(ServerPlayer player) {
        Integer lives = getDefaultLives();
        if (lives != null) {
            ((IPlayer) player).ls$setLives(lives);
        }
    }

    public void onPlayerFinishJoining(ServerPlayer player) {
        onPlayerFinishJoining(player, true);
    }
    public void onPlayerFinishJoining(ServerPlayer player, boolean showMessages) {
        if (getSeason() != Seasons.UNASSIGNED && SHOW_LOGIN_COMMAND_INFO.get() && !LifeSeries.modDisabled() && showMessages) {
            if (PermissionManager.isAdmin(player)) {
                ((IPlayer) player).ls$message(ModifiableText.SEASON_COMMANDS_ADMIN.get(getSeason().getName(), getAdminCommands()));
            }
            else {
                ((IPlayer) player).ls$message(ModifiableText.SEASON_COMMANDS.get(getSeason().getName(), getNonAdminCommands()));
            }
        }

        learnRecipes();
        if (currentSession.statusNotStarted() && PermissionManager.isAdmin(player) && !LifeSeries.modDisabled()) {
            if (showMessages) ((IPlayer) player).ls$message(ModifiableText.SESSION_START_PROMPT.get());
        }
        boogeymanManager.onPlayerFinishJoining(player);
        livesManager.onPlayerFinishJoining(player);
    }

    public void onMobDeath(LivingEntity entity, DamageSource damageSource) {
    }

    public void onPlayerDisconnect(ServerPlayer player) {
    }

    public void onRightClickEntity(ServerPlayer player, Level level, InteractionHand hand, Entity entity, EntityHitResult hitResult) {
    }

    public void onAttackEntity(ServerPlayer player, Level level, Entity entity) {
        EffectRegistry.poisonAttack(player, entity);
    }

    public void onUpdatedInventory(ServerPlayer player, Inventory inventory) {
        if (blacklist != null) {
            blacklist.onInventoryUpdated(player);
        }
    }

    public void usernameChanged(ServerPlayer player) {

    }

    public void preSubIn(ServerPlayer player) {
    }

    public void postSubIn(ServerPlayer player) {
    }

    public void mutedPlayersChat(ServerPlayer sender, PlayerChatMessage message) {
        OutgoingChatMessage outgoingChatMessage = OutgoingChatMessage.create(message);
        Component prefixedName = Component.literal("§7[MUTED] ").append(sender.getDisplayName());
        var bind = ChatType.bind(net.minecraft.network.chat.ChatType.CHAT, sender.level().registryAccess(), prefixedName);
        for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
            boolean adminPass = PermissionManager.isAdmin(player) && MUTED_CHAT_ADMIN.get();
            boolean deadPass = MUTE_DEAD_PLAYERS.get() && ((IPlayer) player).ls$isDead() && !((IPlayer) player).ls$isWatcher();
            boolean watcherPass = MUTE_WATCHERS.get() && ((IPlayer) player).ls$isWatcher();
            if (adminPass || deadPass || watcherPass) {
                player.sendChatMessage(outgoingChatMessage, true, bind);
            }
        }
    }

    public List<Pair<EquipmentSlot, ItemStack>> filterVisibleEquipment(Entity entity, List<Pair<EquipmentSlot, ItemStack>> equipment) {
        if (LifeSeries.isClientOrDisabled()) return equipment;
        if (!(entity instanceof ServerPlayer player)) return equipment;

        List<Pair<EquipmentSlot, ItemStack>> result = new ArrayList<>(equipment.size());
        for (Pair<EquipmentSlot, ItemStack> entry : equipment) {
            EquipmentSlot slot = entry.getFirst();
            boolean hide = shouldHideEquipment(player, slot, entry.getSecond());
            result.add(hide ? Pair.of(slot, ItemStack.EMPTY) : entry);
        }
        return result;
    }

    public boolean shouldHideEquipment(ServerPlayer player, EquipmentSlot slot, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return DISABLE_HELMET_RENDERING.get() && slot == EquipmentSlot.HEAD && OtherUtils.isHelmet(stack);
    }
}
