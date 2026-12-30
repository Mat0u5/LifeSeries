package net.mat0u5.lifeseries.client.events;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.utils.ClientSeasonChanger;
import net.mat0u5.lifeseries.client.LifeSeriesClient;
import net.mat0u5.lifeseries.client.compatibilities.VoicechatClient;
import net.mat0u5.lifeseries.client.features.abilities.AirJumpClient;
import net.mat0u5.lifeseries.client.features.abilities.DashClient;
import net.mat0u5.lifeseries.client.features.abilities.GrapplingCrossbowClient;
import net.mat0u5.lifeseries.client.features.abilities.InvisibilityClient;
import net.mat0u5.lifeseries.client.features.abilities.TridentClient;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import net.mat0u5.lifeseries.client.features.abilities.ThrowEndCrystalsClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenChoicesClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenCreditsClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenEffectsClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenMemoryCache;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenSoundsClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenTransition;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenWindowsClient;
import net.mat0u5.lifeseries.client.gui.EmptySleepScreen;
import net.mat0u5.lifeseries.client.gui.trivia.NewQuizScreen;
import net.mat0u5.lifeseries.client.gui.trivia.QuizScreen;
import net.mat0u5.lifeseries.client.gui.trivia.VotingScreen;
import net.mat0u5.lifeseries.client.network.LifeSeriesNetworkHandlerClient;
import net.mat0u5.lifeseries.client.render.TextHud;
import net.mat0u5.lifeseries.client.utils.ClientSounds;
import net.mat0u5.lifeseries.client.utils.ClientTaskScheduler;
import net.mat0u5.lifeseries.client.utils.ClientUtils;
import net.mat0u5.lifeseries.compatibilities.CompatibilityManager;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.Wildcards;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

//? if <= 1.20.3 {
/*import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
*///?} else {
import net.minecraft.core.particles.ColorParticleOption;
 //?}
//? if fabric {
import net.mat0u5.lifeseries.client.compatibilities.FlashbackCompatibility;
import net.mat0u5.lifeseries.client.compatibilities.ReplayModCompatibility;
//?}

public class ClientEvents {
    public static long onGroundFor = 0;

    public static void onServerStarting(MinecraftServer server) {
        checkReplayServer(server);
    }

    public static void onServerStart(MinecraftServer server) {
        checkReplayServer(server);
    }

    private static void checkReplayServer(MinecraftServer server) {
        boolean isReplay = false;
        if (CompatibilityManager.flashbackLoaded()) {
            //? if fabric {
            if (FlashbackCompatibility.isReplayServer(server)) {
                LifeSeries.LOGGER.info("Detected Flashback Replay");
                isReplay = true;
            }
            //?}
        }
        if (CompatibilityManager.replayModLoaded()) {
            //? if fabric {
            if (ReplayModCompatibility.isReplayServer()) {
                LifeSeries.LOGGER.info("Detected ReplayMod Replay");
                isReplay = true;
            }
            //?}
        }
        LifeSeriesClient.isReplay = isReplay;
    }

    public static void onClientJoin() {
        LifeSeriesNetworkHandlerClient.sendUpdatePackets();
        if (LifeSeries.modDisabled()) return;
    }

    public static void onClientDisconnect() {
        checkReplayServer(null);
        LifeSeries.LOGGER.info("Client disconnected from server, clearing some client data.");
        LifeSeriesClient.resetClientData();
        InBetweenWindowsClient.clear();
        InBetweenChoicesClient.clear();
        InBetweenEffectsClient.clear();
        InBetweenSoundsClient.clear();
        InBetweenTransition.stopTransition();
        InBetweenMemoryCache.clear();
        InBetweenCreditsClient.clear();
        ClientSeasonChanger.restoreLocalSeasonConfig();
        if (LifeSeries.modDisabled()) return;
    }

    public static void onScreenOpen(Screen screen, int scaledWidth, int scaledHeight) {
        if (LifeSeries.modDisabled()) return;
    }

    public static void onClientStart(Minecraft client) {
        if (LifeSeries.modDisabled()) return;
    }
    public static void onClientStopping(Minecraft client) {

    }

    public static void onClientTickStart(LocalPlayer player) {
        if (LifeSeries.modDisabled()) return;
        if (player != null) {
            clearGroundJumpBoost(player);
            sendPackets(player);
            DashClient.applyMotion(player);
            GrapplingCrossbowClient.onTickHookMotion(player);
            TridentClient.pullToTridentMotion(player);
        }
    }

    public static void onClientTickEnd(LocalPlayer player) {
        try {
            ClientTaskScheduler.onClientTick();
            if (LifeSeries.modFullyDisabled()) return;
            Minecraft client = Minecraft.getInstance();

            spawnInvisibilityParticles(client);

            if (LifeSeries.modDisabled()) return;

            if (player != null) {
                tryTripleJump(player);
                AirJumpClient.tick(player);
                DashClient.tick(player);
                GrapplingCrossbowClient.tick(player);
                SummonClient.tick(player);
                ThrowEndCrystalsClient.tick(player);
                InvisibilityClient.tick();
                checkOnGroundFor(player);
                InBetweenEffectsClient.tick(player);
                InBetweenWindowsClient.tick(player);
                InBetweenChoicesClient.tick(player);
                InBetweenSoundsClient.tick(player);
                InBetweenMemoryCache.tick();
                if (!player.isSleeping() && (RenderUtils.getScreen() instanceof EmptySleepScreen || (RenderUtils.getScreen() instanceof NewQuizScreen quizScreen && !quizScreen.shouldCloseOnEsc()) || (RenderUtils.getScreen() instanceof QuizScreen quizScreenOld && !quizScreenOld.shouldCloseOnEsc()) || (RenderUtils.getScreen() instanceof VotingScreen votingScreen && votingScreen.requiresSleep))) {
                    RenderUtils.setScreen(null);
                }
            }
            ClientKeybinds.tick();
            ClientSounds.updateSingleSoundVolumes();
            ClientSounds.checkFollowUpSounds();
            TextHud.tick();
            if (CompatibilityManager.voicechatLoaded()) {
                VoicechatClient.checkMute();
            }
        }catch(Exception ignored) {}
    }

    public static void checkOnGroundFor(LocalPlayer player) {
        if (!player.onGround()) {
            onGroundFor = 0;
        }
        else {
            onGroundFor++;
        }
    }

    public static void spawnInvisibilityParticles(Minecraft client) {
        if (!LifeSeriesClient.powerInvisParticles || LifeSeries.isSeason(Seasons.FINAL_LIFE)) return;
        if (client.level == null) return;
        //? if <= 1.20.3 {
        /*if (client.level.random.nextInt(30) != 0) return;
        *///?} else {
        if (client.level.getRandom().nextInt(15) != 0) return;
        //?}
        for (Player player : client.level.players()) {
            if (LifeSeriesClient.invisiblePlayers.containsKey(player.getUUID())) {
                long time = LifeSeriesClient.invisiblePlayers.get(player.getUUID());
                if (time > System.currentTimeMillis() || time == -1) {
                    ParticleEngine particleManager = client.particleEngine;

                    double x = player.getX() + (Math.random() - 0.5) * 0.6;
                    double y = player.getY() + Math.random() * 1.8;
                    double z = player.getZ() + (Math.random() - 0.5) * 0.6;

                    //? if <= 1.20.3 {
                    /*int color = 0x208891b5;
                    double d = (double)(color >> 16 & 255) / (double)255.0F;
                    double e = (double)(color >> 8 & 255) / (double)255.0F;
                    double f = (double)(color >> 0 & 255) / (double)255.0F;
                    particleManager.createParticle(ParticleTypes.ENTITY_EFFECT, x, y, z, d, e, f);
                    *///?} else {
                    ParticleOptions invisibilityParticle = ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0x208891b5);
                    particleManager.createParticle(invisibilityParticle, x, y, z, 0, 0, 0);
                    //?}
                }
            }
        }
    }

    public static void sendPackets(LocalPlayer player) {
        //? if > 1.20.3 {
        if (LifeSeries.isSeason(Seasons.WILD_LIFE) && LifeSeriesClient.clientActiveWildcards.contains(Wildcards.SIZE_SHIFTING)) {
            //? if <= 1.21 {
            /*boolean jumping = player.input.jumping;
            *///?} else {
            boolean jumping = player.input.keyPresses.jump();
             //?}
            if (jumping) {

                if (LifeSeriesClient.FIX_SIZECHANGING_BUGS) {
                    EntityDimensions oldEntityDimensions = player.getDefaultDimensions(player.getPose()).scale(player.getScale());
                    AABB oldBoundingBox = oldEntityDimensions.makeBoundingBox(player.position());
                    Vec3 velocity = player.getDeltaMovement();

                    float newScale = player.getScale() + LifeSeriesClient.SIZESHIFTING_CHANGE * 10;
                    EntityDimensions newEntityDimensions = player.getDefaultDimensions(player.getPose()).scale(newScale);
                    AABB newBoundingBox = newEntityDimensions.makeBoundingBox(player.position());

                    boolean oldSpaceEmpty = ClientUtils.isSpaceEmpty(player, oldBoundingBox, 0, 1.0E-5, 0);
                    boolean newSpaceEmpty = ClientUtils.isSpaceEmpty(player, newBoundingBox, 0, 1.0E-5, 0);
                    boolean predictedSpaceEmpty = ClientUtils.isSpaceEmpty(player, newBoundingBox, velocity.x, velocity.y + 1.0E-5, velocity.z);

                    if (player.input.getMoveVector().length() != 0) {
                        if (player.isInWall()) return;
                        if (!oldSpaceEmpty) return;
                        if (!newSpaceEmpty) return;
                        if (!predictedSpaceEmpty) return;
                    }
                }

                LifeSeriesNetworkHandlerClient.sendHoldingJumpPacket();
            }
        }
        //?}
    }

    public static void onClientJump(Entity entity) {
        if (LifeSeries.modDisabled()) return;
        if (entity instanceof LocalPlayer) {
            Minecraft client = Minecraft.getInstance();
            LocalPlayer player = client.player;
            if (player == null) return;
            jumpCooldown = 3;
        }
    }

    private static int jumpedInAir = 0;
    private static int jumpCooldown = 0;
    private static boolean lastJumping = false;
    private static void tryTripleJump(LocalPlayer player) {
        if (jumpCooldown > 0) {
            jumpCooldown--;
        }
        if (player.onGround()) {
            jumpedInAir = 0;
            return;
        }

        if ((jumpedInAir+1) >= LifeSeriesClient.powerTripleJumpCount) return;

        boolean shouldJump = false;
        //? if <= 1.21 {
        /*boolean holdingJump = player.input.jumping;
        *///?} else {
        boolean holdingJump = player.input.keyPresses.jump();
        //?}

        if (!lastJumping && holdingJump) {
            shouldJump = true;
        }
        lastJumping = holdingJump;
        if (!shouldJump) return;
        if (jumpCooldown > 0) return;

        if (!hasTripleJumpEffect(player)) return;
        if (!LifeSeriesClient.tripleJumpActive) return;
        jumpedInAir++;
        player.jumpFromGround();
        //? if < 1.21 {
        /*player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.BAT_TAKEOFF, SoundSource.MASTER, 0.25f, 1f, false);
        *///?} else {
        player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.MASTER, 0.25f, 1f, false);
        //?}
        SimplePackets.TRIPLE_JUMP.sendToServer(true);
    }

    private static void clearGroundJumpBoost(LocalPlayer player) {
        if (LifeSeriesClient.tripleJumpActive && player.onGround() && hasTripleJumpEffect(player)) {
            player.removeEffectNoUpdate(MobEffects.JUMP_BOOST);
        }
    }

    private static boolean hasTripleJumpEffect(LocalPlayer player) {
        //? if <= 1.20.3 {
        /*for (Map.Entry<MobEffect, MobEffectInstance> entry : player.getActiveEffectsMap().entrySet()) {
        *///?} else {
        for (Map.Entry<Holder<MobEffect>, MobEffectInstance> entry : player.getActiveEffectsMap().entrySet()) {
        //?}
            if (entry.getKey() != MobEffects.JUMP_BOOST) continue;
            MobEffectInstance jumpBoost = entry.getValue();
            if (jumpBoost.getAmplifier() != 2) continue;
            if (jumpBoost.getDuration() > 220 || jumpBoost.getDuration() < 200) continue;
            return true;
        }
        return false;
    }
}
