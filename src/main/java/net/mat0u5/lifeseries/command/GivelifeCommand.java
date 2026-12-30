package net.mat0u5.lifeseries.command;

import com.mojang.brigadier.CommandDispatcher;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.command.manager.CustomCommand;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.seasons.season.Season;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.doublelife.DoubleLife;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility;
import net.mat0u5.lifeseries.seasons.season.limitedlife.LimitedLife;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.world.AnimationUtils;
import net.mat0u5.matlib.utils.other.ActionText;
import net.mat0u5.matlib.utils.other.TextUtils;
import net.mat0u5.matlib.utils.other.Time;
import net.mat0u5.matlib.utils.player.PlayerReference;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static net.mat0u5.lifeseries.LifeSeries.*;

public class GivelifeCommand extends CustomCommand {

    private Map<UUID, Map<UUID, Long>> soulmateGivelifeRequests = new HashMap<>();

    @Override
    public boolean isAllowed() {
        return seasonConfig.GIVELIFE_COMMAND_ENABLED.get();
    }

    @Override
    public Component getBannedText() {
        return Component.nullToEmpty("This command is only available when the givelife command has been enabled in the Life Series config.");
    }

    public List<String> getAdminCommands() {
        return List.of("givelife");
    }

    public List<String> getNonAdminCommands() {
        return List.of("givelife");
    }

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            literal("givelife")
                .then(argument("player", EntityArgument.player())
                    .executes(context -> giftLife(context.getSource(), EntityArgument.getPlayer(context, "player")))
                )
        );
    }

    public int giftLife(CommandSourceStack source, ServerPlayer target) {
        if (checkBanned(source)) return -1;

        final ServerPlayer self = source.getPlayer();
        if (self == null) return -1;
        if (target == null) return -1;

        if (((IPlayer) self).ls$isDead()) {
            sendCommandFailure(source, ModifiableText.GIVELIFE_ERROR_NONE.get());
            return -1;
        }
        boolean isRevive = ((IPlayer) target).ls$isDead();
        if (((IPlayer) target).ls$isWatcher()) {
            sendCommandFailure(source, ModifiableText.PLAYER_ERROR_WATCHER.get());
            return -1;
        }
        if (!Season.GIVELIFE_CAN_REVIVE.get() && isRevive) {
            sendCommandFailure(source, ModifiableText.PLAYER_ERROR_DEAD.get());
            return -1;
        }
        if (target == self) {
            sendCommandFailure(source, ModifiableText.GIVELIFE_ERROR_SELF.get());
            return -1;
        }

        if (SummonAbility.shouldShareLives(self, target)) {
            sendCommandFailure(source, ModifiableText.GIVELIFE_ERROR_SOULMATE.get());
            return -1;
        }

        int giveAmount = 1;
        if (LifeSeries.isSeason(Seasons.LIMITED_LIFE)) {
            giveAmount = -LimitedLife.NEW_DEATH_NORMAL.getSeconds();
        }

        Integer currentLives = ((IPlayer) self).ls$getLives();
        if (currentLives == null || currentLives <= giveAmount) {
            sendCommandFailure(source, ModifiableText.GIVELIFE_ERROR_NOT_ENOUGH.get());
            return -1;
        }
        Integer targetLives = ((IPlayer) target).ls$getLives();
        if (targetLives == null || targetLives >= currentSeason.GIVELIFE_MAX_LIVES.get()) {
            sendCommandFailure(source, ModifiableText.GIVELIFE_ERROR_TOO_MANY.get());
            return -1;
        }
        if (currentSeason instanceof DoubleLife doubleLife && doubleLife.SOULBOUND_LIVES.get()) {
            ServerPlayer soulmate = doubleLife.getSoulmate(self);
            if (soulmate != null) {
                if (soulmate.equals(target)) {
                    sendCommandFailure(source, ModifiableText.GIVELIFE_ERROR_SOULMATE.get());
                    return -1;
                }
                boolean success = doubleLifeGiveLife(source, self, soulmate, target);
                if (!success) {
                    return -1;
                }
            }
        }

        Component currentPlayerName = self.getDisplayName();
        ((IPlayer) self).ls$addLives(-giveAmount);
        livesManager.addToLivesNoUpdate(target, giveAmount);
        AnimationUtils.playTotemAnimation(self);
        PlayerReference ref = PlayerReference.of(target);
        TaskScheduler.scheduleTask(Time.seconds(2), () -> livesManager.receiveLifeFromOtherPlayer(currentPlayerName, ref.get(), isRevive));

        if (currentSeason instanceof DoubleLife doubleLife) {
            doubleLife.syncSoulboundLives(self);
        }

        return 1;
    }

    public boolean doubleLifeGiveLife(CommandSourceStack source, ServerPlayer self, ServerPlayer soulmate, ServerPlayer target) {
        // Check if there already is a request from the soulmate for this target.
        Map<UUID, Long> soulmateRequest = soulmateGivelifeRequests.get(soulmate.getUUID());
        if (soulmateRequest != null) {
            for (Map.Entry<UUID, Long> entry : soulmateRequest.entrySet()) {
                UUID soulmateRequestTarget = entry.getKey();
                long requestTime = entry.getValue();
                if (soulmateRequestTarget.equals(target.getUUID()) && (System.currentTimeMillis() - requestTime <= 60000)) {
                    // If the soulmate already requested a life for this target within the last 60s, give the life.
                    soulmateRequest.remove(soulmateRequestTarget);
                    return true;
                }
            }
        }

        // Add the request for this player
        if (soulmateGivelifeRequests.containsKey(self.getUUID())) {
            soulmateGivelifeRequests.get(self.getUUID()).put(target.getUUID(), System.currentTimeMillis());
        }
        else {
            Map<UUID, Long> request = new HashMap<>();
            request.put(target.getUUID(), System.currentTimeMillis());
            soulmateGivelifeRequests.put(self.getUUID(), request);
        }
        sendCommandFeedbackQuiet(source, ModifiableText.GIVELIFE_DOUBLELIFE_INFO.get());
        ((IPlayer) soulmate).ls$message(ModifiableText.GIVELIFE_DOUBLELIFE_ACCEPT.get(target, ActionText.hereTextRunCommand("Click to accept", TextUtils.formatString("/givelife {}", target.getScoreboardName()))));
        return false;
    }
}
