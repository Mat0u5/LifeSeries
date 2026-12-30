package net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.trivia;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.config.StringListConfig;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.entity.snail.Snail;
import net.mat0u5.lifeseries.entity.snail.server.SnailPathfinding;
import net.mat0u5.lifeseries.entity.triviabot.TriviaBot;
import net.mat0u5.lifeseries.entity.triviabot.server.TriviaBotPathfinding;
import net.mat0u5.lifeseries.entity.triviabot.server.trivia.WildLifeTriviaHandler;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.MobRegistry;
import net.mat0u5.lifeseries.seasons.season.wildlife.WildLifeConfig;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.Wildcard;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.Wildcards;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.SizeShifting;
import net.mat0u5.lifeseries.seasons.session.SessionTranscript;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.lifeseries.utils.world.DatapackIntegration;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.utils.other.Time;
import net.mat0u5.matlib.utils.other.Tuple;
import net.mat0u5.matlib.utils.player.AttributeUtils;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.io.IOException;
import java.util.*;

import static net.mat0u5.lifeseries.LifeSeries.currentSession;
import static net.mat0u5.lifeseries.LifeSeries.livesManager;
import static net.mat0u5.matlib.MatLib.server;

public class TriviaWildcard extends Wildcard {
    private static Time infiniteSessionFakeTime = Time.hours(2);
    private static final Map<UUID, Queue<Integer>> playerSpawnQueue = new HashMap<>();
    private static final Map<UUID, Integer> spawnedBotsFor = new HashMap<>();
    public static final Map<UUID, Snail> snails = new HashMap<>();
    private static boolean globalScheduleInitialized = false;
    public static Map<UUID, TriviaBot> bots = new HashMap<>();
    public static Time activatedAt = Time.nullTime();
    public static final ConfigRef<Integer> TRIVIA_BOTS_PER_PLAYER = ConfigRef.of(() -> WildLifeConfig.get().WILDCARD_TRIVIA_BOTS_PER_PLAYER);
    public static int MIN_BOT_DELAY = 8400;
    public static TriviaQuestionManager easyTrivia;
    public static TriviaQuestionManager normalTrivia;
    public static TriviaQuestionManager hardTrivia;
    private static final Random rnd = new Random();
    public static Time timer = Time.zero();
    public static Map<UUID, Tuple<Integer, TriviaQuestion>> preAssignedTrivia = new HashMap<>();

    @Override
    public Wildcards getType() {
        return Wildcards.TRIVIA;
    }

    @Override
    public void tickSessionOn() {
        Time passedTime = currentSession.getPassedTime().diff(activatedAt);
        if (passedTime.isMultipleOf(Time.seconds(1))) trySpawnBots();
        if (passedTime.isMultipleOf(Time.seconds(10))) updateDeadBots();
    }

    @Override
    public void tick() {
        timer.tick();
        if (timer.isMultipleOf(Time.seconds(10))) {
            for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
                UUID playerUUID = player.getUUID();
                if (snails.containsKey(playerUUID)) {
                    Snail snail = snails.get(playerUUID);
                    if (snail == null || !snail.isAlive()) {
                        snails.remove(playerUUID);
                    }
                }
            }
        }
    }

    @Override
    public void activate() {
        resetQueue();
        spawnedBotsFor.clear();
        activatedAt = currentSession.getPassedTime();
        bots.clear();
        WildLifeTriviaHandler.cursedGigantificationPlayers.clear();
        WildLifeTriviaHandler.cursedHeartPlayers.clear();
        WildLifeTriviaHandler.cursedMoonJumpPlayers.clear();
        if (!currentSession.statusStarted()) {
            PlayerUtils.broadcastMessageToAdmins(ModifiableText.WILDLIFE_TRIVIA_NOTICE_START.get());
        }
        PlayerUtils.broadcastMessageToAdmins(ModifiableText.WILDLIFE_TRIVIA_NOTICE.get());
        super.activate();
    }

    @Override
    public void deactivate() {
        resetQueue();
        spawnedBotsFor.clear();
        bots.clear();
        killAllBots();
        killAllTriviaSnails();
        for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
            TriviaWildcard.resetPlayerOnBotSpawn(player);
        }
        WildLifeTriviaHandler.cursedGigantificationPlayers.clear();
        WildLifeTriviaHandler.cursedHeartPlayers.clear();
        WildLifeTriviaHandler.cursedMoonJumpPlayers.clear();
        super.deactivate();
    }

    public void trySpawnBots() {
        int currentTick = currentSession.getPassedTime().getTicks();
        int sessionStart = activatedAt.getTicks();
        int sessionLengthTicks = currentSession.isInfiniteSession() ? infiniteSessionFakeTime.getTicks() : currentSession.getSessionLength().getTicks();
        int sessionEnd = sessionLengthTicks - 6000; // Don't spawn bots 5 minutes before the end
        int availableTime = sessionEnd - sessionStart;

        List<ServerPlayer> players = livesManager.getAlivePlayers();
        if (players.isEmpty()) return;
        if (isBuffed()) Collections.shuffle(players);

        int numPlayers = players.size();
        int desiredTotalSpawns = numPlayers * getBotsPerPlayer();

        if (desiredTotalSpawns == 0) return;

        int interval = availableTime / desiredTotalSpawns;
        if (numPlayers * interval < MIN_BOT_DELAY) {
            interval = MIN_BOT_DELAY / numPlayers;
        }

        int maxSpawns = Math.min(desiredTotalSpawns, availableTime / interval);

        for (ServerPlayer player : players) {
            UUID uuid = player.getUUID();
            if (!playerSpawnQueue.containsKey(uuid)) {
                playerSpawnQueue.put(uuid, new LinkedList<>());
                globalScheduleInitialized = false;
            }
        }

        if (!globalScheduleInitialized) {
            playerSpawnQueue.values().forEach(Collection::clear);
            for (int i = 0; i < maxSpawns; i++) {
                int spawnTime = sessionStart + 100 + i * interval;
                ServerPlayer assignedPlayer = players.get(i % numPlayers);
                UUID uuid = assignedPlayer.getUUID();
                if (spawnTime > currentTick) {
                    playerSpawnQueue.get(uuid).offer(spawnTime);
                }
            }
            globalScheduleInitialized = true;
        }

        for (ServerPlayer player : players) {
            UUID uuid = player.getUUID();
            Queue<Integer> queue = playerSpawnQueue.get(uuid);
            if (queue != null && !queue.isEmpty()) {
                if (currentTick >= queue.peek()) {
                    queue.poll();
                    if (spawnedBotsFor.containsKey(player.getUUID())) {
                        spawnedBotsFor.put(player.getUUID(), 1+spawnedBotsFor.get(player.getUUID()));
                    }
                    else {
                        spawnedBotsFor.put(player.getUUID(), 1);
                    }
                    if (spawnedBotsFor.get(player.getUUID()) <= getBotsPerPlayer()) {
                        spawnBotFor(player);
                    }
                }
            }
        }
    }

    public void updateDeadBots() {
        for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
            UUID playerUUID = player.getUUID();
            if (bots.containsKey(playerUUID)) {
                TriviaBot bot = bots.get(playerUUID);
                if (bot == null || !bot.isAlive()) {
                    bots.remove(playerUUID);
                }
            }
        }
    }

    public static void reload() {
        resetQueue();
        WildLifeTriviaHandler.reload();
    }

    public static void resetQueue() {
        easyTrivia = new TriviaQuestionManager("./config/lifeseries/wildlife","easy-trivia.json");
        normalTrivia = new TriviaQuestionManager("./config/lifeseries/wildlife","normal-trivia.json");
        hardTrivia = new TriviaQuestionManager("./config/lifeseries/wildlife","hard-trivia.json");
        globalScheduleInitialized = false;
        playerSpawnQueue.clear();
    }

    public static void handleAnswer(ServerPlayer player, int answer) {
        if (bots.containsKey(player.getUUID())) {
            TriviaBot bot = bots.get(player.getUUID());
            if (bot.isAlive()) {
                bot.triviaHandler.handleAnswer(answer);
            }
        }
    }

    public static void spawnBotFor(ServerPlayer player) {
        spawnBotFor(player, TriviaBotPathfinding.getBlockPosNearPlayer(player, player.blockPosition().offset(0,50,0), 10));
    }
    public static TriviaBot spawnBotFor(ServerPlayer player, BlockPos pos) {
        resetPlayerOnBotSpawn(player);
        ServerLevel level = ((IPlayer) player).ls$getServerLevel();
        TriviaBot bot = LevelUtils.spawnEntity(MobRegistry.TRIVIA_BOT, level, pos);
        if (bot != null) {
            SessionTranscript.newTriviaBot(player);
            bot.serverData.setBoundPlayer(player);
            bots.put(player.getUUID(), bot);
            ModifiableSound.WILDLIFE_TRIVIA_BOT_SPAWN.play(player, 0.5f, 1);
            SimplePackets.FAKE_THUNDER.sendToClient(7, player);
            DatapackIntegration.EVENT_TRIVIA_BOT_SPAWN.trigger(List.of(
                    new DatapackIntegration.Events.MacroEntry("Player", player.getScoreboardName()),
                    new DatapackIntegration.Events.MacroEntry("TriviaBot", bot.getStringUUID())
            ));
        }
        return bot;
    }

    public static Snail spawnTriviaSnailFor(ServerPlayer player) {
        BlockPos pos = SnailPathfinding.getBlockPosNearPlayer(player, 30);
        if (pos == null) pos = player.blockPosition().offset(0,30,0);
        return spawnTriviaSnailFor(player, pos);
    }

    public static Snail spawnTriviaSnailFor(ServerPlayer player, BlockPos pos) {
        if (player == null || pos == null) return null;
        Snail snail = LevelUtils.spawnEntity(MobRegistry.SNAIL, ((IPlayer) player).ls$getServerLevel(), pos);
        if (snail != null) {
            snail.setFromTrivia(true);
            snail.serverData.setBoundPlayer(player);
            snails.put(player.getUUID(), snail);
        }
        return snail;
    }

    public static void resetPlayerOnBotSpawn(ServerPlayer player) {
        if (bots.containsKey(player.getUUID())) {
            TriviaBot bot = bots.get(player.getUUID());
            if (bot.isAlive()) {
                bot.serverData.despawn();
            }
        }
        killTriviaSnailFor(player);

        resetPlayerPunishments(player);

        SimplePackets.RESET_TRIVIA.sendToClient(player);
    }

    public static void resetPlayerPunishments(ServerPlayer player) {
        if (WildLifeTriviaHandler.cursedGigantificationPlayers.contains(player.getUUID())) {
            WildLifeTriviaHandler.cursedGigantificationPlayers.remove(player.getUUID());
            //? if > 1.20.3 {
            SizeShifting.setPlayerSize(player, 1);
            //?}
        }
        if (WildLifeTriviaHandler.cursedHeartPlayers.contains(player.getUUID())) {
            WildLifeTriviaHandler.cursedHeartPlayers.remove(player.getUUID());
            PlayerUtils.resetMaxPlayerHealthIfNecessary(player);
        }
        if (WildLifeTriviaHandler.cursedMoonJumpPlayers.contains(player.getUUID())) {
            WildLifeTriviaHandler.cursedMoonJumpPlayers.remove(player.getUUID());
            AttributeUtils.JUMP_STRENGTH.of(player).reset();
        }

        WildLifeTriviaHandler.cursedSliding.remove(player.getUUID());
        WildLifeTriviaHandler.cursedRoboticVoicePlayers.remove(player.getUUID());
        SimplePackets.CURSE_SLIDING.sendToClient(0L, player);
    }

    public static void killAllBots() {
        if (server == null) return;
        List<Entity> toKill = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof TriviaBot) {
                    toKill.add(entity);
                }
            }
        }
        toKill.forEach(Entity::discard);
        SimplePackets.RESET_TRIVIA.sendToAllClients();
    }

    public static void killAllTriviaSnails() {
        if (server == null) return;
        List<Entity> toKill = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof Snail snail) {
                    if (snail.isFromTrivia()) {
                        toKill.add(entity);
                    }
                }
            }
        }
        toKill.forEach(Entity::discard);
    }

    public static void killTriviaSnailFor(ServerPlayer player) {
        if (server == null) return;
        List<Entity> toKill = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof Snail snail) {
                    if (snail.isFromTrivia()) {
                        UUID boundPlayer = snail.serverData.getBoundPlayerUUID();
                        if (boundPlayer == null || boundPlayer.equals(player.getUUID())) {
                            toKill.add(entity);
                        }
                    }
                }
            }
        }
        toKill.forEach(Entity::discard);
    }

    public static Tuple<Integer, TriviaQuestion> getTriviaQuestion(ServerPlayer player) {
        if (preAssignedTrivia.containsKey(player.getUUID())) {
            var assigned = preAssignedTrivia.get(player.getUUID());
            preAssignedTrivia.remove(player.getUUID());
            return assigned;
        }

        int difficulty = 1 + player.getRandom().nextInt(3);
        try {
            if (difficulty == 1) {
                return Tuple.of(difficulty, getEasyQuestion(player.getScoreboardName()));
            }
            if (difficulty == 2) {
                return Tuple.of(difficulty, getNormalQuestion(player.getScoreboardName()));
            }
            return Tuple.of(difficulty, getHardQuestion(player.getScoreboardName()));
        } catch(Exception e) {
            LifeSeries.LOGGER.error(e.toString());
            return Tuple.of(difficulty, TriviaQuestion.getDefault());
        }
    }

    private static StringListConfig usedEasyQuestions;
    private static StringListConfig usedNormalQuestions;
    private static StringListConfig usedHardQuestions;

    private static StringListConfig getUsedEasyQuestions() {
        if (usedEasyQuestions == null) {
            usedEasyQuestions = new StringListConfig("lifeseries/main", "DO_NOT_MODIFY_wildlife_used_trivia_easy.properties");
        }
        return usedEasyQuestions;
    }

    private static StringListConfig getUsedNormalQuestions() {
        if (usedNormalQuestions == null) {
            usedNormalQuestions = new StringListConfig("lifeseries/main", "DO_NOT_MODIFY_wildlife_used_trivia_normal.properties");
        }
        return usedNormalQuestions;
    }

    private static StringListConfig getUsedHardQuestions() {
        if (usedHardQuestions == null) {
            usedHardQuestions = new StringListConfig("lifeseries/main", "DO_NOT_MODIFY_wildlife_used_trivia_hard.properties");
        }
        return usedHardQuestions;
    }

    public static void clearUsedQuestionConfigs() {
        usedEasyQuestions = null;
        usedNormalQuestions = null;
        usedHardQuestions = null;
    }

    public static void resetUsedQuestions() {
        getUsedEasyQuestions().save(List.of());
        getUsedNormalQuestions().save(List.of());
        getUsedHardQuestions().save(List.of());
    }

    public static TriviaQuestion getEasyQuestion(String playerName) throws IOException {
        if (easyTrivia == null) {
            easyTrivia = new TriviaQuestionManager("./config/lifeseries/wildlife","easy-trivia.json");
        }
        return easyTrivia.getRandomQuestion(getUsedEasyQuestions(), rnd, playerName);
    }

    public static TriviaQuestion getNormalQuestion(String playerName) throws IOException {
        if (normalTrivia == null) {
            normalTrivia = new TriviaQuestionManager("./config/lifeseries/wildlife","normal-trivia.json");
        }
        return normalTrivia.getRandomQuestion(getUsedNormalQuestions(), rnd, playerName);
    }

    public static TriviaQuestion getHardQuestion(String playerName) throws IOException {
        if (hardTrivia == null) {
            hardTrivia = new TriviaQuestionManager("./config/lifeseries/wildlife","hard-trivia.json");
        }
        return hardTrivia.getRandomQuestion(getUsedHardQuestions(), rnd, playerName);
    }

    public static int getBotsPerPlayer() {
        if (isBuffed()) return TRIVIA_BOTS_PER_PLAYER.get()*2;
        return TRIVIA_BOTS_PER_PLAYER.get();
    }

    public static boolean isBuffed() {
        return Wildcard.isFinale();
    }

    public static void reloadSkins() {
        for (TriviaBot triviaBot : bots.values()) {
            if (triviaBot == null) continue;
            triviaBot.serverData.updateSkin(triviaBot.serverData.getBoundPlayer());
        }
    }
}
