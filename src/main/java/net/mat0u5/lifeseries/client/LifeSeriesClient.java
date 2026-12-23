package net.mat0u5.lifeseries.client;

import com.google.auto.service.AutoService;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.config.ClientConfig;
import net.mat0u5.lifeseries.compatibilities.CompatibilityManager;
import net.mat0u5.lifeseries.client.features.LifeSkinsClient;
import net.mat0u5.lifeseries.client.features.abilities.AbilitiesClient;
import net.mat0u5.lifeseries.client.network.LifeSeriesNetworkHandlerClient;
import net.mat0u5.lifeseries.client.registries.ClientRegistries;
import net.mat0u5.lifeseries.client.render.TextHud;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.wildlife.morph.MorphManager;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.Wildcards;
import net.mat0u5.lifeseries.seasons.session.SessionStatus;
import net.mat0u5.lifeseries.client.utils.ClientSounds;
import net.mat0u5.lifeseries.utils.interfaces.LifeSeriesClientAccessor;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.matlib.MatLib;
import net.mat0u5.matlib.client.config.ClientConfigManager;
import net.mat0u5.matlib.client.events.ClientPackSourceEvents;
import net.mat0u5.matlib.client.services.MultiplatformClientModInitializer;
import net.mat0u5.matlib.client.utils.SharedClientInfo;
import net.mat0u5.matlib.utils.other.ModBuiltInPacks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

import java.util.*;

import net.mat0u5.lifeseries.client.compatibilities.EMFCompatibility;

@AutoService(MultiplatformClientModInitializer.class)
public class LifeSeriesClient implements MultiplatformClientModInitializer, LifeSeriesClientAccessor {

    public static Seasons clientCurrentSeason = LifeSeries.DEFAULT_SEASON;
    public static SessionStatus clientSessionStatus = SessionStatus.NOT_STARTED;
    public static List<Wildcards> clientActiveWildcards = new ArrayList<>();
    public static long TIME_DILATION_TIMESTAMP = 0;
    public static long SUPERPOWER_COOLDOWN_TIMESTAMP = 0;
    public static long MIMICRY_COOLDOWN_TIMESTAMP = 0;
    public static long CURSE_SLIDING = 0;
    public static boolean NICELIFE_SNOWY_NETHER = true;
    public static boolean NICELIFE_DISABLE_SNOW = false;
    public static boolean SERVER_MINIMAL_ARMOR = false;
    public static boolean RECEIVED_SNOWY_NETHER = false;
    public static boolean RECEIVED_SERVER_MINIMAL_ARMOR = false;
    public static boolean BOOGEYMAN_HEARTBEAT = false;

    public static Map<String, String> playerDisguiseNames = new HashMap<>();
    public static Map<UUID, UUID> playerDisguiseUUIDs = new HashMap<>();
    public static Map<UUID, Long> invisiblePlayers = new HashMap<>();

    public static boolean isInvisible(UUID uuid) {
        Long time = invisiblePlayers.get(uuid);
        return time != null && (time == -1 || time > System.currentTimeMillis());
    }

    public static int snailAir = 300;
    public static long snailAirTimestamp = 0;
    public static boolean preventGliding = false;
    public static long sessionTime = 0;
    public static long sessionTimeLastUpdated = 0;

    public static String limitedLifeTimerColor = "";
    public static long limitedLifeTimeLastUpdated = 0;
    public static long limitedLifeLives = 0;
    public static Component sideTitle = null;
    public static boolean hideSleepDarkness = false;
    public static Vec3 skyColor = null;
    public static boolean skyColorSetMode = false;
    public static Vec3 fogColor = null;
    public static boolean fogColorSetMode = false;
    public static Vec3 cloudColor = null;
    public static boolean cloudColorSetMode = false;
    public static Vec3 cachedFogRenderColor = null;
    public static boolean isAdmin = false;
    public static boolean tripleJumpActive = false;
    public static boolean modDisabledServerSide = false;
    public static String teamColor = null;
    public static String teamName = null;
    public static List<String> lvl1ClampedEnchants = new ArrayList<>();
    public static boolean powerInvisParticles = true;
    public static int powerTripleJumpCount = 3;
    public static List<String> nonSleepingPlayers = new ArrayList<>();
    public static long nonSleepingPlayersTimestamp = 0;
    public static Map<String, Integer> liveVoting = new HashMap<>();
    public static long liveVotingTimestamp = 0;
    public static boolean liveVotingEnabled = false;

    public static ClientConfig clientConfig;

    //Config
    public static boolean COLORBLIND_SUPPORT = false;
    public static boolean SESSION_TIMER = false;
    public static boolean DISABLE_CUSTOM_SHADERS = false;
    public static boolean TAB_LIST_SHOW_EXACT_LIVES = false;
    public static String RUN_COMMAND = "lifeseries config";
    public static boolean COLORED_HEARTS = false;
    public static boolean HARDCORE_HEARTS_LAST_LIFE = true;
    public static boolean HARDCORE_HEARTS_ALL_LIVES = false;
    public static int TAB_LIST_LIVES_CUTOFF = 4;
    public static boolean FIX_SIZECHANGING_BUGS = false;
    public static float SIZESHIFTING_CHANGE = 0;
    public static double TEXT_HUD_SCALE = 1.0;
    public static boolean NICE_LIFE_LESS_SNOW = true;
    public static boolean LIMITED_LIFE_ACTIONBAR_TIME = false;

    public static boolean isReplay = false;

    @Override
    public void onRegister() {
        ClientRegistries.register();
        LifeSeries.setClientAccessor(new LifeSeriesClient());
        ClientPackSourceEvents.GATHER_PACKS.register(() -> List.of(
                new ModBuiltInPacks.PackDef(IdentifierHelper.lifeseries("lifeseries"),   Component.literal("Main Life Series Resourcepack"), true)
                ,new ModBuiltInPacks.PackDef(IdentifierHelper.lifeseries("minimal_armor"), Component.literal("Minimal Armor Resourcepack"),   false)
                ,new ModBuiltInPacks.PackDef(IdentifierHelper.lifeseries("nicelife"),     Component.literal("Nice Life Resourcepack"),        false)
        ));

    }

    @Override
    public void onInitializeClient() {
        LifeSeries.LOGGER.info("Initializing Life Series Client [{} {} ({})] with MatLib [{}]...", MatLib.platform().loader().name(), MatLib.platform().mcVersion(), LifeSeries.MOD_VERSION, MatLib.MOD_VERSION);

        clientConfig = new ClientConfig();
        ClientConfigManager.registerConfig(clientConfig);
        if (CompatibilityManager.emfLoaded()) {
            try {
                EMFCompatibility.register();
            }
            catch (Throwable e) {
                LifeSeries.LOGGER.error("Failed to register EMF animation hook", e);
            }
        }
    }

    @Override
    public boolean isReplay() {
        return isReplay;
    }

    @Override
    public Seasons getCurrentSeason() {
        return clientCurrentSeason;
    }

    @Override
    public List<Wildcards> getActiveWildcards() {
        return clientActiveWildcards;
    }

    @Override
    public boolean isDisabledServerSide() {
        return modDisabledServerSide;
    }


    public static void reloadConfig() {
        COLORBLIND_SUPPORT = clientConfig.COLORBLIND_SUPPORT.get();
        SESSION_TIMER = clientConfig.SESSION_TIMER.get();
        DISABLE_CUSTOM_SHADERS = clientConfig.DISABLE_CUSTOM_SHADERS.get();
        RUN_COMMAND = clientConfig.RUN_COMMAND.get();
        if (RUN_COMMAND.startsWith("/")) {
            RUN_COMMAND = RUN_COMMAND.substring(1);
        }
        COLORED_HEARTS = clientConfig.COLORED_HEARTS.get();
        HARDCORE_HEARTS_LAST_LIFE = clientConfig.HARDCORE_HEARTS_LAST_LIFE.get();
        HARDCORE_HEARTS_ALL_LIVES = clientConfig.HARDCORE_HEARTS_ALL_LIVES.get();

        TEXT_HUD_SCALE = clientConfig.TEXT_HUD_SCALE.get();

        NICE_LIFE_LESS_SNOW = clientConfig.NICE_LIFE_LESS_SNOW.get();
        LIMITED_LIFE_ACTIONBAR_TIME = clientConfig.LIMITED_LIFE_ACTIONBAR_TIME.get();

        if (SharedClientInfo.getHandshakeStatus().hasReceived(LifeSeries.MOD_ID)) {
            LifeSeriesNetworkHandlerClient.sendUpdatePackets();
        }
    }

    public static void resetClientData() {
        clientCurrentSeason = Seasons.UNASSIGNED;
        clientSessionStatus = SessionStatus.NOT_STARTED;
        clientActiveWildcards = new ArrayList<>();
        TIME_DILATION_TIMESTAMP = 0;
        SUPERPOWER_COOLDOWN_TIMESTAMP = 0;
        MIMICRY_COOLDOWN_TIMESTAMP = 0;
        CURSE_SLIDING = 0;
        NICELIFE_SNOWY_NETHER = true;
        NICELIFE_DISABLE_SNOW = false;
        SERVER_MINIMAL_ARMOR = false;
        RECEIVED_SNOWY_NETHER = false;
        RECEIVED_SERVER_MINIMAL_ARMOR = false;
        BOOGEYMAN_HEARTBEAT = false;
        ClientSounds.resetSoundBehaviors();


        playerDisguiseNames = new HashMap<>();
        playerDisguiseUUIDs = new HashMap<>();
        invisiblePlayers = new HashMap<>();
        snailAir = 300;
        snailAirTimestamp = 0;
        preventGliding = false;
        sessionTime = 0;
        sessionTimeLastUpdated = 0;

        limitedLifeTimerColor = "";
        limitedLifeTimeLastUpdated = 0;
        limitedLifeLives = 0;
        sideTitle = null;
        TextHud.sideTitleRemainTicks = 0;

        skyColor = null;
        skyColorSetMode = false;
        fogColor = null;
        fogColorSetMode = false;
        cloudColor = null;
        cloudColorSetMode = false;
        isAdmin = false;
        tripleJumpActive = false;
        modDisabledServerSide = false;
        teamColor = null;
        teamName = null;
        lvl1ClampedEnchants = new ArrayList<>();
        powerInvisParticles = true;
        powerTripleJumpCount = 3;
        nonSleepingPlayers = new ArrayList<>();
        nonSleepingPlayersTimestamp = 0;
        liveVoting = new HashMap<>();
        liveVotingTimestamp = 0;
        liveVotingEnabled = false;

        MorphManager.resetMorphs();
        AbilitiesClient.reset();
        LifeSkinsClient.reset();
    }
}
