package net.mat0u5.lifeseries.entity.triviabot.server;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.entity.PlayerBoundEntity;
import net.mat0u5.lifeseries.entity.triviabot.TriviaBot;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.trivia.InBetweenTriviaManager;
import net.mat0u5.lifeseries.seasons.season.nicelife.NiceLifeTriviaManager;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.Superpowers;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.SuperpowersWildcard;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.trivia.TriviaWildcard;
import net.mat0u5.lifeseries.seasons.subin.SubInManager;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.UUID;

//? if <= 1.21.4
//import net.minecraft.world.level.ChunkPos;

public class TriviaBotServerData implements PlayerBoundEntity {
    private TriviaBot bot;
    public TriviaBotServerData(TriviaBot bot) {
        this.bot = bot;
    }

    public int despawnPlayerChecks = 0;

    private UUID _boundPlayerUUID;

    @Override
    public void onSetPlayer(ServerPlayer player) {}

    @Override
    public UUID getBoundPlayerUUID() {
        return _boundPlayerUUID;
    }

    @Override
    public void setBoundPlayerUUID(UUID uuid) {
        _boundPlayerUUID = uuid;
    }

    @Override
    public boolean shouldPathfind() {
        if (bot.level().isClientSide()) return false;
        ServerPlayer player = getBoundPlayer();
        if (player == null) return false;
        if (!player.isAlive()) return false;
        if (getPlayerPos() == null) return false;
        if (player.isSpectator() && !SuperpowersWildcard.hasActivatedPower(player, Superpowers.ASTRAL_PROJECTION)) return false;
        return true;
    }

    public void tick() {
        if (bot.level().isClientSide()) return;
        if (bot.isRemoved()) return;
        bot.setSantaBot(LifeSeries.isSeason(Seasons.NICE_LIFE));
        bot.setInBetweenBot(LifeSeries.isSeason(Seasons.FINAL_LIFE));
        if (despawnChecks()) return;
        bot.pathfinding.tick();
        bot.triviaHandler.tick();

        chunkLoading();
        bot.removeAllEffects();
        bot.sounds.playSounds();
    }

    public boolean despawnChecks() {
        ServerPlayer player = getBoundPlayer();
        if (player == null || (player.isSpectator() && ((IPlayer) player).ls$isDead())) {
            despawnPlayerChecks++;
        }
        if (despawnPlayerChecks > 200) {
            despawn();
            return true;
        }
        if (bot.tickCount % 10 == 0) {
            if (LifeSeries.isSeason(Seasons.WILD_LIFE)) {
                if (!TriviaWildcard.bots.containsValue(bot)) {
                    despawn();
                    return true;
                }
            }
            else if (LifeSeries.isSeason(Seasons.NICE_LIFE)) {
                if (!NiceLifeTriviaManager.bots.containsValue(bot)) {
                    despawn();
                    return true;
                }
            }
            else if (LifeSeries.isSeason(Seasons.FINAL_LIFE)) {
                if (!InBetweenManager.isInInBetween(player)) {
                    if (player != null) SimplePackets.STOP_TRIVIA_SOUNDS.sendToClient(player);
                    despawn();
                    return true;
                }
                if (!InBetweenTriviaManager.bots.containsValue(bot)) {
                    despawn();
                    return true;
                }
            }
            else {
                despawn();
                return true;
            }
        }
        return false;
    }


    public void handleHighVelocity() {
        Vec3 velocity = bot.getDeltaMovement();
        if (velocity.y > 0.15) {
            bot.setDeltaMovement(velocity.x,0.15,velocity.z);
        }
        else if (velocity.y < -0.15) {
            bot.setDeltaMovement(velocity.x,-0.15,velocity.z);
        }
    }

    public void chunkLoading() {
        if (bot.level() instanceof ServerLevel level) {
            //? if <= 1.21.4 {
            /*level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(bot.blockPosition()), 2, bot.blockPosition());
            *///?} else {
            level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, LevelUtils.chunkPosFromBlockPos(bot.blockPosition()), 2);
            //?}
        }
    }

    public void despawn() {
        if (getBoundPlayerUUID() != null) {
            TriviaWildcard.bots.remove(getBoundPlayerUUID(), bot);
            InBetweenTriviaManager.bots.remove(getBoundPlayerUUID(), bot); // Only if a newer bot didn't replace it
        }
        if (!bot.level().isClientSide()) {
            //? if <= 1.21 {
            /*bot.kill();
            *///?} else {
            bot.kill((ServerLevel) bot.level());
             //?}
        }
        bot.discard();
    }

    public void updateSkin(Player player) {
        if (player == null) return;
        String skinName = player.getScoreboardName().toLowerCase(Locale.ROOT);
        if (SubInManager.isSubbingIn(player.getUUID())) {
            skinName = OtherUtils.profileName(SubInManager.getSubstitutedPlayer(player.getUUID())).toLowerCase(Locale.ROOT);
        }
        bot.setSkinName(skinName);
    }
}
