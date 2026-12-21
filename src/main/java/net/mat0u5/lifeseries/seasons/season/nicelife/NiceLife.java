package net.mat0u5.lifeseries.seasons.season.nicelife;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.compatibilities.CompatibilityManager;
import net.mat0u5.lifeseries.compatibilities.voicechat.VoicechatMain;
import net.mat0u5.lifeseries.config.SeasonConfig;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.entity.triviabot.TriviaBot;
import net.mat0u5.lifeseries.entity.triviabot.server.trivia.NiceLifeTriviaHandler;
import net.mat0u5.lifeseries.entity.triviabot.server.trivia.TriviaHandler;
import net.mat0u5.lifeseries.mixin.ServerLevelAccessor;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.Season;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.lifeseries.utils.world.DatapackIntegration;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.mat0u5.matlib.utils.other.Time;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static net.mat0u5.lifeseries.LifeSeries.currentSession;
import static net.mat0u5.lifeseries.LifeSeries.seasonConfig;
import static net.mat0u5.matlib.MatLib.server;

//? if >= 26.1 {
import net.minecraft.world.clock.WorldClocks;
//?}

public class NiceLife extends Season {

    public static final ConfigRef<Boolean> SNOWY_NETHER = ConfigRef.of(() -> NiceLifeConfig.get().SNOWY_NETHER);
    public static final ConfigRef<Boolean> LIGHT_MELTS_SNOW = ConfigRef.of(() -> NiceLifeConfig.get().LIGHT_MELTS_SNOW);
    public final ConfigRef<Boolean> SNOW_WHEN_NOT_IN_SESSION = ConfigRef.of(() -> NiceLifeConfig.get().SNOW_WHEN_NOT_IN_SESSION);
    public static boolean DISABLE_SNOW = false;
    public static final ConfigRef<Boolean> RED_WINTER = ConfigRef.of(() -> NiceLifeConfig.get().RED_WINTER);
    public Time SNOW_LAYER_INCREASE_INTERVAL = Time.seconds(600);
    public Time snowTicks = Time.zero();
    public double snowLayerTickChance = 1.0 / 43;
    public int precipitationTicks = 1;
    public double chancePerTick = snowLayerTickChance;

    public int currentMaxSnowLayers = -1;
    public static boolean playedMidnightChimes = false;
    public static boolean reachedSunset = false;
    public static boolean reachedPreSunset = false;
    public static boolean redWinter = false;
    public static final Vec3 RED_WINTER_SKY = new Vec3(15, -140, -255);
    public static final Vec3 RED_WINTER_FOG = new Vec3(40, -104, -163);
    public static final Vec3 RED_WINTER_CLOUDS = new Vec3(-255, -255, -255);
    public static Time naughtyListGlowTimeInterval = Time.seconds(60);
    public static Time naughtyListGlowTime = Time.seconds(5);
    public static Time timePassed = Time.zero();
    public static Time triviaCannotStartFor = Time.zero();

    @Override
    public void initialize() {
        super.initialize();
        NiceLifeTriviaHandler.initializeItemSpawner();
        NiceLifeTriviaManager.initialize();
    }

    @Override
    public Seasons getSeason() {
        return Seasons.NICE_LIFE;
    }

    @Override
    public SeasonConfig createConfig() {
        return new NiceLifeConfig();
    }

    @Override
    public void onConfigFilesReset() {
        NiceLifeTriviaManager.clearUsedQuestionConfig();
    }

    @Override
    public void switchOutOfSeason(Seasons changedTo) {
        super.switchOutOfSeason(changedTo);
        if (server == null) return;
        OtherUtils.setBooleanGameRule(server.overworld(), GameRules.ADVANCE_TIME, true);
        NiceLifeTriviaManager.killAllSnowmen();
        NiceLifeTriviaManager.killAllBots();
        Season.setSkyColor(null, false);
        Season.setFogColor(null, false);
        Season.setCloudColor(null, false);
        ServerLevel overworld = server.overworld();
        //? if <= 1.21.11 {
        /*overworld.setWeatherParameters(96000, 0, false, false);
        *///?} else {
        server.setWeatherParameters(96000, 0, false, false);
         //?}
    }

    @Override
    public void reload() {
        super.reload();
        NiceLifeVotingManager.createTeams();
        SNOW_LAYER_INCREASE_INTERVAL = Time.seconds(NiceLifeConfig.get().SNOW_LAYER_INCREMENT_DELAY.get());
        snowLayerTickChance = 280.0 / Math.max(SNOW_LAYER_INCREASE_INTERVAL.getTicks(), 1);
        if (currentMaxSnowLayers == -1) {
            currentMaxSnowLayers = seasonConfig.getOrCreateInt("current_snow_layers", 1);
        }
        updateSnowTick();
        NiceLifeTriviaManager.initialize();

        DISABLE_SNOW = NiceLifeConfig.get().DISABLE_SNOW.get();
        NiceLifeVotingManager.VOTING_TIME = Time.seconds(NiceLifeConfig.get().VOTING_TIME.get());
        TriviaHandler.guiType = NiceLifeConfig.get().TRIVIA_GUI_TYPE.get();
    }

    public void updateSnowTick() {
        double chance = snowLayerTickChance;

        if (redWinter) {
            chance *= 5;
        }
        if (currentMaxSnowLayers >= 8) {
            chance *= 3;
        }

        precipitationTicks = Math.max(1, (int) Math.ceil(chance));
        chancePerTick = chance / precipitationTicks;
    }

    @Override
    public void tick(MinecraftServer server) {
        super.tick(server);
        checkAdvanceTime();
        if (forceSleepTicks > 0) forceSleepTicks--;
        timePassed.tick();
        if (currentSession.statusStarted() || SNOW_WHEN_NOT_IN_SESSION.get()) {
            snowTicks.tick();
            if (snowTicks.isLargerThan(SNOW_LAYER_INCREASE_INTERVAL)) {
                snowTicks = Time.zero();
                currentMaxSnowLayers++;
                if (currentMaxSnowLayers > 8) {
                    currentMaxSnowLayers = 1;
                }
                updateSnowTick();
                seasonConfig.setProperty("current_snow_layers", String.valueOf(currentMaxSnowLayers));
            }
        }
        ServerLevel overworld = server.overworld();
        //? if <= 1.21.11 {
        /*overworld.setWeatherParameters(DISABLE_SNOW?1000:0, DISABLE_SNOW?0:1000, !DISABLE_SNOW, false);
        *///?} else {
        server.setWeatherParameters(DISABLE_SNOW?1000:0, DISABLE_SNOW?0:1000, !DISABLE_SNOW, false);
        //?}

        List<String> nonSleepingPlayers = new ArrayList<>();

        if (!isMidnight()) {
            for(ServerPlayer serverPlayer : PlayerUtils.getAllPlayers()) {
                if (serverPlayer.isSleeping()) {
                    ((IPlayer) serverPlayer).ls$message(ModifiableText.NICELIFE_SLEEP_FAIL_EARLY.get(), true);
                }
            }
            if (!playedMidnightChimes && isTimeBetween(18000-23*20, 20000)) {
                playedMidnightChimes = true;
                ModifiableSound.NICELIFE_MIDNIGHT_CHIMES.broadcast();
                postponeTriviaStart(Time.ticks(779));
            }
        }

        if (triviaCannotStartFor.isSmallerThan(Time.zero())) {
            //? if <= 1.21.9 {
            /*int percentage = overworld.getGameRules().getInt(GameRules.PLAYERS_SLEEPING_PERCENTAGE);
             *///?} else {
            int percentage = overworld.getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE);
            //?}
            if (isMidnight() && currentSession.statusStarted() && areEnoughSleeping(percentage, nonSleepingPlayers)) {
                if (!NiceLifeTriviaManager.triviaInProgress) {
                    List<ServerPlayer> triviaPlayers = new ArrayList<>();
                    for(ServerPlayer player : livesManager.getAlivePlayers()) {
                        if (player.isSpectator()) continue;
                        if (!player.isSleeping()) continue;
                        triviaPlayers.add(player);
                    }
                    if (!triviaPlayers.isEmpty()) {
                        NiceLifeTriviaManager.startTrivia(triviaPlayers);
                    }
                }
            }
        }
        else {
            triviaCannotStartFor.add(Time.ticks(-1));
        }

        if (isMidnight() && NiceLifeTriviaManager.triviaInProgress && !NiceLifeTriviaManager.preparingForSpawn) {
            List<ServerPlayer> remainingTriviaPlayers = new ArrayList<>();
            for (UUID playerUUID : NiceLifeTriviaManager.triviaPlayersUUID) {
                ServerPlayer player = PlayerUtils.getPlayer(playerUUID);
                if (player == null) continue;
                if (!player.isSleeping()) continue;
                if (((IPlayer) player).ls$isDead()) continue;
                TriviaBot bot = NiceLifeTriviaManager.bots.get(playerUUID);
                if (bot == null) continue;
                if (!bot.isAlive()) continue;
                if (!(bot.triviaHandler instanceof NiceLifeTriviaHandler triviaHandler)) continue;
                if (triviaHandler.currentState == NiceLifeTriviaHandler.BotState.FINISHED) continue;
                remainingTriviaPlayers.add(player);
            }
            if (remainingTriviaPlayers.isEmpty()) {
                sleepThroughNight();
            }
        }
        if (!reachedPreSunset && isTimeBetween(11800, 13000)) {
            if (!NiceLifeVotingManager.niceListMembers.isEmpty()) {
                NiceLifeVotingManager.warnNiceListMembers();
            }
        }
        if (!reachedSunset && isSunset()) {
            NiceLifeVotingManager.endListsIfNecessary();
        }
        reachedSunset = isSunset();
        reachedPreSunset = isTimeBetween(11800, 13000);

        boolean shouldRedWinter = shouldRedWinter();
        if (redWinter != shouldRedWinter) {
            redWinter = shouldRedWinter;
            if (redWinter) {
                triggerRedWinter();
            }
            else {
                Season.setSkyColor(null, false);
                Season.setFogColor(null, false);
                Season.setCloudColor(null, false);
            }
        }
        if (timePassed.getTicks() % 20 == 0) {
            if (CompatibilityManager.voicechatLoaded()) {
                VoicechatMain.niceLifeTick();
            }
            SimplePackets.NICELIFE_TRIVIA_NONSLEEPING.sendToAllClients(nonSleepingPlayers);
        }
    }

    @Override
    public void checkAdvanceTime() {
        boolean advanceTime = !isMidnight() && (currentSession.statusStarted() || !ONLY_ADVANCE_TIME_IN_SESSION.get());
        OtherUtils.setBooleanGameRule(server.overworld(), GameRules.ADVANCE_TIME, advanceTime);
    }

    public static int forceSleepTicks = 0;
    public static boolean areEnoughSleeping(int percentage, List<String> nonSleepingPlayers) {
        List<ServerPlayer> players = LifeSeries.livesManager.getAlivePlayers();
        int allPlayers = 0;
        int sleepingPlayers = 0;
        for (ServerPlayer player : players) {
            if (player.isSpectator()) continue;
            allPlayers++;
            if (player.isSleeping()) {
                sleepingPlayers++;
            }
            else if (NiceLifeTriviaManager.SHOW_NONSLEEPING.get()) {
                nonSleepingPlayers.add(TextUtils.textToLegacyString(player.getDisplayName()));
            }
        }
        if (sleepingPlayers >= 1 && forceSleepTicks > 0) return true;
        return sleepingPlayers >= Math.max(1, Mth.ceil((float)(allPlayers * percentage) / 100.0F));
    }

    public static void postponeTriviaStart(Time time) {
        if (!triviaCannotStartFor.isLargerThan(time)) {
            triviaCannotStartFor = time;
        }
    }

    @Override
    public void tickSessionOn(MinecraftServer server) {
        super.tickSessionOn(server);
        if (timePassed.isMultipleOf(naughtyListGlowTimeInterval)) {
            MobEffectInstance glowing = new MobEffectInstance(MobEffects.GLOWING, naughtyListGlowTime.getTicks(), 0);
            for (UUID uuid : NiceLifeVotingManager.naughtyListMembers) {
                ServerPlayer player = PlayerUtils.getPlayer(uuid);
                if (player != null) {
                    player.addEffect(glowing);
                }
            }
        }
    }

    public void triggerRedWinter() {
        TaskScheduler.scheduleTask(20, () -> {
            DatapackIntegration.EVENT_RED_WINTER_START.trigger();
            ModifiableSound.NICELIFE_RED_WINTER.broadcast();
        });
        TaskScheduler.scheduleTask(20 + 12, () -> {
            PlayerUtils.sendTitleToPlayers(PlayerUtils.getAllPlayers(), ModifiableText.NICELIFE_REDWINTER_PT1.get(), 15, 65, 15);
        });
        TaskScheduler.scheduleTask(20 + 108, () -> {
            PlayerUtils.sendTitleToPlayers(PlayerUtils.getAllPlayers(), ModifiableText.NICELIFE_REDWINTER_PT2.get(), 15, 40, 15);
        });
        TaskScheduler.scheduleTask(20 + 215, () -> {
            SimplePackets.FAKE_THUNDER.sendToAllClients(7);
        });
        TaskScheduler.scheduleTask(20 + 224, () -> {
            Season.setSkyColor(RED_WINTER_SKY, false);
            Season.setFogColor(RED_WINTER_FOG, false);
            Season.setCloudColor(RED_WINTER_CLOUDS, true);
        });
    }

    public boolean shouldRedWinter() {
        if (!RED_WINTER.get()) return false;
        if (currentSession.statusNotStarted()) return false;
        List<ServerPlayer> assignedPlayers = PlayerUtils.getAllFunctioningPlayers();
        assignedPlayers.removeIf(player -> !((IPlayer) player).ls$hasAssignedLives());
        List<ServerPlayer> nonRedPlayers = livesManager.getNonRedPlayers();
        return !assignedPlayers.isEmpty() && nonRedPlayers.isEmpty();
    }

    public void sleepThroughNight() {
        if (server == null) return;
        ServerLevel overworld = server.overworld();
        //? if <= 1.21.11 {
        /*long newTime = overworld.getDayTime() + 24000L;
        overworld.setDayTime(newTime - newTime % 24000L);
        *///?} else {
        long newTime = overworld.getOverworldClockTime() + 24000L;
        overworld.clockManager().setTotalTicks(overworld.registryAccess().getOrThrow(WorldClocks.OVERWORLD), newTime - newTime % 24000L);
        //?}
        wakeUpAllPlayers();
        playedMidnightChimes = false;
        NiceLifeTriviaManager.endTrivia();
    }

    public void wakeUpAllPlayers() {
        if (server == null) return;
        ServerLevel overworld = server.overworld();
        if (overworld instanceof ServerLevelAccessor accessor) {
            accessor.ls$wakeUpAllPlayers();
        }
        // Just to be safe..
        for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
            if (player.isSleeping()) {
                player.stopSleepInBed(false, true);
            }
            SimplePackets.REMOVE_SLEEP_SCREENS.sendToClient(player);
        }
    }


    @Override
    public boolean sessionStart() {
        super.sessionStart();
        NiceLifeTriviaManager.sessionStart();
        NiceLifeVotingManager.endListsIfNecessary();
        wakeUpAllPlayers();
        playedMidnightChimes = false;
        return true;
    }

    @Override
    public void sessionEnd() {
        super.sessionEnd();
        NiceLifeTriviaManager.sessionEnd();
        NiceLifeVotingManager.endListsIfNecessary();
        wakeUpAllPlayers();
    }

    public boolean isMidnight() {
        return isTimeBetween(18000, 20000);
    }

    public boolean isSunset() {
        return isTimeBetween(13000, 20000);
    }

    public boolean isTimeBetween(int minTime, int maxTime) {
        if (server == null) return false;
        //? if <= 1.21.11 {
        /*long dayTime = server.overworld().getDayTime() % 24000L;
        *///?} else {
        long dayTime = server.overworld().getOverworldClockTime() % 24000L;
        //?}
        return dayTime >= minTime && dayTime <= maxTime;
    }

    public void tickChunk(ServerLevel level, ChunkPos chunkPos) {
        if (level.dimension() != Level.OVERWORLD || DISABLE_SNOW) {
            return;
        }
        if (currentSession.statusStarted() || SNOW_WHEN_NOT_IN_SESSION.get()) {
            int minX = chunkPos.getMinBlockX();
            int maxX = chunkPos.getMinBlockZ();

            for (int i = 0; i < precipitationTicks; i++) {
                if (rnd.nextDouble() <= chancePerTick) {
                    customPrecipitation(level, level.getBlockRandomPos(minX, 0, maxX, 15));
                }
            }
        }
    }

    public void customPrecipitation(ServerLevel level, BlockPos pos) {
        BlockPos topPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
        BlockPos belowPos = topPos.below();
        Biome biome = level.getBiome(topPos).value();
        if (shouldFreeze(level, belowPos)) {
            level.setBlockAndUpdate(belowPos, Blocks.ICE.defaultBlockState());
        }

        if (shouldSnow(level, topPos)) {
            BlockState state = level.getBlockState(topPos);
            if (currentMaxSnowLayers > 0) {
                if (state.is(Blocks.SNOW)) {
                    int currentLayers = state.getValue(SnowLayerBlock.LAYERS);
                    if (currentLayers < Math.min(currentMaxSnowLayers, 8)) {
                        if (currentLayers == 7) {
                            BlockState newState = Blocks.SNOW_BLOCK.defaultBlockState();
                            level.setBlockAndUpdate(topPos, newState);
                            Block.pushEntitiesUp(state, newState, level, topPos);
                        }
                        else {

                            /*
                                While this would make the overall area more consistent in snow height,
                                brand-new blocks would have a 3 layer difference in accumulation.
                             */
                            //int addLayers = Math.min(3, currentMaxSnowLayers - currentLayers);
                            //int newLayers = Math.min(7, currentLayers + addLayers);
                            //BlockState newState = state.setValue(SnowLayerBlock.LAYERS, newLayers);

                            BlockState newState = state.setValue(SnowLayerBlock.LAYERS, currentLayers + 1);
                            level.setBlockAndUpdate(topPos, newState);
                            Block.pushEntitiesUp(state, newState, level, topPos);
                        }
                    }
                }
                else if (!(level.getBlockState(belowPos).is(Blocks.SNOW_BLOCK) && currentMaxSnowLayers == 8)) {
                    BlockState newState = Blocks.SNOW.defaultBlockState();
                    level.setBlockAndUpdate(topPos, newState);
                    Block.pushEntitiesUp(state, newState, level, topPos);
                }
            }
        }

        //? if <= 1.21 {
        /*Biome.Precipitation precipitation = biome.getPrecipitationAt(belowPos);
        *///?} else {
        Biome.Precipitation precipitation = biome.getPrecipitationAt(belowPos, level.getSeaLevel());
         //?}
        if (precipitation != Biome.Precipitation.NONE) {
            BlockState belowState = level.getBlockState(belowPos);
            belowState.getBlock().handlePrecipitation(belowState, level, belowPos, precipitation);
        }
    }

    private boolean shouldFreeze(ServerLevel level, BlockPos blockPos) {
        boolean darkEnough = level.getBrightness(LightLayer.BLOCK, blockPos) < 10 || !LIGHT_MELTS_SNOW.get();
        int minY = level.getMinY();
        int maxY = level.getMaxY();
        if (blockPos.getY() >= minY && blockPos.getY() < maxY && darkEnough) {
            BlockState blockState = level.getBlockState(blockPos);
            FluidState fluidState = level.getFluidState(blockPos);
            if (fluidState.getType() == Fluids.WATER && blockState.getBlock() instanceof LiquidBlock) {
                boolean middleLiquid = level.isWaterAt(blockPos.west()) && level.isWaterAt(blockPos.east()) && level.isWaterAt(blockPos.north()) && level.isWaterAt(blockPos.south());
                if (!middleLiquid) {
                    return true;
                }
            }
        }
        return false;
    }

    private static final Set<Block> snowReplacableBlocks = Set.of(
        Blocks.SNOW
        //? if <= 1.20.2 {
        /*,Blocks.GRASS
        *///?} else {
        ,Blocks.SHORT_GRASS
        //?}
        ,Blocks.TALL_GRASS
        ,Blocks.DANDELION
        ,Blocks.TORCHFLOWER
        ,Blocks.POPPY
        ,Blocks.BLUE_ORCHID
        ,Blocks.ALLIUM
        ,Blocks.AZURE_BLUET
        ,Blocks.RED_TULIP
        ,Blocks.ORANGE_TULIP
        ,Blocks.WHITE_TULIP
        ,Blocks.PINK_TULIP
        ,Blocks.OXEYE_DAISY
        ,Blocks.CORNFLOWER
        ,Blocks.WITHER_ROSE
        ,Blocks.LILY_OF_THE_VALLEY

        ,Blocks.FERN
        ,Blocks.LARGE_FERN
        ,Blocks.PINK_PETALS
        ,Blocks.DEAD_BUSH
        ,Blocks.SUNFLOWER
        ,Blocks.ROSE_BUSH
        ,Blocks.LILAC
        ,Blocks.PEONY
        ,Blocks.PITCHER_PLANT
        ,Blocks.BROWN_MUSHROOM
        ,Blocks.RED_MUSHROOM

        //? if >= 1.21.5 {
        ,Blocks.LEAF_LITTER
        ,Blocks.BUSH
        ,Blocks.SHORT_DRY_GRASS
        ,Blocks.TALL_DRY_GRASS
        ,Blocks.FIREFLY_BUSH
        ,Blocks.WILDFLOWERS
        //?}
        //? if >= 1.21.4 {
        ,Blocks.CLOSED_EYEBLOSSOM
        ,Blocks.OPEN_EYEBLOSSOM
        //?}
    );

    public static final BlockState snowLayer = Blocks.SNOW.defaultBlockState();
    private boolean shouldSnow(ServerLevel level, BlockPos blockPos) {
        boolean darkEnough = level.getBrightness(LightLayer.BLOCK, blockPos) < 10 || !LIGHT_MELTS_SNOW.get();
        int minY = level.getMinY();
        int maxY = level.getMaxY();
        if (blockPos.getY() >= minY && blockPos.getY() < maxY && darkEnough) {
            BlockState blockState = level.getBlockState(blockPos);
            boolean canSnowOverride = blockState.isAir() ||snowReplacableBlocks.contains(blockState.getBlock());
            if (canSnowOverride && snowLayer.canSurvive(level, blockPos)) {
                return true;
            }
        }
        return false;
    }

    public BlockState transformOverworldBlockState(ServerLevel level, ChunkAccess chunk, BlockPos blockPos, BlockState blockState) {
        if (blockState.hasProperty(BlockStateProperties.SNOWY)) {
            boolean snowAbove = canReplaceWithSnow(level, chunk, blockPos.above(), chunk.getBlockState(blockPos.above()));
            return snowAbove ? blockState.setValue(BlockStateProperties.SNOWY, true) : null;
        }
        if (!canReplaceWithSnow(level, chunk, blockPos, blockState)) {
            boolean upperHalf = blockState.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && blockState.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER;
            boolean lowerHalfReplaced = upperHalf && snowReplacableBlocks.contains(blockState.getBlock()) && chunk.getBlockState(blockPos.below()).is(Blocks.SNOW);
            return lowerHalfReplaced ? air : null;
        }
        return snowLayer;
    }

    private boolean canReplaceWithSnow(ServerLevel level, ChunkAccess chunk, BlockPos blockPos, BlockState blockState) {
        if (blockState.is(Blocks.SNOW) || !snowReplacableBlocks.contains(blockState.getBlock())) {
            return false;
        }
        if (LIGHT_MELTS_SNOW.get() && level.getBrightness(LightLayer.BLOCK, blockPos) >= 10) {
            return false;
        }
        BlockPos belowPos = blockPos.below();
        return canSnowSurviveOn(chunk, chunk.getBlockState(belowPos), belowPos);
    }

    private boolean canSnowSurviveOn(ChunkAccess chunk, BlockState state, BlockPos pos) {
        if (state.is(Blocks.ICE) || state.is(Blocks.BARRIER)) { // CANNOT_SUPPORT_SNOW_LAYER tag
            return false;
        }
        if (state.is(Blocks.HONEY_BLOCK) || state.is(Blocks.SOUL_SAND) || state.is(Blocks.MUD)) { // SUPPORT_OVERRIDE_SNOW_LAYER tag
            return true;
        }
        return Block.isFaceFull(state.getCollisionShape(chunk, pos), Direction.UP);
    }

    public static final BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
    public static final BlockState snowBlock = Blocks.SNOW_BLOCK.defaultBlockState();
    public static final BlockState air = Blocks.AIR.defaultBlockState();
    public static final BlockState froglight = Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState();
    public BlockState transformNetherBlockState(BlockState oldState) {
        if (oldState.is(Blocks.NETHERRACK) ||
                oldState.is(Blocks.BLACKSTONE) ||
                oldState.is(Blocks.BASALT) ||
                oldState.is(Blocks.SOUL_SAND) ||
                oldState.is(Blocks.SOUL_SOIL) ||
                oldState.is(Blocks.CRIMSON_NYLIUM) ||
                oldState.is(Blocks.WARPED_NYLIUM) ||
                oldState.is(Blocks.MAGMA_BLOCK) ||
                oldState.is(Blocks.GRAVEL)) {
            return snowBlock;
        }
        if (oldState.is(Blocks.LAVA)) {
            return blueIce;
        }
        if (oldState.is(Blocks.CRIMSON_FUNGUS) ||
                oldState.is(Blocks.CRIMSON_ROOTS) ||
                oldState.is(Blocks.WARPED_FUNGUS) ||
                oldState.is(Blocks.WARPED_ROOTS) ||
                oldState.is(Blocks.NETHER_SPROUTS)) {
            return air;
        }
        if (oldState.is(Blocks.GLOWSTONE) || oldState.is(Blocks.SHROOMLIGHT)) {
            return froglight;
        }
        return null;
    }

    @Override
    public String getTeamForPlayer(ServerPlayer player) {
        if (NiceLifeVotingManager.naughtyListMembers.contains(player.getUUID())) {
            return NiceLifeVotingManager.NAUGHTY_LIST_TEAM;
        }
        if (NiceLifeVotingManager.niceListMembers.contains(player.getUUID())) {
            return NiceLifeVotingManager.NICE_LIST_TEAM;
        }

        return super.getTeamForPlayer(player);
    }

    @Override
    public boolean isAllowedToAttack(ServerPlayer attacker, ServerPlayer victim, boolean allowSelfDefense) {
        if (NiceLifeVotingManager.niceListMembers.contains(victim.getUUID())) {
            return false;
        }
        if (NiceLifeVotingManager.naughtyListMembers.contains(victim.getUUID())) {
            return true;
        }
        return super.isAllowedToAttack(attacker, victim, allowSelfDefense);
    }

    @Override
    public void onPlayerDeath(ServerPlayer player, DamageSource source) {
        super.onPlayerDeath(player, source);
        player.removeTag("naughty_list");
        NiceLifeVotingManager.naughtyListMembers.remove(player.getUUID());
        if (((IPlayer) player).ls$isDead()) {
            player.removeTag("nice_list");
            NiceLifeVotingManager.niceListMembers.remove(player.getUUID());
        }
        reloadPlayerTeam(player);
    }
}
