package net.mat0u5.lifeseries.entity.snail;

import net.mat0u5.lifeseries.entity.snail.goal.*;
import net.mat0u5.lifeseries.entity.snail.server.SnailPathfinding;
import net.mat0u5.lifeseries.entity.snail.server.SnailServerData;
import net.mat0u5.lifeseries.entity.snail.server.SnailSounds;
import net.mat0u5.lifeseries.seasons.season.wildlife.WildLifeConfig;
import net.mat0u5.lifeseries.utils.interfaces.IEntity;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import static net.mat0u5.lifeseries.LifeSeries.currentSession;

//? if <= 1.20
//import net.minecraft.world.entity.LivingEntity;

public class Snail extends Monster {
    public static final Identifier DEFAULT_TEXTURE = IdentifierHelper.lifeseries("textures/entity/snail/default.png");
    public static final Identifier TRIVIA_TEXTURE = IdentifierHelper.lifeseries("textures/entity/snail/trivia.png");
    public static final Identifier ZOMBIE_TEXTURE = IdentifierHelper.lifeseries("textures/entity/snail/zombie.png");
    public static final Identifier ID = IdentifierHelper.lifeseries("snail");
    public static final ConfigRef<Double> GLOBAL_SPEED_MULTIPLIER = ConfigRef.of(() -> WildLifeConfig.get().WILDCARD_SNAILS_SPEED_MULTIPLIER);
    public static final ConfigRef<Boolean> SHOULD_DROWN_PLAYER = ConfigRef.of(() -> WildLifeConfig.get().WILDCARD_SNAILS_DROWN_PLAYERS);
    public static final ConfigRef<Boolean> ALLOW_POTION_EFFECTS = ConfigRef.of(() -> WildLifeConfig.get().WILDCARD_SNAILS_EFFECTS);
    public static final ConfigRef<Boolean> KILL_ANY_PLAYER = ConfigRef.of(() -> WildLifeConfig.get().WILDCARD_SNAILS_KILL_ANY_PLAYER);

    private static final EntityDataAccessor<Boolean> attacking = SynchedEntityData.defineId(Snail.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> flying = SynchedEntityData.defineId(Snail.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> gliding = SynchedEntityData.defineId(Snail.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> landing = SynchedEntityData.defineId(Snail.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> mining = SynchedEntityData.defineId(Snail.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> fromTrivia = SynchedEntityData.defineId(Snail.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> skinName = SynchedEntityData.defineId(Snail.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> playerDead = SynchedEntityData.defineId(Snail.class, EntityDataSerializers.BOOLEAN);

    public static final float MOVEMENT_SPEED = 0.35f;
    public static final float FLYING_SPEED = 0.3f;
    public static final int STATIONARY_TP_COOLDOWN = 400; // No movement for 20 seconds teleports the snail
    public static final int TP_MIN_RANGE = 75;
    public static final int MAX_DISTANCE = 150; // Distance over this teleports the snail to the player
    public static final int JUMP_COOLDOWN_SHORT = 10;
    public static final int JUMP_COOLDOWN_LONG = 30;
    public static final int JUMP_RANGE_SQUARED = 14;

    public SnailServerData serverData = new SnailServerData(this);
    public SnailSounds sounds = new SnailSounds(this);
    public SnailPathfinding pathfinding = new SnailPathfinding(this);
    public SnailClientData clientData = new SnailClientData(this);
    public boolean standStill = false;

    public Snail(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        //? if <= 26.2 {
        /*this.setInvulnerable(true);
        *///?} else {
        this.setPermanentlyInvulnerable(true);
        //?}
        setPersistenceRequired();
        //? if <= 1.20.3 {
        /*this.setMaxUpStep(1.2F);
        *///?}
        if (!level.isClientSide()) {
            this.setSnailFlying(true);
            this.pathfinding.updateNavigation();
            this.pathfinding.updateMoveControl();
        }
    }

    @Override
    protected Component getTypeName() {
        return serverData.getDefaultName();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10000)
                .add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
                .add(Attributes.FLYING_SPEED, FLYING_SPEED)
                //? if > 1.20.3 {
                .add(Attributes.STEP_HEIGHT, 1.2)
                .add(Attributes.SAFE_FALL_DISTANCE, 100)
                //?}
                //? if > 1.20.5 {
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1)
                //?}
                .add(Attributes.FOLLOW_RANGE, 150)
                .add(Attributes.ATTACK_DAMAGE, 20);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new SnailTeleportGoal(this));

        goalSelector.addGoal(1, new MeleeAttackGoal(this, MOVEMENT_SPEED, true));

        goalSelector.addGoal(2, new SnailLandGoal(this));
        goalSelector.addGoal(3, new SnailMineTowardsPlayerGoal(this));
        goalSelector.addGoal(4, new SnailFlyGoal(this));
        goalSelector.addGoal(5, new SnailGlideGoal(this));
        goalSelector.addGoal(6, new SnailJumpAttackPlayerGoal(this));
        goalSelector.addGoal(7, new SnailStartFlyingGoal(this));

        goalSelector.addGoal(8, new SnailBlockInteractGoal(this));
        goalSelector.addGoal(9, new SnailPushEntitiesGoal(this));
        goalSelector.addGoal(10, new SnailPushProjectilesGoal(this));
    }

    @Override
    public void tick() {
        serverData.tick();
        clientData.tick();
        super.tick();
    }

    @Override
    public void travel(Vec3 input) {
        if (isStandingStill()) {
            input = Vec3.ZERO;
            setDeltaMovement(getDeltaMovement().multiply(0.5, isSnailFlying() ? 0.5 : 1, 0.5));
        }
        super.travel(input);
    }

    public boolean isPaused() {
        return currentSession.statusPaused();
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    /*
        Override vanilla things
     */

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
    public boolean isInWater() {
        return false;
    }

    @Override
    public void setSwimming(boolean swimming) {
        this.setSharedFlag(4, false);
    }

    public boolean isInLavaLocal = false;

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    //? if <= 1.21.11 {
    /*@Override
    public boolean updateFluidHeightAndDoFluidPushing(TagKey<Fluid> tag, double speed) {
        boolean returnValue = super.updateFluidHeightAndDoFluidPushing(tag, speed);
        if (FluidTags.LAVA != tag) {
            isInLavaLocal = false;
            return returnValue;
        }
    *///?} else {
    public boolean updateFluidInteraction() {
        boolean returnValue = super.updateFluidInteraction();
        TagKey<Fluid> tag = FluidTags.LAVA;
        if (this instanceof IEntity accessor) {
            if (!accessor.ls$getEntityFluidInteraction().isInFluid(tag)) {
                isInLavaLocal = false;
                return returnValue;
            }
        }
    //?}

        if (this.touchingUnloadedChunk()) {
            isInLavaLocal = false;
            return returnValue;
        }
        AABB box = this.getBoundingBox().deflate(0.001);
        int i = Mth.floor(box.minX);
        int j = Mth.ceil(box.maxX);
        int k = Mth.floor(box.minY);
        int l = Mth.ceil(box.maxY);
        int m = Mth.floor(box.minZ);
        int n = Mth.ceil(box.maxZ);
        double d = 0.0;
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        for(int p = i; p < j; ++p) {
            for(int q = k; q < l; ++q) {
                for(int r = m; r < n; ++r) {
                    mutable.set(p, q, r);
                    FluidState fluidState = level().getFluidState(mutable);
                    if (fluidState.is(tag)) {
                        double e = q + fluidState.getHeight(this.level(), mutable);
                        if (e >= box.minY) {
                            d = Math.max(e - box.minY, d);
                        }
                    }
                }
            }
        }

        isInLavaLocal = d > 0.0;
        return returnValue;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        pathfinding.cleanup();
    }

    @Override
    protected boolean canRide(Entity entity) {
        return false;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 multiplier) {
    }

    //? if <= 1.20.3 {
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

    @Override
    public boolean addEffect(MobEffectInstance effect, @Nullable Entity source) {
        if (ALLOW_POTION_EFFECTS.get()) {
            return super.addEffect(effect, source);
        }
        return false;
    }

    //? if <= 1.20 {
    /*@Override
    public boolean isWithinMeleeAttackRange(final LivingEntity target) {
        return this.getBoundingBox().intersects(target.getBoundingBox());
    }
    *///?} else if <= 1.21.9 {
    /*@Override
    protected AABB getAttackBoundingBox() {
        return this.getBoundingBox();
    }
    *///?} else {
    @Override
    protected AABB getAttackBoundingBox(final double horizontalExpansion) {
        return this.getBoundingBox();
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
        this.entityData.define(attacking, false);
        this.entityData.define(flying, false);
        this.entityData.define(gliding, false);
        this.entityData.define(landing, false);
        this.entityData.define(mining, false);
        this.entityData.define(fromTrivia, false);
        this.entityData.define(skinName, "");
        this.entityData.define(playerDead, false);
    }
    *///?} else {
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(attacking, false);
        builder.define(flying, false);
        builder.define(gliding, false);
        builder.define(landing, false);
        builder.define(mining, false);
        builder.define(fromTrivia, false);
        builder.define(skinName, "");
        builder.define(playerDead, false);
    }
    //?}
    public void setSnailAttacking(boolean value) {
        this.entityData.set(attacking, value);
    }
    public void setSnailFlying(boolean value) {
        this.entityData.set(flying, value);
    }
    public void setSnailGliding(boolean value) {
        this.entityData.set(gliding, value);
    }
    public void setSnailLanding(boolean value) {
        this.entityData.set(landing, value);
    }
    public void setSnailMining(boolean value) {
        this.entityData.set(mining, value);
    }
    public void setFromTrivia(boolean value) {
        this.entityData.set(fromTrivia, value);
    }
    public void setSkinName(String value) {
        this.entityData.set(skinName, value);
    }
    public void setBoundPlayerDead(boolean value) {
        this.entityData.set(playerDead, value);
    }

    public boolean isStandingStill() {
        return standStill && isSnailAttacking();
    }
    public boolean isSnailAttacking() {
        return this.entityData.get(attacking);
    }
    public boolean isSnailFlying() {
        return this.entityData.get(flying);
    }
    public boolean isSnailGliding() {
        return this.entityData.get(gliding);
    }
    public boolean isSnailLanding() {
        return this.entityData.get(landing);
    }
    public boolean isSnailMining() {
        return this.entityData.get(mining);
    }
    public boolean isFromTrivia() {
        return this.entityData.get(fromTrivia);
    }
    public String getSkinName() {
        return this.entityData.get(skinName);
    }
    public boolean isBoundPlayerDead() {
        return this.entityData.get(playerDead);
    }
}
