package net.mat0u5.lifeseries.entity.rideravager;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.RideRavagerAbility;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

//? if <= 1.21
//import net.mat0u5.lifeseries.mixin.LivingEntityAccessor;

public class RideRavager extends Ravager implements PlayerRideableJumping {
	public static final Identifier ID = IdentifierHelper.lifeseries("ride_ravager");
	public static final int CHARGE_TICKS = 5 * 20;
	private static final EntityDataAccessor<Boolean> MINING = SynchedEntityData.defineId(RideRavager.class, EntityDataSerializers.BOOLEAN);
	private static final double JUMP_VELOCITY = 0.7; // ~3 blocks jump
	private static final List<TagKey<Block>> NATURAL_TAGS = List.of(
			BlockTags.SCULK_REPLACEABLE, BlockTags.SAND, BlockTags.SNOW, BlockTags.ICE, BlockTags.WART_BLOCKS,
			BlockTags.OVERWORLD_NATURAL_LOGS, BlockTags.LEAVES, BlockTags.FLOWERS, BlockTags.REPLACEABLE_BY_TREES
	);

	//? if <= 1.20.3 {
	/*private static final Set<Block> BADLANDS_TERRACOTTA = Set.of(
			Blocks.TERRACOTTA, Blocks.WHITE_TERRACOTTA, Blocks.YELLOW_TERRACOTTA, Blocks.ORANGE_TERRACOTTA,
			Blocks.RED_TERRACOTTA, Blocks.BROWN_TERRACOTTA, Blocks.LIGHT_GRAY_TERRACOTTA
	);
	*///?}

	private UUID ownerUUID;
	private boolean jumpPending;
	private float clientCharge;
	private int chargeTicks;
	private final Map<UUID, Integer> lastHitTicks = new HashMap<>();

	public RideRavager(EntityType<? extends Ravager> type, Level level) {
		super(type, level);
		this.xpReward = 0;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Ravager.createAttributes().add(Attributes.MAX_HEALTH, 40);
	}

	//? if <= 1.20.3 {
	/*@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(MINING, false);
	}
	*///?} else {
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(MINING, false);
	}
	//?}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
	}

	public void setOwner(Player owner) {
		this.ownerUUID = owner.getUUID();
	}

	public boolean isMiningMode() {
		return this.entityData.get(MINING);
	}

	public void toggleMiningMode() {
		this.entityData.set(MINING, !isMiningMode());
		ModifiableSound sound = isMiningMode() ? ModifiableSound.FINALLIFE_RIDE_RAVAGER_MINING_MODE : ModifiableSound.FINALLIFE_RIDE_RAVAGER_NORMAL_MODE;
		sound.playFromWorld(level(), getX(), getY(), getZ(), SoundSource.PLAYERS, 0.2f, 1);
	}

	public void setClientCharge(float charge) {
		this.clientCharge = charge;
	}

	@Override
	public void tick() {
		super.tick();
		if (!(level() instanceof ServerLevel level)) return;

		if (ownerUUID == null) {
			discard();
			return;
		}
		if (tickCount % 80 == 0) {
			heal(1);
		}

		if (!(getControllingPassenger() instanceof Player rider)) return;

		chargeTicks = !isHoldingJump(rider) ? 0 : isGoingForward(rider) ? chargeTicks + 1 : Math.max(chargeTicks - 4, 0);
		if (isMiningMode() && isHoldingJump(rider)) {
			breakBlocksInFront(level, rider);
		}
		float charge = isMiningMode() ? 0 : Math.min((float) chargeTicks / CHARGE_TICKS, 1);
		Vec3 forward = Vec3.directionFromRotation(0, getYRot());
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1), entity -> entity != this && entity != rider && !entity.isSpectator() && !(entity instanceof ArmorStand) && tickCount - lastHitTicks.getOrDefault(entity.getUUID(), -20) >= 20 && entity.position().subtract(position()).dot(forward) > 0)) {
			attackEntity(level, rider, target, charge);
		}
	}

	private void attackEntity(ServerLevel level, Player rider, LivingEntity target, float charge) {
		lastHitTicks.put(target.getUUID(), tickCount);
		DamageSource source = level.damageSources().playerAttack(rider);
		//? if <= 1.21 {
		/*if (target.isInvulnerableTo(source)) return;
		target.hurt(source, 5);
		*///?} else {
		if (target.isInvulnerableTo(level, source)) return;
		target.hurtServer(level, source, 5);
		//?}
		level.broadcastEntityEvent(this, (byte) 4);
		Vec3 away = new Vec3(target.getX() - getX(), 0, target.getZ() - getZ()).normalize().scale(Mth.lerp(charge, 0.5, 4) * (1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)));
		target.setDeltaMovement(away.x, 0.4, away.z);
		//? if <= 26.2 {
		/*target.hurtMarked = true;
		*///?} else {
		target.syncVelocity = true;
		//?}
	}

	private void breakBlocksInFront(ServerLevel level, Player rider) {
		Direction facing = getDirection();
		BlockPos center = blockPosition();
		BlockPos from = center.relative(facing, 1).relative(facing.getClockWise(), 2);
		BlockPos to = center.relative(facing, 3).relative(facing.getCounterClockWise(), 2).above(3);
		for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
			BlockState state = level.getBlockState(pos);
			if (state.isAir() || !state.getFluidState().isEmpty() || state.getDestroySpeed(level, pos) < 0) continue;
			if (rider instanceof ServerPlayer player && level.mayInteract(player, pos)) {
				level.destroyBlock(pos, RideRavagerAbility.DROP_NATURAL_BLOCKS.get() || !isNatural(state), rider);
			}
		}
	}

	private static boolean isNatural(BlockState state) {
		//? if <= 1.20.3 {
		/*if (state.is(BlockTags.TERRACOTTA)) return BADLANDS_TERRACOTTA.contains(state.getBlock());
		*///?} else {
		if (state.is(BlockTags.TERRACOTTA)) return state.is(BlockTags.BADLANDS_TERRACOTTA);
		//?}
		return NATURAL_TAGS.stream().anyMatch(state::is);
	}

	private static boolean isHoldingJump(Player rider) {
		//? if <= 1.21 {
		/*return ((LivingEntityAccessor) rider).ls$isJumping();
		*///?} else {
		return rider instanceof ServerPlayer player && player.getLastClientInput().jump();
		//?}
	}

	private static boolean isGoingForward(Player rider) {
		//? if <= 1.21 {
		/*return rider.zza > 0;
		*///?} else {
		return rider instanceof ServerPlayer player && player.getLastClientInput().forward();
		//?}
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (isVehicle() || player.isSecondaryUseActive()) return super.mobInteract(player, hand);
		if (!level().isClientSide()) player.startRiding(this);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return super.canAddPassenger(passenger) && passenger.getUUID().equals(ownerUUID);
	}

	@Override
	protected void addPassenger(Entity passenger) {
		super.addPassenger(passenger);
		if (!level().isClientSide()) {
			ModifiableSound.FINALLIFE_RIDE_RAVAGER_MOUNT.playFromWorld(level(), getX(), getY(), getZ(), SoundSource.PLAYERS, 1, 1);
		}
	}

	@Override
	@Nullable
	public LivingEntity getControllingPassenger() {
		return getFirstPassenger() instanceof Player player ? player : null;
	}

	@Override
	protected void tickRidden(Player controller, Vec3 riddenInput) {
		super.tickRidden(controller, riddenInput);
		setRot(controller.getYRot(), Math.max(-45, Math.min(45, controller.getXRot())));
		this.yRotO = this.yBodyRot = this.yHeadRot = getYRot();
		if (jumpPending && onGround()) {
			jumpPending = false;
			setDeltaMovement(getDeltaMovement().x, JUMP_VELOCITY, getDeltaMovement().z);
		}
	}

	@Override
	protected Vec3 getRiddenInput(Player controller, Vec3 selfInput) {
		return new Vec3(controller.xxa * 0.5f, 0, controller.zza < 0 ? controller.zza * 0.25f : controller.zza);
	}

	@Override
	protected float getRiddenSpeed(Player controller) {
		float speed = RideRavagerAbility.SPEED.get().floatValue();
		return isMiningMode() ? speed * 0.75f * (1 + clientCharge * 0.25f) : speed * (1 + clientCharge * 0.65f);
	}

	@Override
	public void onPlayerJump(int jumpAmount) {
		jumpPending = true;
	}

	@Override
	public boolean canJump() {
		return true;
	}

	@Override
	public void handleStartJump(int jumpScale) {
	}

	@Override
	public void handleStopJump() {
	}

	@Override
	public void jumpFromGround() {
		if (!isVehicle()) {
			super.jumpFromGround();
		}
	}

	@Override
	public void checkDespawn() {
	}

	//? if <= 1.21.4 {
	/*@Override
	public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
		if (fallDistance > 1) {
			ModifiableSound.FINALLIFE_RIDE_RAVAGER_LAND.get().ifPresent(sound -> playSound(sound, 1, 1));
		}
		return super.causeFallDamage(fallDistance - 3, multiplier, source);
	}
	*///?} else {
	@Override
	public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
		if (fallDistance > 1) {
			ModifiableSound.FINALLIFE_RIDE_RAVAGER_LAND.get().ifPresent(sound -> playSound(sound, 1, 1));
		}
		return super.causeFallDamage(fallDistance - 3, multiplier, source);
	}
	//?}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModifiableSound.FINALLIFE_RIDE_RAVAGER_AMBIENT.get().orElse(null);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModifiableSound.FINALLIFE_RIDE_RAVAGER_HURT.get().orElse(null);
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModifiableSound.FINALLIFE_RIDE_RAVAGER_DEATH.get().orElse(null);
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		ModifiableSound.FINALLIFE_RIDE_RAVAGER_STEP.get().ifPresent(sound -> playSound(sound, 0.15f, 1));
	}
}
