package net.mat0u5.lifeseries.entity.triviabot;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.entity.triviabot.goal.TriviaBotGlideGoal;
import net.mat0u5.lifeseries.entity.triviabot.goal.TriviaBotLookAtPlayerGoal;
import net.mat0u5.lifeseries.entity.triviabot.goal.TriviaBotTeleportGoal;
import net.mat0u5.lifeseries.entity.triviabot.server.TriviaBotPathfinding;
import net.mat0u5.lifeseries.entity.triviabot.server.TriviaBotServerData;
import net.mat0u5.lifeseries.entity.triviabot.server.TriviaBotSounds;
import net.mat0u5.lifeseries.entity.triviabot.server.trivia.NiceLifeTriviaHandler;
import net.mat0u5.lifeseries.entity.triviabot.server.trivia.TriviaHandler;
import net.mat0u5.lifeseries.entity.triviabot.server.trivia.WildLifeTriviaHandler;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.trivia.InBetweenTriviaHandler;
import net.mat0u5.lifeseries.seasons.season.wildlife.WildLifeConfig;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

//? if <= 1.21.11 {
/*import net.minecraft.world.level.material.Fluid;
import net.minecraft.tags.TagKey;
*///?}

public class TriviaBot extends AmbientCreature {
    public static final Identifier DEFAULT_TEXTURE = IdentifierHelper.lifeseries("textures/entity/triviabot/triviabot.png");
    public static final Identifier SANTABOT_TEXTURE = IdentifierHelper.lifeseries("textures/entity/triviabot/santabot.png");
    public static final Identifier ID = IdentifierHelper.lifeseries("triviabot");

    public static final int STATIONARY_TP_COOLDOWN = 400; // No movement for 20 seconds teleports the bot
    public static final float MOVEMENT_SPEED = 0.45f;
    public static final int MAX_DISTANCE = 100;
    public static final ConfigRef<Boolean> CAN_START_RIDING = ConfigRef.of(() -> WildLifeConfig.get().WILDCARD_TRIVIA_BOTS_CAN_ENTER_BOATS);

    public TriviaBotClientData clientData = new TriviaBotClientData(this);
    public TriviaBotServerData serverData = new TriviaBotServerData(this);
    public TriviaBotSounds sounds = new TriviaBotSounds(this);
    public TriviaBotPathfinding pathfinding = new TriviaBotPathfinding(this);
    public TriviaHandler triviaHandler = new WildLifeTriviaHandler(this);

    private static final EntityDataAccessor<Boolean> submittedAnswer = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ranOutOfTime = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> answeredRight = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> interactedWith = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> gliding = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> analyzing = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> santaBot = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> inBetweenBot = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> waving = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> leaving = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> skinName = SynchedEntityData.defineId(TriviaBot.class, EntityDataSerializers.STRING);


    public TriviaBot(EntityType<? extends AmbientCreature> entityType, Level level) {
        super(entityType, level);
        if (!level.isClientSide()) {
            //? if <= 26.2 {
            /*this.setInvulnerable(true);
             *///?} else {
            this.setPermanentlyInvulnerable(true);
            //?}
            setPersistenceRequired();
            //? if <= 1.20.3 {
            /*this.setMaxUpStep(1.0F);
             *///?}
            if (LifeSeries.isSeason(Seasons.NICE_LIFE)) {
                triviaHandler = new NiceLifeTriviaHandler(this);
                setSantaBot(true);
                setInBetweenBot(false);
            }
            else if (LifeSeries.isSeason(Seasons.FINAL_LIFE)) {
                triviaHandler = new InBetweenTriviaHandler(this);
                setSantaBot(false);
                setInBetweenBot(true);
            }
            else {
                triviaHandler = new WildLifeTriviaHandler(this);
                setSantaBot(false);
                setInBetweenBot(false);
            }
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10000)
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                .add(Attributes.FLYING_SPEED, MOVEMENT_SPEED)
                //? if > 1.20.3 {
                .add(Attributes.STEP_HEIGHT, 1)
                .add(Attributes.SAFE_FALL_DISTANCE, 100)
                //?}
                //? if > 1.20.5 {
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1)
                //?}
                .add(Attributes.FOLLOW_RANGE, 100)
                .add(Attributes.ATTACK_DAMAGE, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new TriviaBotTeleportGoal(this));
        goalSelector.addGoal(1, new TriviaBotGlideGoal(this));
        goalSelector.addGoal(2, new TriviaBotLookAtPlayerGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        serverData.tick();
        clientData.tick();
    }

    /*
        Override vanilla things
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return triviaHandler.interactMob(player, hand);
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.PLAYERS;
    }
    
    @Override
    public Vec3 getFluidFallingAdjustedMovement(double gravity, boolean falling, Vec3 motion) {
        return motion;
    }

    @Override
    //? if <= 1.21.4 {
    /*protected boolean isAffectedByFluids() {
        return false;
    }
    *///?} else {
    public boolean isAffectedByFluids() {
        return false;
    }
    //?}

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isInWater() {
        return false;
    }

    @Override
    public void setSwimming(boolean swimming) {
        this.setSharedFlag(4, false);
    }

    @Override
    //? if <= 1.21.11 {
    /*public boolean updateFluidHeightAndDoFluidPushing(TagKey<Fluid> tag, double speed) {
    *///?} else {
    public boolean updateFluidInteraction() {
    //?}
        return false;
    }

    @Override
    protected boolean canRide(Entity entity) {
        if (this.noPhysics) return false;
        return CAN_START_RIDING.get();
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 multiplier) {
    }

    //? if <= 1.20 {
    /*@Override
    protected int calculateFallDamage(float f, float g) {
        return 0;
    }
    *///?}
    //? if <= 1.20.5 {
    /*@Override
    public boolean canChangeDimensions() {
        return false;
    }
    *///?} else {
    @Override
    public boolean canUsePortal(boolean allowVehicles) {
        return false;
    }
    //?}
    //? if < 1.20.3 {
    /*@Override
    public boolean ignoreExplosion() {
        return true;
    }
    *///?} else {
    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }
    //?}
    public float soundVolume() {
        return getSoundVolume();
    }
    public void setNavigation(PathNavigation newNavigation) {
        this.navigation = newNavigation;
    }
    public void setMoveControl(MoveControl newMoveControl) {
        this.moveControl = newMoveControl;
    }

    /*
    Data Tracker Stuff
     */
    //? if <= 1.20.3 {
    /*@Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ranOutOfTime, false);
        this.entityData.define(submittedAnswer, false);
        this.entityData.define(answeredRight, false);
        this.entityData.define(interactedWith, false);
        this.entityData.define(gliding, false);
        this.entityData.define(analyzing, -1);
        this.entityData.define(santaBot, false);
        this.entityData.define(inBetweenBot, false);
        this.entityData.define(waving, -1);
        this.entityData.define(leaving, false);
        this.entityData.define(skinName, "");
    }
    *///?} else {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ranOutOfTime, false);
        builder.define(submittedAnswer, false);
        builder.define(answeredRight, false);
        builder.define(interactedWith, false);
        builder.define(gliding, false);
        builder.define(analyzing, -1);
        builder.define(santaBot, false);
        builder.define(inBetweenBot, false);
        builder.define(waving, -1);
        builder.define(leaving, false);
        builder.define(skinName, "");
    }
    //?}
    public void setRanOutOfTime(boolean value) {
        this.entityData.set(ranOutOfTime, value);
    }
    public void setSubmittedAnswer(boolean value) {
        this.entityData.set(submittedAnswer, value);
    }
    public void setAnsweredRight(boolean value) {
        this.entityData.set(answeredRight, value);
    }
    public void setInteractedWith(boolean value) {
        this.entityData.set(interactedWith, value);
    }
    public void setGliding(boolean value) {
        this.entityData.set(gliding, value);
    }
    public void setAnalyzingTime(int value) {
        this.entityData.set(analyzing, value);
    }
    public void setSantaBot(boolean value) {
        this.entityData.set(santaBot, value);
    }
    public void setInBetweenBot(boolean value) {
        this.entityData.set(inBetweenBot, value);
    }
    public void setWaving(int value) {
        this.entityData.set(waving, value);
    }
    public void setLeaving(boolean value) {
        this.entityData.set(leaving, value);
    }
    public void setSkinName(String value) {
        this.entityData.set(skinName, value);
    }

    public boolean ranOutOfTime() {
        return this.entityData.get(ranOutOfTime);
    }
    public boolean submittedAnswer() {
        return this.entityData.get(submittedAnswer);
    }
    public boolean answeredRight() {
        return this.entityData.get(answeredRight);
    }
    public boolean interactedWith() {
        return this.entityData.get(interactedWith);
    }
    public boolean isBotGliding() {
        return this.entityData.get(gliding);
    }
    public int getAnalyzingTime() {
        return this.entityData.get(analyzing);
    }
    public boolean santaBot() {
        return this.entityData.get(santaBot);
    }
    public boolean inBetweenBot() {
        return this.entityData.get(inBetweenBot);
    }
    public boolean defaultBot() {
        return !santaBot() && !inBetweenBot();
    }
    public int waving() {
        return this.entityData.get(waving);
    }
    public boolean leaving() {
        return this.entityData.get(leaving);
    }
    public String getSkinName() {
        return this.entityData.get(skinName);
    }
}
