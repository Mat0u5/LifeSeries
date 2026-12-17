package net.mat0u5.lifeseries.seasons.session;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.events.Events;
import net.mat0u5.lifeseries.mixin.MobEffectInstanceAccessor;
import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.limitedlife.LimitedLife;
import net.mat0u5.lifeseries.utils.enums.SessionTimerStates;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.lifeseries.utils.world.DatapackIntegration;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.utils.other.Time;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;

import java.util.*;

import static net.mat0u5.lifeseries.LifeSeries.*;

public class Session {
    public Map<UUID, Integer> playerNaturalDeathLog = new HashMap<>();
    private List<SessionAction> activeActions = new ArrayList<>();
    public List<UUID> displayTimer = new ArrayList<>();
    public static final int NATURAL_DEATH_LOG_MAX = 2400;
    public static final Time DISPLAY_TIMER_INTERVAL = Time.ticks(5);
    public static final Time TAB_LIST_INTERVAL = Time.ticks(20);
    public static final ConfigRef<Boolean> TICK_FREEZE_NOT_IN_SESSION = ConfigRef.of(() -> LifeSeries.seasonConfig.TICK_FREEZE_NOT_IN_SESSION);
    public static final ConfigRef<Boolean> WORLDBORDER_OUTSIDE_TELEPORT = ConfigRef.of(() -> LifeSeries.seasonConfig.WORLDBORDER_OUTSIDE_TELEPORT);
    public static final ConfigRef<Boolean> SESSION_START_COUNTDOWN = ConfigRef.of(() -> LifeSeries.seasonConfig.SESSION_START_COUNTDOWN);

    private Time timer = Time.zero();
    private Time sessionLength = Time.nullTime();
    private Time passedTime = Time.zero();
    private Time fullPassedTime = Time.zero();
    public List<Time[]> sessionPauses = new ArrayList<>();
    private boolean finale = false;

    private SessionStatus status = SessionStatus.NOT_STARTED;
    private int sessionStartInProgress = 0;

    SessionAction endWarning1 = new SessionAction.Invisible(Time.minutes(-5), "Session end 5 minute warning") {
        @Override
        public void trigger() {
            PlayerUtils.broadcastMessage(ModifiableText.SESSION_WARNING_5MIN.get());
        }
    };
    SessionAction endWarning2 = new SessionAction.Invisible(Time.minutes(-30), "Session end 30 minute warning") {
        @Override
        public void trigger() {
            PlayerUtils.broadcastMessage(ModifiableText.SESSION_WARNING_30MIN.get());
        }
    };
    SessionAction actionInfoAction = new SessionAction.Invisible(Time.seconds(7), "Show session actions") {
        @Override
        public void trigger() {
            showActionInfo();
        }
    };

    public boolean sessionStartFinale() {
        updateSessionLength();
        finale = true;
        setSessionLength(Time.infinite());
        return sessionStart();
    }

    public boolean sessionStart() {
        if (!canStartSession()) return false;
        clearSessionActions();
        if (!currentSeason.sessionStart()) return false;
        if (sessionStartInProgress > 0) return false;
        if (!SESSION_START_COUNTDOWN.get()) {
            startSession();
        }
        else {
            sessionStartInProgress = 150;
            PlayerUtils.sendTitleToPlayers(PlayerUtils.getAllPlayers(), ModifiableText.COUNTDOWN_COLOR_3.get(), 15, 35, 15);
            TaskScheduler.schedulePriorityTask(50, () -> {
                PlayerUtils.sendTitleToPlayers(PlayerUtils.getAllPlayers(), ModifiableText.COUNTDOWN_COLOR_2.get(), 15, 35, 15);
            });
            TaskScheduler.schedulePriorityTask(100, () -> {
                PlayerUtils.sendTitleToPlayers(PlayerUtils.getAllPlayers(), ModifiableText.COUNTDOWN_COLOR_1.get(), 15, 35, 15);
            });
            TaskScheduler.schedulePriorityTask(150, () -> {
                PlayerUtils.sendTitleToPlayers(PlayerUtils.getAllPlayers(), ModifiableText.SESSION_START_TITLE.get(), 15, 35, 15);
                startSession();
            });
            checkTickFreeze();
        }
        return true;
    }

    private void startSession() {
        changeStatus(SessionStatus.STARTED);
        passedTime = Time.zero();
        fullPassedTime = Time.zero();
        updateSessionLength();
        DatapackIntegration.setSessionTimePassed(getPassedTime());
        if (!sessionLength.isInfinite()) {
            PlayerUtils.broadcastMessage(ModifiableText.SESSION_STARTED.get(sessionLength.formatLong()));
        }
        else {
            PlayerUtils.broadcastMessage(ModifiableText.SESSION_STARTED_INFINITE.get());
        }

        addSessionActionIfTime(endWarning1);
        addSessionActionIfTime(endWarning2);
        addSessionAction(actionInfoAction);

        SessionTranscript.sessionStart();
        SessionTranscript.logPlayers();
    }

    public void resetPassedTime() {
        passedTime = Time.zero();
        fullPassedTime = Time.zero();
    }

    public void clearSessionActions() {
        activeActions.clear();
    }

    public List<SessionAction> getSessionActions() {
        return activeActions;
    }

    public void addSessionAction(SessionAction action) {
        activeActions.add(action);
    }

    public void addSessionActionIfTime(SessionAction action) {
        if (action.shouldTrigger()) return;
        addSessionAction(action);
    }

    public void sessionEnd() {
        SessionTranscript.sessionEnd();
        if (status != SessionStatus.FINISHED && status != SessionStatus.NOT_STARTED) {
            SessionTranscript.onSessionEnd();
            PlayerUtils.broadcastMessage(ModifiableText.SESSION_ENDED.get());
        }
        changeStatus(SessionStatus.FINISHED);
        passedTime = Time.zero();
        fullPassedTime = Time.zero();
        DatapackIntegration.setSessionTimePassed(getPassedTime());
        currentSeason.sessionEnd();
        discardQueuedPauses();
        if (isFinale()) {
            this.finale = false;
            loadSessionLength();
        }
    }

    public void sessionPause() {
        if (statusPaused()) {
            PlayerUtils.broadcastMessage(ModifiableText.SESSION_UNPAUSING.get());
            changeStatus(SessionStatus.STARTED);
            if (isInQueuedPause()) {
                discardCurrentQueuedPause();
            }
        }
        else {
            PlayerUtils.broadcastMessage(ModifiableText.SESSION_PAUSED.get());
            changeStatus(SessionStatus.PAUSED);
        }
    }

    public boolean canStartSession() {
        if (!validTime()) return false;
        if (statusStarted()) return false;
        return !statusPaused();
    }

    public void passTime(Time time) {
        passedTime.add(time);
        fullPassedTime.add(time);
    }

    public void setSessionLength(Time time) {
        sessionLength = time;
        updateSessionLength();
    }

    public boolean isInfiniteSession() {
        return sessionLength.isInfinite();
    }
    public boolean isFinale() {
        return finale;
    }

    public void addSessionLength(Time time) {
        sessionLength.add(time);
        updateSessionLength();
    }

    public void loadSessionLength() {
        String configLength = LifeSeries.getMainConfig().getOrCreateProperty("session_length", String.valueOf(Time.hours(2).getTicks()));
        if (configLength.equalsIgnoreCase("infinite")) {
            currentSession.setSessionLength(Time.infinite());
            return;
        }
        try {
            currentSession.setSessionLength(Time.ticks(Integer.parseInt(configLength)));
        }catch (Exception e) {}
    }

    public void updateSessionLength() {
        if (!isFinale()) {
            LifeSeries.getMainConfig().setProperty("session_length", isInfiniteSession() ? "infinite" : String.valueOf(sessionLength.getTicks()));
        }
        DatapackIntegration.setSessionLength(sessionLength);
    }


    public void removeSessionLength(Time time) {
        addSessionLength(time.copy().multiply(-1));
    }

    public String getRemainingTimeStr() {
        if (!sessionLength.isPresent()) return "";
        return getRemainingTime().formatLong();
    }

    public Time getPassedTime() {
        return passedTime.copy();
    }

    public Time getSessionLength() {
        return sessionLength.copy();
    }

    public Time getRemainingTime() {
        return sessionLength.diff(passedTime);
    }

    public double progress() {
        if (!validTime() || sessionLength.isInfinite()) return 0;
        return (double) passedTime.getMillis() / (double) sessionLength.getMillis();
    }

    public double progress(Time offset) {
        if (!validTime() || sessionLength.isInfinite()) return 0;
        return ((double) passedTime.getMillis() - offset.getMillis()) / ((double) sessionLength.getMillis() - offset.getMillis());
    }

    public boolean validTime() {
        return sessionLength.isPresent();
    }

    public boolean isInDisplayTimer(ServerPlayer player) {
        return displayTimer.contains(player.getUUID());
    }

    public void addToDisplayTimer(ServerPlayer player) {
        displayTimer.add(player.getUUID());
    }

    public void removeFromDisplayTimer(ServerPlayer player) {
        if (!displayTimer.contains(player.getUUID())) return;
        displayTimer.remove(player.getUUID());
    }

    public void queuePause(Time pauseAt, Time pauseLength) {
        Time[] pauseEntry = new Time[2];
        pauseEntry[0] = pauseAt;
        pauseEntry[1] = pauseLength;
        sessionPauses.add(pauseEntry);
    }

    public boolean isInQueuedPause() {
        for (int i = 0; i < sessionPauses.size(); i++) {
            Time[] pauseEntry = sessionPauses.get(i);
            Time startPause = pauseEntry[0];
            Time pauseLength = pauseEntry[1];
            Time endPause = startPause.copy().add(pauseLength);
            if (fullPassedTime.isLargerThan(startPause) && fullPassedTime.isSmallerThan(endPause)) {
                return true;
            }
        }
        return false;
    }

    public void discardCurrentQueuedPause() {
        sessionPauses.removeIf(pauseEntry -> {
            Time startPause = pauseEntry[0];
            Time pauseLength = pauseEntry[1];
            Time endPause = startPause.copy().add(pauseLength);
            return fullPassedTime.isLargerThan(startPause) && fullPassedTime.isSmallerThan(endPause);
        });
    }

    public void discardQueuedPauses() {
        sessionPauses.removeIf(pauseEntry -> {
            Time startPause = pauseEntry[0];
            Time pauseLength = pauseEntry[1];
            Time endPause = startPause.copy().add(pauseLength);
            return fullPassedTime.isLargerThan(endPause);
        });
    }

    public void discardAllQueuedPauses() {
        if (isInQueuedPause()) {
            sessionPause();
        }
        sessionPauses.clear();
    }

    public void tick(MinecraftServer server) {
        if (sessionStartInProgress > 0) sessionStartInProgress--;

        if (statusPaused()) {
            //? if < 1.20.3 {
            /*float tickRate = 20;
             *///?} else {
            float tickRate = server.tickRateManager().tickrate();
            //?}
            if (tickRate == 20) {
                fullPassedTime.tick();
            }
            else {
                fullPassedTime.add((long)((20.0/tickRate)*Time.CONVERT_TICKS));
            }
        }
        discardQueuedPauses();
        boolean inQueuedPause = isInQueuedPause();
        if ((statusStarted() && inQueuedPause) || (statusPaused() && !inQueuedPause)) {
            sessionPause();
        }


        timer.tick();
        if (timer.isMultipleOf(DISPLAY_TIMER_INTERVAL)) {
            displayTimers(server);
            for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
                SimplePackets.SESSION_STATUS.sendToClient(status.getName(), player);
            }
            //? if <= 1.20.3 {
            /*for (MobEffect effect : blacklist.getBannedEffects()) {
             *///?} else {
            for (Holder<MobEffect> effect : blacklist.getBannedEffects()) {
                //?}
                for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
                    if (player.hasEffect(effect)) {
                        MobEffectInstance actualEffect = player.getEffect(effect);
                        if (actualEffect != null) {
                            if (!actualEffect.isAmbient() && !actualEffect.showIcon() && !actualEffect.isVisible()) continue;
                        }
                        player.removeEffect(effect);
                    }
                }
            }
            //? if <= 1.20.3 {
            /*for (MobEffect effect : blacklist.getClampedEffects()) {
             *///?} else {
            for (Holder<MobEffect> effect : blacklist.getClampedEffects()) {
                //?}
                for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
                    if (player.hasEffect(effect)) {
                        MobEffectInstance actualEffect = player.getEffect(effect);
                        if (actualEffect != null && actualEffect.getAmplifier() > 0 && actualEffect instanceof MobEffectInstanceAccessor accessor) {
                            player.removeEffect(effect);
                            accessor.ls$setAmplifier(1);
                            player.addEffect(actualEffect);
                        }
                    }
                }
            }
        }
        if (timer.isMultipleOf(TAB_LIST_INTERVAL)) {
            Events.updatePlayerListsNextTick = true;
        }

        if (playerNaturalDeathLog != null && !playerNaturalDeathLog.isEmpty()) {
            int currentTime = server.getTickCount();
            List<UUID> removeQueue = new ArrayList<>();
            for (Map.Entry<UUID, Integer> entry : playerNaturalDeathLog.entrySet()) {
                int tickDiff = currentTime - entry.getValue();
                if (tickDiff >= NATURAL_DEATH_LOG_MAX) {
                    removeQueue.add(entry.getKey());
                }
            }
            if (!removeQueue.isEmpty()) {
                removeQueue.forEach(playerNaturalDeathLog::remove);
            }
        }
        for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
            if (player.isSpectator()) continue;
            checkPlayerPosition(player);
        }

        //? if >= 1.20.3 {
        if (server.tickRateManager().isFrozen()) return;
        //?}
        if (!validTime()) return;
        if (!statusStarted()) return;
        tickSessionOn(server);
        currentSeason.tickSessionOn(server);
    }

    public void tickSessionOn(MinecraftServer server) {
        //? if < 1.20.3 {
        /*float tickRate = 20;
        *///?} else {
        float tickRate = server.tickRateManager().tickrate();
        //?}
        if (tickRate == 20) {
            passedTime.tick();
        }
        else {
            passedTime.add((long)((20.0/tickRate)*Time.CONVERT_TICKS));
        }
        fullPassedTime = passedTime.copy();
        DatapackIntegration.setSessionTimePassed(getPassedTime());

        if (passedTime.isLargerThan(sessionLength)) {
            sessionEnd();
        }

        //Actions
        if (activeActions == null) return;
        if (activeActions.isEmpty()) return;
        List<SessionAction> remaining = new ArrayList<>();
        for (SessionAction action : activeActions) {
            boolean triggered = action.tick();
            if (!triggered) {
                remaining.add(action);
            }
        }
        activeActions = remaining;
    }

    private record DimensionPosition(ResourceKey<Level> dimension, Vec3 pos) {}
    private Map<UUID, DimensionPosition> lastNonBorderPositions = new HashMap<>();
    public boolean checkPlayerPosition(ServerPlayer player) {
        if (!WORLDBORDER_OUTSIDE_TELEPORT.get()) return false;
        ServerLevel level = ((IPlayer) player).ls$getServerLevel();
        WorldBorder border = level.getWorldBorder();
        double playerSize = player.getBoundingBox().getXsize()/2;
        double minX = Math.floor(border.getMinX()) + playerSize;
        double maxX = Math.ceil(border.getMaxX()) - playerSize;
        double minZ = Math.floor(border.getMinZ()) + playerSize;
        double maxZ = Math.ceil(border.getMaxZ()) - playerSize;

        double playerX = player.getX();
        double playerZ = player.getZ();

        UUID uuid = player.getUUID();

        if (playerX < minX || playerX > maxX || playerZ < minZ || playerZ > maxZ) {
            DimensionPosition last = lastNonBorderPositions.get(uuid);
            if (last != null && last.dimension() == level.dimension()) {
                Vec3 pos = last.pos();
                if (!(pos.x < minX || pos.x > maxX || pos.z < minZ || pos.z > maxZ)) {
                    PlayerUtils.teleport(player, pos);
                    return true;
                }
            }

            // Clamp player position inside the border
            double clampedX = OtherUtils.clamp(playerX, minX, maxX);
            double clampedZ = OtherUtils.clamp(playerZ, minZ, maxZ);

            // Teleport player inside the world border
            PlayerUtils.teleport(player, clampedX, player.getY(), clampedZ);
            return true;
        }
        lastNonBorderPositions.put(uuid, new DimensionPosition(level.dimension(), player.position()));
        return false;
    }

    public static final Map<UUID, Integer> skipTimer = new HashMap<>();
    public void displayTimers(MinecraftServer server) {
        if (currentSeason instanceof LimitedLife limitedLife) {
            limitedLife.displayTimers(server);
            return;
        }

        Component message = Component.empty();
        if (statusNotStarted()) {
            message = ModifiableText.SESSION_TIMER_DISPLAY_NOTSTARTED.get();
        }
        else if (statusStarted()) {
            if (!sessionLength.isInfinite()) {
                message = ModifiableText.SESSION_TIMER_DISPLAY.get(getRemainingTimeStr());
            }
            else {
                message = ModifiableText.SESSION_TIMER_DISPLAY_STARTED.get();
            }
        }
        else if (statusPaused()) {
            message = ModifiableText.SESSION_TIMER_DISPLAY_PAUSE.get();
        }
        else if (statusFinished()) {
            message = ModifiableText.SESSION_TIMER_DISPLAY_END.get();
        }

        for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
            UUID uuid = player.getUUID();
            if (displayTimer.contains(player.getUUID())) {
                if (skipTimer.containsKey(uuid)) {
                    int value = skipTimer.get(uuid);
                    value--;
                    if (value > 0) skipTimer.put(uuid, value);
                    else skipTimer.remove(uuid);
                    continue;
                }

                if (!LifeSeriesNetworkHandlerServer.wasHandshakeSuccessful(player)) {
                    ((IPlayer) player).ls$message(message, true);
                }
            }
            if (LifeSeriesNetworkHandlerServer.wasHandshakeSuccessful(player)) {
                long timestamp = SessionTimerStates.OFF.getValue();
                if (statusNotStarted()) timestamp = SessionTimerStates.NOT_STARTED.getValue();
                else if (statusPaused()) timestamp = SessionTimerStates.PAUSED.getValue();
                else if (statusFinished()) timestamp = SessionTimerStates.ENDED.getValue();
                else if (isInfiniteSession()) timestamp = SessionTimerStates.INFINITE.getValue();
                else if (sessionLength.isPresent()) {
                    Time remainingTime = getRemainingTime();
                    timestamp = Time.now().add(remainingTime).getMillis();
                }
                if (timestamp != SessionTimerStates.OFF.getValue()) {
                    SimplePackets.SESSION_TIMER.sendToClient(timestamp, player);
                }
            }
        }
    }

    public void showActionInfo() {
        if (getSessionActions().isEmpty()) return;
        List<SessionAction> actions = new ArrayList<>(getSessionActions());
        actions.sort(Comparator.comparingInt(action -> action.getTriggerTime().getTicks()));
        List<Component> messages = new ArrayList<>();
        for (SessionAction action : actions) {
            if (!action.visible) continue;
            String actionMessage = action.sessionMessage;
            if (actionMessage == null) continue;
            if (actionMessage.isEmpty()) continue;
            if (messages.isEmpty()) {
                messages.add(ModifiableText.SESSION_ACTIONS.get());
            }
            messages.add(ModifiableText.SESSION_ACTION_ENTRY_LONG.get(actionMessage, action.getTriggerTime().formatLong()));
        }

        messages.forEach(PlayerUtils::broadcastMessageToAdmins);
    }

    public boolean statusStarted() {
        return status == SessionStatus.STARTED;
    }

    public boolean statusPaused() {
        return status == SessionStatus.PAUSED;
    }

    public boolean statusFinished() {
        return status == SessionStatus.FINISHED;
    }

    public boolean statusNotStarted() {
        return status == SessionStatus.NOT_STARTED;
    }

    public void changeStatus(SessionStatus newStatus) {
        SessionStatus prevStatus = status;
        status = newStatus;
        currentSeason.sessionChangeStatus(status);
        checkTickFreeze();
        DatapackIntegration.changeSessionStatus(prevStatus, newStatus);
    }

    public void checkTickFreeze() {
        if (!TICK_FREEZE_NOT_IN_SESSION.get()) return;
        boolean frozen = status != SessionStatus.STARTED && sessionStartInProgress <= 0;
        OtherUtils.setFreezeGame(frozen);
    }
}
