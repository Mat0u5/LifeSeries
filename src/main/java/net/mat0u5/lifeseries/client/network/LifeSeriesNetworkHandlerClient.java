package net.mat0u5.lifeseries.client.network;

import com.google.auto.service.AutoService;
import io.netty.buffer.Unpooled;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.client.features.abilities.AbilitiesClient;
import net.mat0u5.lifeseries.client.features.abilities.AbilityChargesClient;
import net.mat0u5.lifeseries.client.features.abilities.DashClient;
import net.mat0u5.lifeseries.client.features.abilities.ParryClient;
import net.mat0u5.lifeseries.client.features.abilities.SecondWindClient;
import net.mat0u5.lifeseries.client.features.abilities.ShieldBashClient;
import net.mat0u5.lifeseries.client.features.abilities.ThrowWeaponsClient;
import net.mat0u5.lifeseries.client.features.abilities.TridentClient;
import net.mat0u5.lifeseries.client.features.abilities.InvisibilityClient;
import net.mat0u5.lifeseries.client.features.abilities.SmokeScreenClient;
import net.mat0u5.lifeseries.client.features.abilities.SnailProtectClient;
import net.mat0u5.lifeseries.client.features.abilities.SummonClient;
import net.mat0u5.lifeseries.client.utils.ClientSeasonChanger;
import net.mat0u5.lifeseries.client.LifeSeriesClient;
import net.mat0u5.lifeseries.client.compatibilities.VoicechatClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenChoicesClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenCreditsClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenEffectsClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenMemoryCache;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenSoundsClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenTransition;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenTriviaClient;
import net.mat0u5.lifeseries.client.features.inbetween.InBetweenWindowsClient;
import net.mat0u5.lifeseries.client.features.LifeSkinsClient;
import net.mat0u5.lifeseries.client.features.Morph;
import net.mat0u5.lifeseries.client.features.SnailSkinsClient;
import net.mat0u5.lifeseries.client.features.Trivia;
import net.mat0u5.lifeseries.client.gui.EmptySleepScreen;
import net.mat0u5.lifeseries.client.gui.other.ChooseWildcardScreen;
import net.mat0u5.lifeseries.client.gui.other.PastLifeChooseTwistScreen;
import net.mat0u5.lifeseries.client.gui.seasons.ChooseSeasonScreen;
import net.mat0u5.lifeseries.client.gui.seasons.SeasonInfoScreen;
import net.mat0u5.lifeseries.client.gui.trivia.NewQuizScreen;
import net.mat0u5.lifeseries.client.gui.trivia.QuizScreen;
import net.mat0u5.lifeseries.client.gui.trivia.VotingScreen;
import net.mat0u5.lifeseries.client.mixin.GuiAccessor;
import net.mat0u5.lifeseries.client.render.TextHud;
import net.mat0u5.lifeseries.client.utils.ClientSounds;
import net.mat0u5.lifeseries.client.utils.ClientUtils;
import net.mat0u5.lifeseries.client.utils.LifeSeriesResourcePacks;
import net.mat0u5.lifeseries.compatibilities.CompatibilityManager;
import net.mat0u5.lifeseries.mixin.PlayerAccessor;
import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.lifeseries.network.packets.*;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.ParticleRegistry;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.wildlife.morph.MorphComponent;
import net.mat0u5.lifeseries.seasons.season.wildlife.morph.MorphManager;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.Wildcards;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.Hunger;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.TimeDilation;
import net.mat0u5.lifeseries.seasons.session.SessionStatus;
import net.mat0u5.lifeseries.utils.enums.TriviaGuiType;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.lifeseries.utils.versions.VersionControl;
import net.mat0u5.lifeseries.utils.world.AnimationUtils;
import net.mat0u5.matlib.client.events.ClientNetworkEvents;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.mat0u5.matlib.client.render.VignetteRenderer;
import net.mat0u5.matlib.client.services.RegistrableClient;
import net.mat0u5.matlib.client.utils.SharedClientInfo;
import net.mat0u5.matlib.events.OptionalEventReturn;
import net.mat0u5.matlib.utils.other.RegistryUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.login.ClientboundCustomQueryPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

//? if <= 1.20 {
/*import net.minecraft.network.protocol.login.ServerboundCustomQueryPacket;
*///?} else {
import net.minecraft.network.protocol.login.ServerboundCustomQueryAnswerPacket;
import net.mat0u5.matlib.network.packets.CustomQueryPacket;
//?}

@AutoService(RegistrableClient.class)
public class LifeSeriesNetworkHandlerClient implements RegistrableClient {

    @Override
    public void onRegister() {
        ClientNetworkEvents.RECEIVE_CUSTOM_PACKET.register(LifeSeriesNetworkHandlerClient::onCustomPayload);
        ClientNetworkEvents.RECEIVE_PRELOGIN_PACKET.register(LifeSeriesNetworkHandlerClient::onPreLoginPacket);
        initializeSimplePacketReceivers();
    }

    public void initializeSimplePacketReceivers() {
        //Long payload
        SimplePackets.CURSE_SLIDING.setClientReceive(payload -> LifeSeriesClient.CURSE_SLIDING = payload.number());

        //String list payload
        SimplePackets.ACTIVE_ABILITIES.setClientReceive(payload -> AbilitiesClient.onActiveAbilitiesPayload(payload.value()));
        SimplePackets.HEALTH_VISION.setClientReceive(payload -> AbilitiesClient.onHealthVisionPayload(payload.value()));
        SimplePackets.SECOND_WIND.setClientReceive(payload -> SecondWindClient.onPayload(payload.value()));
        SimplePackets.SHIELD_BASH_COOLDOWN.setClientReceive(payload -> ShieldBashClient.onCooldownPayload(payload.value()));
        SimplePackets.ABILITY_CHARGES.setClientReceive(payload -> AbilityChargesClient.onChargesPayload(payload.value()));
        SimplePackets.SMOKE_SCREEN_MUFFLED.setClientReceive(payload -> SmokeScreenClient.onMuffledPayload(payload.value()));
        SimplePackets.TRIDENT_COOLDOWN.setClientReceive(payload -> TridentClient.onCooldownPayload(payload.value()));
        SimplePackets.TRIDENT_SPIN.setClientReceive(payload -> TridentClient.onSpinPayload(payload.value()));
        SimplePackets.TRIDENT_LEADS.setClientReceive(payload -> TridentClient.onLeadsPayload(payload.value()));
        SimplePackets.THROW_WEAPON_COOLDOWN.setClientReceive(payload -> ThrowWeaponsClient.onCooldownPayload(payload.value()));
        SimplePackets.PARRY.setClientReceive(payload -> ParryClient.onParryPayload(payload.value()));
        SimplePackets.DASH_GHOSTS.setClientReceive(payload -> DashClient.onDashGhostsPayload(payload.number()));
        SimplePackets.SUMMON_SUN.setClientReceive(payload -> SummonClient.onSunPayload(payload.number()));
        SimplePackets.SHOULDER_SNAILS_INFO.setClientReceive(payload -> SnailProtectClient.onShoulderSnailsPayload(payload.value()));
        SimplePackets.NICELIFE_LIVE_VOTING.setClientReceive(payload -> {
            LifeSeriesClient.liveVoting.clear();
            for (String string : payload.value()) {
                if (!string.contains(":")) continue;
                try {
                    String[] split = string.split(":");
                    String player = split[0];
                    Integer votes = Integer.parseInt(split[1]);
                    LifeSeriesClient.liveVoting.put(player, votes);
                }catch (Exception e) {}
            }
            LifeSeriesClient.liveVotingTimestamp = System.currentTimeMillis();
        });
        SimplePackets.NICELIFE_TRIVIA_NONSLEEPING.setClientReceive(payload -> {
            LifeSeriesClient.nonSleepingPlayers = payload.value();
            LifeSeriesClient.nonSleepingPlayersTimestamp = System.currentTimeMillis();
        });
        SimplePackets.PREBUILT_SNAILSKINS.setClientReceive(payload -> {
            SnailSkinsClient.handlePrebuiltAssignPacket(payload.value());
        });
        SimplePackets.IN_BETWEEN_WINDOWS.setClientReceive(payload -> {
            InBetweenWindowsClient.onWindowsPacket(payload.value());
        });
        SimplePackets.IN_BETWEEN_MEMORY_FILES.setClientReceive(payload -> {
            InBetweenMemoryCache.onFilesPacket(payload.value());
        });
        SimplePackets.IN_BETWEEN_PATH_YAW.setClientReceive(payload -> {
            InBetweenEffectsClient.setPathYaw(payload.number());
        });
        SimplePackets.IN_BETWEEN_TRANSITION.setClientReceive(payload -> {
            InBetweenTransition.onPacket(payload.value());
        });
        SimplePackets.IN_BETWEEN_TRIVIA.setClientReceive(payload -> {
            InBetweenTriviaClient.onPacket(payload.value());
        });
        SimplePackets.IN_BETWEEN_SOUNDS.setClientReceive(payload -> {
            InBetweenSoundsClient.onPacket(payload.value());
        });
        SimplePackets.IN_BETWEEN_CHOICE_LABELS.setClientReceive(payload -> {
            InBetweenChoicesClient.onLabelsPacket(payload.value());
        });
        SimplePackets.IN_BETWEEN_CREDITS.setClientReceive(payload -> {
            InBetweenCreditsClient.onPacket(payload.value());
        });
        SimplePackets.LVL1_CLAMPED_ENCHANTS.setClientReceive(payload -> {
            LifeSeriesClient.lvl1ClampedEnchants = payload.value();
        });
        SimplePackets.LIFESKINS_PLAYER.setClientReceive(payload -> {
            UUID uuid = UUID.fromString(payload.value().get(0));
            String teamName = payload.value().get(1);
            LifeSkinsClient.setCurrentSkinId(uuid, teamName);
        });
        SimplePackets.LIMITED_LIFE_TIMER.setClientReceive(payload -> {
            LifeSeriesClient.limitedLifeTimerColor = payload.value().get(0);
            LifeSeriesClient.limitedLifeLives = Long.parseLong(payload.value().get(1));
            LifeSeriesClient.limitedLifeTimeLastUpdated = System.currentTimeMillis();
        });
        SimplePackets.SEASON_INFO.setClientReceive(payload -> {
            if (!LifeSeries.modDisabled()) {
                Seasons season = Seasons.getSeasonFromStringName(payload.value().get(0));
                String adminCommands = payload.value().get(1);
                String nonAdminCommands = payload.value().get(2);
                if (season != Seasons.UNASSIGNED) RenderUtils.setScreen(new SeasonInfoScreen(season, adminCommands, nonAdminCommands));
            }
        });
        SimplePackets.MORPH.setClientReceive(payload -> {
            String morphUUIDStr = payload.value().get(0);
            UUID morphUUID = UUID.fromString(morphUUIDStr);
            String morphTypeStr = payload.value().get(1);
            EntityType<?> morphType = null;
            if (!morphTypeStr.equalsIgnoreCase("null") && !morphUUIDStr.isEmpty()) {
                //? if <= 1.21 {
                /*morphType = BuiltInRegistries.ENTITY_TYPE.get(IdentifierHelper.parse(morphTypeStr));
                 *///?} else {
                morphType = BuiltInRegistries.ENTITY_TYPE.getValue(IdentifierHelper.parse(morphTypeStr));
                //?}
            }
            if (VersionControl.isDevVersion()) LifeSeries.LOGGER.info("[PACKET_CLIENT] Received morph packet: {} ({})", morphType, morphUUID);
            MorphComponent newComponent = MorphManager.setFromPacket(morphUUID, morphType);
            Morph.clientTick(newComponent);
        });
        SimplePackets.HUNGER_NON_EDIBLE.setClientReceive(payload -> {
            Hunger.nonEdible.clear();
            for (String entryId : payload.value()) {
                try {
                    Hunger.nonEdible.addAll(RegistryUtils.resolveItems(entryId));
                } catch (Exception e) {
                    OtherUtils.throwError("[CONFIG] " + e.getMessage());
                }
            }
        });
        SimplePackets.SKYCOLOR.setClientReceive(payload -> {
            LifeSeriesClient.skyColorSetMode = payload.value().get(0).equalsIgnoreCase("true");
            LifeSeriesClient.skyColor = null;
            if (payload.value().size() >= 4) {
                try {
                    double red = Double.parseDouble(payload.value().get(1)) / 255.0;
                    double green = Double.parseDouble(payload.value().get(2)) / 255.0;
                    double blue = Double.parseDouble(payload.value().get(3)) / 255.0;
                    LifeSeriesClient.skyColor = new Vec3(red, green, blue);
                }catch (Exception ignored) {}
            }
        });
        SimplePackets.FOGCOLOR.setClientReceive(payload -> {
            LifeSeriesClient.fogColorSetMode = payload.value().get(0).equalsIgnoreCase("true");
            LifeSeriesClient.fogColor = null;
            if (payload.value().size() >= 4) {
                try {
                    double red = Double.parseDouble(payload.value().get(1)) / 255.0;
                    double green = Double.parseDouble(payload.value().get(2)) / 255.0;
                    double blue = Double.parseDouble(payload.value().get(3)) / 255.0;
                    LifeSeriesClient.fogColor = new Vec3(red, green, blue);
                }catch (Exception ignored) {}
            }
        });
        SimplePackets.CLOUDCOLOR.setClientReceive(payload -> {
            LifeSeriesClient.cloudColorSetMode = payload.value().get(0).equalsIgnoreCase("true");
            LifeSeriesClient.cloudColor = null;
            if (payload.value().size() >= 4) {
                try {
                    double red = Double.parseDouble(payload.value().get(1)) / 255.0;
                    double green = Double.parseDouble(payload.value().get(2)) / 255.0;
                    double blue = Double.parseDouble(payload.value().get(3)) / 255.0;
                    LifeSeriesClient.cloudColor = new Vec3(red, green, blue);
                }catch (Exception ignored) {}
            }
        });
        SimplePackets.PLAYER_INVISIBLE.setClientReceive(payload -> {
            UUID uuid = UUID.fromString(payload.value().get(0));
            long number = Long.parseLong(payload.value().get(1));
            if (number == 0) {
                LifeSeriesClient.invisiblePlayers.remove(uuid);
            }
            else {
                LifeSeriesClient.invisiblePlayers.put(uuid, number);
                InvisibilityClient.onInvisible(uuid);
            }
        });
        SimplePackets.ACTIVE_WILDCARDS.setClientReceive(payload -> {
            List<Wildcards> newList = new ArrayList<>();
            for (String wildcardStr : payload.value()) {
                newList.add(Wildcards.getFromString(wildcardStr));
            }
            if (VersionControl.isDevVersion()) LifeSeries.LOGGER.info("[PACKET_CLIENT] Updated current wildcards to {}", newList);
            LifeSeriesClient.clientActiveWildcards = newList;
        });

        //String payload
        SimplePackets.ABILITY_GAIN_MESSAGE.setClientReceive(payload -> AbilitiesClient.onAbilityGainMessagePacket(payload.value()));
        SimplePackets.TEAM_NAME.setClientReceive(payload -> LifeSeriesClient.teamName = payload.value());
        SimplePackets.TEAM_COLOR.setClientReceive(payload -> LifeSeriesClient.teamColor = payload.value());
        SimplePackets.CURRENT_SEASON.setClientReceive(payload -> {
            if (LifeSeries.DEBUG) LifeSeries.LOGGER.info("[PACKET_CLIENT] Updated current season to {}", payload.value());
            LifeSeriesClient.clientCurrentSeason = Seasons.getSeasonFromStringName(payload.value());
            ClientSeasonChanger.matchServerSeasonConfig(LifeSeriesClient.clientCurrentSeason);
            LifeSeriesResourcePacks.checkClientPacks();
            LifeSeriesClient.reloadConfig();
        });
        SimplePackets.SESSION_STATUS.setClientReceive(payload -> {
            LifeSeriesClient.clientSessionStatus = SessionStatus.getSessionName(payload.value());
        });
        SimplePackets.SELECT_SEASON.setClientReceive(payload -> {
            if (!LifeSeries.modDisabled()) {
                RenderUtils.setScreen(new ChooseSeasonScreen(!payload.value().isEmpty()));
            }
        });
        SimplePackets.SHOW_TOTEM.setClientReceive(payload -> {
            ItemStack totemItem = Items.TOTEM_OF_UNDYING.getDefaultInstance();
            if (payload.value().equalsIgnoreCase("task") || payload.value().equalsIgnoreCase("task_red")) {
                totemItem = AnimationUtils.getSecretLifeTotemItem(payload.value().equalsIgnoreCase("task_red"));
            }
            //? if <= 26.2 {
            /*Minecraft.getInstance().gameRenderer.displayItemActivation(totemItem);
            *///?} else {
            Minecraft.getInstance().player.displayItemActivation(totemItem);
            //?}
        });
        SimplePackets.TRIVIA_GUI_TYPE.setClientReceive(payload -> {
            if (payload.value().equalsIgnoreCase(TriviaGuiType.NICE_LIFE.name())) {
                Trivia.triviaGuiType = TriviaGuiType.NICE_LIFE;
            }
            else {
                Trivia.triviaGuiType = TriviaGuiType.WILD_LIFE;
            }
        });


        //Boolean payload
        SimplePackets.NICELIFE_LIVE_VOTING_ENABLED.setClientReceive(payload -> LifeSeriesClient.liveVotingEnabled = payload.value());
        SimplePackets.POWER_INVISIBILITY_PARTICLES.setClientReceive(payload -> LifeSeriesClient.powerInvisParticles = payload.value());
        SimplePackets.PREVENT_GLIDING.setClientReceive(payload -> LifeSeriesClient.preventGliding = payload.value());
        SimplePackets.TABLIST_SHOW_EXACT.setClientReceive(payload -> LifeSeriesClient.TAB_LIST_SHOW_EXACT_LIVES = payload.value());
        SimplePackets.FIX_SIZECHANGING_BUGS.setClientReceive(payload -> LifeSeriesClient.FIX_SIZECHANGING_BUGS = payload.value());
        SimplePackets.ANIMAL_DISGUISE_ARMOR.setClientReceive(payload -> Morph.showArmor = payload.value());
        SimplePackets.ANIMAL_DISGUISE_HANDS.setClientReceive(payload -> Morph.showHandItems = payload.value());
        SimplePackets.NICELIFE_DISABLE_SNOW.setClientReceive(payload -> LifeSeriesClient.NICELIFE_DISABLE_SNOW = payload.value());
        SimplePackets.SERVER_MINIMAL_ARMOR.setClientReceive(payload -> {
            boolean newValue = payload.value();
            if (!LifeSeriesClient.RECEIVED_SERVER_MINIMAL_ARMOR || LifeSeriesClient.SERVER_MINIMAL_ARMOR != newValue) {
                LifeSeriesClient.SERVER_MINIMAL_ARMOR = newValue;
                LifeSeriesClient.RECEIVED_SERVER_MINIMAL_ARMOR = true;
                LifeSeriesResourcePacks.checkClientPacks();
            }
        });
        SimplePackets.SNOWY_NETHER.setClientReceive(payload -> {
            boolean newValue = payload.value();
            if (!LifeSeriesClient.RECEIVED_SNOWY_NETHER || LifeSeriesClient.NICELIFE_SNOWY_NETHER != newValue) {
                LifeSeriesClient.NICELIFE_SNOWY_NETHER = newValue;
                LifeSeriesClient.RECEIVED_SNOWY_NETHER = true;
                LifeSeriesResourcePacks.checkClientPacks();
            }
        });
        SimplePackets.EMPTY_SCREEN.setClientReceive(payload -> {
            if (!LifeSeries.modDisabled()) {
                if (payload.value()) {
                    RenderUtils.setScreen(new EmptySleepScreen(false));
                }
                else {
                    RenderUtils.setScreen(null);
                }
            }
        });
        SimplePackets.HIDE_SLEEP_DARKNESS.setClientReceive(payload -> {
            LifeSeriesClient.hideSleepDarkness = payload.value();
            LocalPlayer player = Minecraft.getInstance().player;
            if (!LifeSeriesClient.hideSleepDarkness && player != null && player instanceof PlayerAccessor accessor) {
                accessor.ls$setSleepCounter(0);
            }
        });
        SimplePackets.MIC_MUTED.setClientReceive(payload -> {
            if (CompatibilityManager.voicechatLoaded()) {
                VoicechatClient.setServerMuted(payload.value());
            }
        });
        SimplePackets.ADMIN_INFO.setClientReceive(payload -> LifeSeriesClient.isAdmin = payload.value());
        SimplePackets.BOOGEYMAN_HEARTBEAT.setClientReceive(payload -> LifeSeriesClient.BOOGEYMAN_HEARTBEAT = payload.value());
        SimplePackets.TRIPLE_JUMP.setClientReceive(payload -> LifeSeriesClient.tripleJumpActive = payload.value());
        SimplePackets.MOD_DISABLED.setClientReceive(payload -> LifeSeriesClient.modDisabledServerSide = payload.value());

        //Number payload
        SimplePackets.PLAYER_MIN_MSPT.setClientReceive(payload -> {
            if (VersionControl.isDevVersion()) LifeSeries.LOGGER.info("[PACKET_CLIENT] Updated min. player MSPT to {}", payload.number());
            TimeDilation.MIN_PLAYER_MSPT = (float) payload.number();
        });
        SimplePackets.SIZESHIFTING_CHANGE.setClientReceive(payload -> LifeSeriesClient.SIZESHIFTING_CHANGE = (float) payload.number());

        //Integer payload
        SimplePackets.POWER_TJ_JUMPS.setClientReceive(payload -> LifeSeriesClient.powerTripleJumpCount = payload.number());
        SimplePackets.SNAIL_AIR.setClientReceive(payload -> {
            LifeSeriesClient.snailAir = payload.number();
            LifeSeriesClient.snailAirTimestamp = System.currentTimeMillis();
        });
        SimplePackets.FAKE_THUNDER.setClientReceive(payload -> {
            if (Minecraft.getInstance().level != null) {
                Minecraft.getInstance().level.setSkyFlashTime(payload.number());
            }
        });
        SimplePackets.TAB_LIST_LIVES_CUTOFF.setClientReceive(payload -> LifeSeriesClient.TAB_LIST_LIVES_CUTOFF = payload.number());
        SimplePackets.TRIVIA_TIMER.setClientReceive(payload -> Trivia.updateTicksPassed(payload.number()));
        SimplePackets.VOTING_TIME.setClientReceive(payload -> {
            if (RenderUtils.getScreen() instanceof VotingScreen votingScreen) {
                votingScreen.timerSeconds = payload.number();
            }
        });

        //Long payloads
        SimplePackets.SUPERPOWER_COOLDOWN.setClientReceive(payload -> LifeSeriesClient.SUPERPOWER_COOLDOWN_TIMESTAMP = payload.number());
        SimplePackets.SHOW_VIGNETTE.setClientReceive(payload -> {
            if (VersionControl.isDevVersion()) LifeSeries.LOGGER.info("[PACKET_CLIENT] Showing vignette for {}", payload.number());
            VignetteRenderer.showVignetteFor(0.35f, payload.number());
        });
        SimplePackets.MIMICRY_COOLDOWN.setClientReceive(payload -> LifeSeriesClient.MIMICRY_COOLDOWN_TIMESTAMP = payload.number());
        SimplePackets.TIME_DILATION.setClientReceive(payload -> LifeSeriesClient.TIME_DILATION_TIMESTAMP = payload.number());
        SimplePackets.SESSION_TIMER.setClientReceive(payload -> {
            LifeSeriesClient.sessionTime = payload.number();
            LifeSeriesClient.sessionTimeLastUpdated = System.currentTimeMillis();
        });

        //Empty payloads
        SimplePackets.LIFESKINS_RELOAD_START.setClientReceive(payload -> {
            LifeSkinsClient.clearTextures();
        });
        SimplePackets.JUMP.setClientReceive(payload -> {
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.jumpFromGround();
            }
        });
        SimplePackets.RESET_TRIVIA.setClientReceive(payload -> Trivia.resetTrivia());
        SimplePackets.SELECT_WILDCARDS.setClientReceive(payload -> {
            if (!LifeSeries.modDisabled()) {
                RenderUtils.setScreen(new ChooseWildcardScreen());
            }
        });
        SimplePackets.TOGGLE_TIMER.setClientReceive(payload -> {
            LifeSeriesClient.clientConfig.SESSION_TIMER.set(!LifeSeriesClient.SESSION_TIMER);
            LifeSeriesClient.reloadConfig();
        });
        SimplePackets.PAST_LIFE_CHOOSE_TWIST.setClientReceive(payload -> {
            if (!LifeSeries.modDisabled()) {
                RenderUtils.setScreen(new PastLifeChooseTwistScreen());
            }
        });
        SimplePackets.TRIVIA_ALL_WRONG.setClientReceive(payload -> {
            ClientLevel level = Minecraft.getInstance().level;
            LocalPlayer player = Minecraft.getInstance().player;
            if (level != null && player != null) {
                level.addParticle(ParticleRegistry.TRIVIA_SPIRIT, player.getX(), player.getY(), player.getZ(), 0.0, 0.0, 0.0);
            }
        });
        SimplePackets.STOP_TRIVIA_SOUNDS.setClientReceive(payload -> ClientSounds.stopTriviaSounds());
        SimplePackets.SOUND_BEHAVIORS.setClientReceive(payload -> ClientSounds.setSoundBehaviors(payload.value()));
        SimplePackets.REMOVE_SLEEP_SCREENS.setClientReceive(payload -> {
            Minecraft client = Minecraft.getInstance();
            if (RenderUtils.getScreen() instanceof EmptySleepScreen || (RenderUtils.getScreen() instanceof NewQuizScreen quizScreen && !quizScreen.shouldCloseOnEsc()) || (RenderUtils.getScreen() instanceof QuizScreen quizScreenOld && !quizScreenOld.shouldCloseOnEsc()) || (RenderUtils.getScreen() instanceof VotingScreen votingScreen && votingScreen.requiresSleep)) {
                RenderUtils.setScreen(null);
            }
        });
        SimplePackets.SUPERPOWER_SHOW_COOLDOWN.setClientReceive(payload -> {
            TextHud.lastPressedSuperpowerKey = System.currentTimeMillis();
        });

        /*

        SimplePackets._______.setClientReceive(payload -> {
        });

        SimplePackets._______.setClientReceive(payload -> );

         */
    }

    public static boolean onCustomPayload(CustomPacketPayload customPacketPayload) {
        Minecraft client = Minecraft.getInstance();
        if (customPacketPayload instanceof OldHandshakePayload payload) {
            client.execute(() -> handleOldHandshake(payload));
        }
        else if (customPacketPayload instanceof TriviaQuestionPayload payload) {
            client.execute(() -> Trivia.receiveTrivia(payload));
        }
        else if (customPacketPayload instanceof VoteScreenPayload payload) {
            client.execute(() -> handleVoteScreen(payload));
        }
        else if (customPacketPayload instanceof PlayerDisguisePayload payload) {
            client.execute(() -> handlePlayerDisguise(payload));
        }
        else if (customPacketPayload instanceof SidetitlePacket payload) {
            client.execute(() -> handleSidetitle(payload));
        }
        else if (customPacketPayload instanceof LifeSkinsTexturePayload payload) {
            client.execute(() -> LifeSkinsClient.handleTexture(payload.skinName(), payload.teamName(), payload.slim(), payload.textureData()));
        }
        else if (customPacketPayload instanceof InBetweenMemoryPayload payload) {
            client.execute(() -> InBetweenMemoryCache.onFilePartPayload(payload.hash(), payload.totalSize(), payload.offset(), payload.data()));
        }
        else {
            return false;
        }

        return true;
    }

    public static void handleSidetitle(SidetitlePacket payload) {
        LifeSeriesClient.sideTitle = payload.text();
        Minecraft client = Minecraft.getInstance();
        //? if <= 26.2 {
        /*if (client.gui instanceof GuiAccessor hudAccessor) {
        *///?} else {
        if (client.gui.hud instanceof GuiAccessor hudAccessor) {
        //?}
            TextHud.sideTitleRemainTicks = hudAccessor.ls$titleFadeInTicks() + hudAccessor.ls$titleStayTicks() + hudAccessor.ls$titleFadeOutTicks();
        }
    }

    public static void handlePlayerDisguise(PlayerDisguisePayload payload) {

        String hiddenUUID = payload.hiddenUUID();
        String hiddenName = payload.hiddenName();
        String shownUUID = payload.shownUUID();
        String shownName = payload.shownName();
        if (shownName.isEmpty()) {
            LifeSeriesClient.playerDisguiseNames.remove(hiddenName);
            try {
                UUID hideUUID = UUID.fromString(hiddenUUID);
                LifeSeriesClient.playerDisguiseUUIDs.remove(hideUUID);
            }catch(Exception ignored) {}
        }
        else {
            LifeSeriesClient.playerDisguiseNames.put(hiddenName, shownName);
            try {
                UUID hideUUID = UUID.fromString(hiddenUUID);
                UUID showUUID = UUID.fromString(shownUUID);
                LifeSeriesClient.playerDisguiseUUIDs.put(hideUUID, showUUID);
            }catch(Exception ignored) {}
        }
    }

    public static OptionalEventReturn<Packet<?>> onPreLoginPacket(Connection connection, ClientboundCustomQueryPacket packet) {
        //~ if > 1.20 'packet.getIdentifier()' -> 'packet.payload().id()' {
        Identifier id = packet.payload().id();
        //~}
        if (id.equals(LifeSeriesNetworkHandlerServer.oldPreLoginPacketID)) {
            //~ if > 1.20 'getTransactionId()' -> 'transactionId()' {
            boolean isRealOldPacket = packet.transactionId() == LifeSeriesNetworkHandlerServer.OLD_PRELOGIN_TRANSACTION_ID;
            //~}

            if (isRealOldPacket) {
                // This is a REAL old pre login packet sent from an old server.
                Component disconnectText = Component.literal("[Life Series Mod] Server-Client version mismatch!\n" +
                        "The client version is too new for the server.\n" +
                        "Either update the server, or downgrade the client version.");
                connection.disconnect(disconnectText);
                return OptionalEventReturn.pass();
            }
            else {
                // This is a FAKE old pre login packet sent from a new server -> do not disconnect.
                FriendlyByteBuf responseBuf = new FriendlyByteBuf(Unpooled.buffer());
                responseBuf.writeBoolean(true);
                responseBuf.writeInt(LifeSeriesNetworkHandlerServer.OLD_PRELOGIN_TRANSACTION_ID);

                //? if <= 1.20 {
                /*return OptionalEventReturn.of(new ServerboundCustomQueryPacket(packet.getTransactionId(), responseBuf));
                *///?} else {
                CustomQueryPacket answerPayload = new CustomQueryPacket(responseBuf);
                return OptionalEventReturn.of(new ServerboundCustomQueryAnswerPacket(packet.transactionId(), answerPayload));
                //?}
            }
        }
        return OptionalEventReturn.pass();
    }

    public static void handleOldHandshake(OldHandshakePayload payload) {
        if (SharedClientInfo.getHandshakeStatus().hasReceived(LifeSeries.MOD_ID)) return;
        if (payload.compatibilityStr().equalsIgnoreCase(OldHandshakePayload.OLD_PACKET_VERSION_BREAKOFF)) return;
        Component disconnectText = Component.literal("[Life Series Mod] Server-Client version mismatch!\n" +
                "The client version is too new for the server.\n" +
                "Either update the server, or downgrade the client version to "+payload.modVersionStr());
        ClientUtils.disconnect(disconnectText);
    }

    public static void handleVoteScreen(VoteScreenPayload payload) {
        if (LifeSeries.modDisabled()) return;
        RenderUtils.setScreen(new VotingScreen(payload.name(), payload.requiresSleep(), payload.closesWithEsc(), payload.showTimer(), payload.players()));
    }

    /*
        Sending
     */

    public static void sendTriviaAnswer(int answer) {
        if (VersionControl.isDevVersion()) LifeSeries.LOGGER.info("[PACKET_CLIENT] Sending trivia answer: {}", answer);
        SimplePackets.TRIVIA_ANSWER.sendToServer(answer);
    }

    public static void sendHoldingJumpPacket() {
        SimplePackets.HOLDING_JUMP.sendToServer();
    }

    public static void pressSuperpowerKey() {
        SimplePackets.SUPERPOWER_KEY.sendToServer();
    }

    public static void pressRunCommandKey() {
        ClientUtils.runCommand(LifeSeriesClient.RUN_COMMAND);
    }

    public static void pressOpenConfigKey() {
        ClientUtils.runCommand("/lifeseries config");
    }

    public static void sendUpdatePackets() {
        SimplePackets.LIMITED_LIFE_ACTIONBAR_TIME.sendToServer(LifeSeriesClient.LIMITED_LIFE_ACTIONBAR_TIME);
    }
}
