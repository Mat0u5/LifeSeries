package net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.superpower;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.seasons.season.wildlife.WildLifeConfig;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.Superpowers;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.ToggleableSuperpower;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.utils.player.PlayerReference;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

//? if <= 1.21.6 {
/*import net.mat0u5.lifeseries.entity.fakeplayer.FakePlayer;
import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.matlib.utils.other.TextUtils;
import static net.mat0u5.matlib.MatLib.server;
*///?}
//? if > 1.20.5 && <= 1.21.6
//import net.minecraft.network.DisconnectionDetails;
//? if >= 1.21.9 {
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.SuperpowersWildcard;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.minecraft.world.entity.decoration.Mannequin;
import net.mat0u5.lifeseries.mixin.MannequinAccessor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
//? if <= 26.1 {
/*import net.minecraft.world.entity.EntityType;
*///?} else {
import net.minecraft.world.entity.EntityTypes;
//?}
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.ResolvableProfile;
//?}

public class AstralProjection extends ToggleableSuperpower {
    public static final ConfigRef<Boolean> DAMAGE_CANCELS = ConfigRef.of(() -> WildLifeConfig.get().WILDCARD_SUPERPOWERS_ASTRAL_PROJECTION_DAMAGE_CANCELS);
    public static int COOLDOWN_MILLIS = 5000;
    private static final String CLONE_TAG = "lifeseries_astral_projection";

    //? if <= 1.21.6 {
    /*@Nullable
    public FakePlayer clone;
    *///?} else {
    @Nullable
    public Mannequin clone;
    //?}
    @Nullable
    private Vec3 startedPos;
    @Nullable
    private ServerLevel startedLevel;
    private float[] startedLooking = new float[2];
    private GameType startedGameMode = GameType.SURVIVAL;

    public AstralProjection(ServerPlayer player) {
        super(player);
    }

    @Override
    public Superpowers getSuperpower() {
        return Superpowers.ASTRAL_PROJECTION;
    }

    @Override
    public void activate() {
        super.activate();
        resetParams();
        startProjection();
    }

    @Override
    public void deactivate() {
        super.deactivate();
        cancelProjection();
        resetParams();
    }

    @Override
    public int deactivateCooldownMillis() {
        return COOLDOWN_MILLIS;
    }

    public void resetParams() {
        clone = null;
        startedPos = null;
        startedLooking = new float[2];
        startedLevel = null;
    }

    public void startProjection() {
        ServerPlayer player = getPlayer();
        if (player == null) return;
        if (player.isSpectator()) return;
        ModifiableSound.WILDLIFE_SUPERPOWERS_ASTRAL_START.play(player, 0.3f, 1);

        startedPos = player.position();
        startedLooking[0] = player.getYRot();
        startedLooking[1] = player.getXRot();
        startedLevel = ((IPlayer) player).ls$getServerLevel();
        if (startedLevel == null) return;
        startedGameMode = player.gameMode.getGameModeForPlayer();
        Vec3 velocity = player.getDeltaMovement();
        player.setGameMode(GameType.SPECTATOR);
        Inventory inv = player.getInventory();

        //? if <= 1.21.6 {
        /*String fakePlayerName = "`"+player.getScoreboardName();
        if (fakePlayerName.length() > 16) fakePlayerName = fakePlayerName.substring(0,16);
        FakePlayer.createFake(fakePlayerName, server, startedPos, startedLooking[0], startedLooking[1], ((IPlayer) player).ls$getServerLevel().dimension(),
                startedGameMode, false, inv, player.getUUID()).thenAccept((fakePlayer) -> {
            clone = fakePlayer;
            sendDisguisePacket();
        });
        *///?} else {
        clone = EntityTypes.MANNEQUIN.create(startedLevel, EntitySpawnReason.COMMAND);
        if (clone == null) return;

        clone.setPosRaw(player.getX(), player.getY(), player.getZ());
        clone.setCustomName(player.getFeedbackDisplayName());
        clone.setCustomNameVisible(true);
        if (clone instanceof MannequinAccessor mannequinAccessor) {
            mannequinAccessor.ls$setMannequinProfile(ResolvableProfile.createResolved(player.getGameProfile()));
            mannequinAccessor.ls$setDescription(Component.nullToEmpty("Astral Projection"));
            mannequinAccessor.ls$setHideDescription(true);
        }
        clone.addTag(CLONE_TAG);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            clone.setItemSlot(slot, player.getItemBySlot(slot));
        }
        for (InteractionHand hand : InteractionHand.values()) {
            clone.setItemInHand(hand, player.getItemInHand(hand));
        }

        startedLevel.addFreshEntity(clone);

        PlayerReference ref = PlayerReference.of(player);
        TaskScheduler.scheduleTask(1, () -> {
            ServerPlayer playerNew = ref.get();
            if (playerNew != null) {
                clone.yHeadRot = playerNew.yHeadRot;
                clone.yHeadRotO = playerNew.yHeadRotO;
                clone.yBodyRot = playerNew.yBodyRot;
                clone.yBodyRotO = playerNew.yBodyRotO;
                clone.yRotO = playerNew.yRotO;
                clone.setXRot(playerNew.getXRot());
                clone.setDeltaMovement(velocity);
                //? if <= 26.2 {
                /*clone.hurtMarked = true;
                *///?} else {
                clone.syncVelocity = true;
                 //?}
                //? if <= 1.21.9 {
                /*clone.hasImpulse = true;
                 *///?} else {
                clone.needsSync = true;
                //?}
                clone.snapTo(playerNew.position(), playerNew.getYRot(), playerNew.getXRot());
            }
        });
        //?}
    }

    //? if >= 1.21.9 {
    public static boolean isClone(Mannequin mannequin) {
        //? if <= 1.21.11 {
        /*return mannequin.getTags().contains(CLONE_TAG);
        *///?} else {
        return mannequin.entityTags().contains(CLONE_TAG);
        //?}
    }

    @Nullable
    public static AstralProjection getProjection(Mannequin mannequin) {
        if (!(mannequin instanceof MannequinAccessor mannequinAccessor)) return null;
        ServerPlayer player = PlayerUtils.getPlayer(mannequinAccessor.ls$getMannequinProfile().partialProfile().id());
        if (player == null) return null;
        if (!SuperpowersWildcard.hasActivatedPower(player, Superpowers.ASTRAL_PROJECTION)) return null;
        if (!(SuperpowersWildcard.getSuperpowerInstance(player) instanceof AstralProjection projection)) return null;
        if (projection.clone == null || !projection.clone.getUUID().equals(mannequin.getUUID())) return null;
        return projection;
    }
    //?}

    public void sendDisguisePacket() {
        //? if <= 1.21.6 {
        /*if (!this.active) return;
        if (clone == null) return;
        ServerPlayer player = getPlayer();
        if (player == null) return;
        String name = TextUtils.textToLegacyString(player.getDisplayName());
        LifeSeriesNetworkHandlerServer.sendPlayerDisguise(clone.getUUID().toString(), clone.getName().getString(), player.getUUID().toString(), name);
        *///?}
    }

    public void cancelProjection() {
        ServerPlayer player = getPlayer();
        if (player == null) return;

        Vec3 toBackPos = startedPos;
        if (clone != null) {
            toBackPos = clone.position();
            //? if <= 1.21.6 {

            /*//? if <= 1.20.5 {
            /^clone.connection.onDisconnect(Component.empty());
            ^///?} else {
            clone.connection.onDisconnect(new DisconnectionDetails(Component.empty()));
            //?}
            LifeSeriesNetworkHandlerServer.sendPlayerDisguise(clone.getUUID().toString(), clone.getName().getString(), "", "");
            *///?} else {
            clone.discard();
            //?}
        }

        if (((IPlayer) player).ls$isDead()) return;

        if (startedLevel != null && toBackPos != null) {
            LevelUtils.teleport(player, startedLevel, toBackPos, startedLooking[0], startedLooking[1]);
        }
        player.setGameMode(startedGameMode);
        ModifiableSound.WILDLIFE_SUPERPOWERS_ASTRAL_END.play(player, 0.3f, 1);
    }


    //? if <= 1.21 {
    /*public void onDamageClone(DamageSource source, float amount) {
     *///?} else {
    public void onDamageClone(ServerLevel level, DamageSource source, float amount) {
    //?}
        ServerPlayer player = getPlayer();
        if (player != null) {
            //? if <= 1.21 {
            /*((IPlayer) player).ls$hurt(source, amount);
             *///?} else {
            ((IPlayer) player).ls$hurt(level, source, amount);
            //?}
        }
        if (DAMAGE_CANCELS.get()) {
            deactivate();
        }
    }

    public void onChangeLives() {
        deactivate();
    }
}
