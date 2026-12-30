package net.mat0u5.lifeseries.entity.snail;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.entity.snail.goal.SnailJumpAttackPlayerGoal;
import net.mat0u5.lifeseries.entity.snail.server.SnailServerData;
import net.mat0u5.lifeseries.entity.snail.server.SnailSounds;
import net.mat0u5.lifeseries.registries.MobRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SnailProtectAbility;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.snails.Snails;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.lifeseries.utils.world.AnimationUtils;
import net.mat0u5.matlib.utils.player.AttributeUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static net.mat0u5.matlib.MatLib.server;

//? if <= 1.21.4 {
/*import net.minecraft.world.level.ChunkPos;
*///?} else {
import net.mat0u5.matlib.utils.world.LevelUtils;
//?}
//? if <= 1.21.5 {
/*import net.minecraft.nbt.CompoundTag;
*///?} else {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

public class SnailProtectEntity extends Snail {
	public static final Identifier ID = IdentifierHelper.lifeseries("snail_protect");
	private static final double SPEED = 0.30;
	private static final double HEALTH = 20;
	private static final double KNOCKBACK = 0.5;
	private static final double HIT_DISTANCE = 0.05;
	private static final double RETURN_DISTANCE = 0.5;
	private static final int MAX_OWNER_DISTANCE = 100;
	private static final int PROTECT_STATIONARY_TP_COOLDOWN = 200;

	private UUID ownerUUID;
	private final Goal jumpGoal = new SnailJumpAttackPlayerGoal(this);
	private boolean landed; // Only starts moving once it touches the ground
	private boolean returningToOwner;
	private int cannotWalkTicks;
	private int stuckTicks;
	private int withoutOwnerTicks;
	private BlockPos lastBlockPos = BlockPos.ZERO;
	@Nullable
	private Vec3 bedPos; // after the owner dies while the snail is away

	public SnailProtectEntity(EntityType<? extends Monster> entityType, Level level) {
		super(entityType, level);
		serverData = new SnailProtectServerData();
		sounds = new ProtectSounds();
		//? if <= 26.2 {
		/*setInvulnerable(false);
		*///?} else {
		setPermanentlyInvulnerable(false);
		//?}
		AttributeUtils.MAX_HEALTH.of(this).set(HEALTH);
		setHealth(getMaxHealth());
		setSnailGliding(false);
		setSnailFlying(false);
		xpReward = 0;
	}

	private SnailProtectEntity(ServerPlayer owner, Level level) {
		this(MobRegistry.SNAIL_PROTECT, level);
		ownerUUID = owner.getUUID();
		serverData.updateSkin(owner);
		serverData.updateSnailName();
		setPos(owner.getX(), owner.getEyeY() - getBbHeight() / 2, owner.getZ());
	}

	public SnailProtectEntity(ServerPlayer owner, ServerPlayer target) {
		this(owner, owner.level());
		serverData.setBoundPlayerUUID(target.getUUID());
		lookDirection(target.position().subtract(position()), 360);
	}

	@Override
	protected void registerGoals() {
	}

	private class SnailProtectServerData extends SnailServerData {
		private SnailProtectServerData() {
			super(SnailProtectEntity.this);
		}

		@Override
		public void tick() {
			if (level().isClientSide()) return;
			withoutOwnerTicks++;
			ServerPlayer owner = PlayerUtils.getPlayer(ownerUUID);
			boolean unwanted = bedPos != null && owner != null && !SnailProtectAbility.claimBedSnail(owner, SnailProtectEntity.this) && ((IPlayer) owner).ls$isAlive();
			if (bedPos == null ? withoutOwnerTicks > 20 : unwanted) {
				discard();
				return;
			}
			boolean mining = isSnailMining();
			if (mining) {
				pathfinding.setNavigationFlying();
			}
			pathfinding.tick();
			if (mining) {
				pathfinding.setNavigationMining();
			}
			if (landed) {
				handleHighVelocity();
			}
			chunkLoading();
			sounds.playSounds();
			if (bedPos != null && !isPaused()) {
				tickBed();
			}
		}

		@Override
		public void chunkLoading() {
			if (bedPos == null) {
				super.chunkLoading();
			}
			else if (!isAtBed() && level() instanceof ServerLevel level) {
				//? if <= 1.21.4 {
				/*level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(blockPosition()), 2, blockPosition());
				*///?} else {
				level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, LevelUtils.chunkPosFromBlockPos(blockPosition()), 2);
				//?}
			}
		}

		@Override
		public Vec3 getPlayerPos() {
			return bedPos != null ? bedPos : super.getPlayerPos();
		}

		@Override
		public void updateSnailName() {
			snailName = Component.nullToEmpty(Snails.getSnailName(PlayerUtils.getPlayer(ownerUUID)));
		}

		@Override
		public boolean isNerfed() {
			return false;
		}

		@Override
		public boolean shouldPathfind() {
			return bedPos != null || getBoundPlayer() != null;
		}

		@Override
		public boolean prefersFlyingOver(Path groundPath, Vec3 targetPos) {
			return groundPath.getNodeCount() > position().distanceTo(targetPos)*1.5 + 10;
		}
	}

	private class ProtectSounds extends SnailSounds {
		private ProtectSounds() {
			super(SnailProtectEntity.this);
		}

		@Override
		public void playRandomSound(ModifiableSound sound, float volume) {
			// Switch out the wild life snail sounds for final life ones.
			super.playRandomSound(switch (sound) {
				case WILDLIFE_SNAIL_ATTACK -> ModifiableSound.FINALLIFE_SNAIL_PROTECT_ATTACK;
				case WILDLIFE_SNAIL_BURN -> ModifiableSound.FINALLIFE_SNAIL_PROTECT_BURN;
				case WILDLIFE_SNAIL_DROWN -> ModifiableSound.FINALLIFE_SNAIL_PROTECT_DROWN;
				case WILDLIFE_SNAIL_FALL -> ModifiableSound.FINALLIFE_SNAIL_PROTECT_FALL;
				case WILDLIFE_SNAIL_FLY -> ModifiableSound.FINALLIFE_SNAIL_PROTECT_FLY;
				case WILDLIFE_SNAIL_LAVA -> ModifiableSound.FINALLIFE_SNAIL_PROTECT_LAVA;
				case WILDLIFE_SNAIL_PROPELLER -> ModifiableSound.FINALLIFE_SNAIL_PROTECT_PROPELLER;
				case WILDLIFE_SNAIL_WALK -> ModifiableSound.FINALLIFE_SNAIL_PROTECT_WALK;
				default -> sound;
			}, volume);
		}
	}

	// Returns true if should return to owner.
	public boolean tickProtect(ServerPlayer owner) {
		withoutOwnerTicks = 0;
		if (isPaused()) return false;

		if (!returningToOwner && !canChaseTarget(serverData.getBoundPlayer())) {
			startReturning();
		}

		ServerPlayer target = returningToOwner ? owner : serverData.getBoundPlayer();

		if (getBoundingBox().inflate(returningToOwner ? RETURN_DISTANCE : HIT_DISTANCE).intersects(target.getBoundingBox())) {
			if (returningToOwner) return true;
			attackPlayer(target);
			startReturning();
			return false;
		}
		if (landed) {
			updateMovementMode(target.position());
		}
		return false;
	}

	private boolean canChaseTarget(ServerPlayer target) {
		return target != null && target.isAlive() && !target.isSpectator() && target.level() == level();
	}

	private void startReturning() {
		returningToOwner = true;
		goalSelector.removeGoal(jumpGoal);
		serverData.setBoundPlayerUUID(ownerUUID);
		getNavigation().stop();
	}

	public SnailProtectEntity startTrackingBed(ServerPlayer owner) {
		//? if <= 1.21.4 {
		/*BlockPos pos = owner.getRespawnPosition();
		ServerLevel level = server.getLevel(owner.getRespawnDimension());
		*///?} else {
		ServerPlayer.RespawnConfig respawn = owner.getRespawnConfig();
		if (respawn == null) return this;
		//? if <= 1.21.6 {
		/*BlockPos pos = respawn.pos();
		ServerLevel level = server.getLevel(respawn.dimension());
		*///?} else {
		BlockPos pos = respawn.respawnData().pos();
		ServerLevel level = server.getLevel(respawn.respawnData().dimension());
		//?}
		//?}
		if (pos == null || level == null) return this;

		SnailProtectEntity snail = new SnailProtectEntity(owner, level);
		snail.setBedPos(pos);
		snail.setPos(level == level() ? position() : snail.bedPos);
		level.addFreshEntity(snail);
		discard();
		return snail;
	}

	public boolean isTrackingBed() {
		return bedPos != null;
	}

	public boolean canBePickedUp(ServerPlayer owner) {
		return !isRemoved() && owner.isAlive() && !owner.isSpectator() && owner.level() == level() && getBoundingBox().inflate(RETURN_DISTANCE).intersects(owner.getBoundingBox());
	}

	private void setBedPos(BlockPos pos) {
		bedPos = Vec3.atBottomCenterOf(pos).add(0, 0.5625, 0);
		//? if <= 26.2 {
		/*setInvulnerable(true);
		*///?} else {
		setPermanentlyInvulnerable(true);
		//?}
	}

	private boolean isAtBed() {
		return position().distanceTo(bedPos) < 0.6;
	}

	private void tickBed() {
		if (isAtBed()) {
			getNavigation().stop();
			setSnailMining(false);
			setSnailFlying(false);
			setSnailGliding(false);
		}
		else if (isStuck() || position().distanceTo(bedPos) > MAX_OWNER_DISTANCE) {
			teleportEffects();
			teleportTo(bedPos.x, bedPos.y, bedPos.z);
			teleportEffects();
		}
		else if (landed) {
			updateMovementMode(bedPos);
		}
	}

	private void attackPlayer(ServerPlayer player) {
		Vec3 movement = player.getDeltaMovement();
		float damage = SnailProtectAbility.DAMAGE.get().floatValue() * 2;
		DamageSource source = new DamageSource(damageSources().mobAttack(this).typeHolder(), this) {
			@Override
			public boolean scalesWithDifficulty() {
				return false;
			}
		};
		//? if <= 1.21 {
		/*player.hurt(source, damage);
		*///?} else {
		player.hurtServer((ServerLevel) level(), source, damage);
		//?}
		player.setDeltaMovement(movement);
		Vec3 away = player.position().subtract(position());
		//? if <= 26.1 {
		/*player.knockback(KNOCKBACK, -away.x, -away.z);
		*///?} else {
		player.knockback(KNOCKBACK, -away.x, -away.z, damageSources().mobAttack(this), 0);
		//?}
		//? if <= 26.2 {
		/*player.hurtMarked = true;
		*///?} else {
		player.syncVelocity = true;
		//?}
		ModifiableSound.FINALLIFE_SNAIL_PROTECT_HIT.playFromEntity(this, 1, 1);
	}

	private boolean hasLanded() {
		if (onGround() || !level().getFluidState(blockPosition()).isEmpty()) return true;
		BlockPos ground = pathfinding.getGroundBlockOrFluid();
		return ground == null || level().getFluidState(ground).is(FluidTags.LAVA);
	}

	private void updateMovementMode(Vec3 targetPos) {
		boolean canWalk = pathfinding.canPathToPlayer(false);
		boolean canFly = pathfinding.canPathToPlayer(true);
		cannotWalkTicks = canWalk ? 0 : cannotWalkTicks + 1;
		boolean startFlying = cannotWalkTicks > 10;
		boolean keepFlying = (isSnailFlying() || isSnailMining()) && (!canWalk || getY()<targetPos.y);
		double groundDistance = pathfinding.getDistanceToGroundBlock();

		setSnailMining(startFlying && !canFly);
		setSnailFlying(!isSnailMining() && (startFlying || keepFlying));
		setSnailGliding(!isSnailMining() && !isSnailFlying() && !onGround() && getDeltaMovement().y < 0 && (groundDistance > 2 || Double.isInfinite(groundDistance)));
		pathfinding.updateNavigation();
		if (tickCount % 5 == 0 && (isSnailMining() || isSnailFlying() || onGround())) {
			getNavigation().moveTo(targetPos.x, targetPos.y, targetPos.z, 1);
		}
	}

	public boolean shouldGiveUp(ServerPlayer owner) {
		if (isPaused()) return false;
		if (isStuck()) return true;
		ServerPlayer target = serverData.getBoundPlayer();
		boolean targetTooFar = canChaseTarget(target) && distanceTo(target) > MAX_DISTANCE;
		return targetTooFar || owner.level() != level() || distanceTo(owner) > MAX_OWNER_DISTANCE;
	}

	private boolean isStuck() {
		stuckTicks = blockPosition().equals(lastBlockPos) ? stuckTicks + 1 : 0;
		lastBlockPos = blockPosition();
		return stuckTicks > PROTECT_STATIONARY_TP_COOLDOWN;
	}

	public void teleportEffects() {
		ModifiableSound.FINALLIFE_SNAIL_PROTECT_TELEPORT.playFromEntity(this, getSoundVolume(), getVoicePitch());
		AnimationUtils.spawnTeleportParticles((ServerLevel) level(), position());
	}

	@Override
	public void travel(Vec3 input) {
		if (level().isClientSide()) {
			super.travel(input);
			return;
		}
		Vec3 targetPos = getHeadingPos();
		Vec3 movement = getDeltaMovement();
		Vec3 wantedPos = targetPos == null || isPaused() || isDeadOrDying() || isStandingStill() ? Vec3.ZERO : movementTowards(targetPos);
		double control = onGround() ? 0.45 : isWalking() ? 0.09 : 0.25;
		if (!landed) control = 0;
		setDeltaMovement(movement.add(wantedPos.scale(control)));
		move(MoverType.SELF, getDeltaMovement());
		Vec3 newMovement = getDeltaMovement();
		double newY = isWalking() ? (newMovement.y - 0.08) * 0.98 : newMovement.y * (1 - control);
		setDeltaMovement(newMovement.x * (1 - control), newY, newMovement.z * (1 - control));
		if (!landed && hasLanded()) {
			landed = true;
			if (!returningToOwner && bedPos == null) goalSelector.addGoal(0, jumpGoal);
		}
		lookDirection(wantedPos, 30);
	}

	@Nullable
	private Vec3 getHeadingPos() {
		if (bedPos != null) return bedPos;
		LivingEntity target = serverData.getBoundEntity();
		return target == null ? null : target.position().add(0, (target.getBbHeight() - getBbHeight()) / 2, 0);
	}

	private Vec3 movementTowards(Vec3 targetPos) {
		Path path = getNavigation().getPath();
		Vec3 headingPos = path == null || path.isDone() || isSnailGliding() ? targetPos : path.getNextEntityPos(this);
		Vec3 pathVector = headingPos.subtract(position());
		if (isWalking()) {
			pathVector = pathVector.multiply(1, 0, 1);
		}
		return pathVector.normalize().scale(Math.min(SPEED, pathVector.length()));
	}

	private boolean isWalking() {
		return !isSnailFlying() && !isSnailMining() && !isSnailGliding();
	}

	private void lookDirection(Vec3 direction, float maxTurn) {
		if (direction.horizontalDistanceSqr() < 1.0E-4) return;
		float yaw = (float) (Mth.atan2(direction.z, direction.x)*Mth.RAD_TO_DEG)- 90;
		setYRot(Mth.approachDegrees(getYRot(), yaw, maxTurn));
		setYBodyRot(getYRot());
		setYHeadRot(getYRot());
	}

	private boolean isOwner(Entity entity) {
		return entity != null && entity.getUUID().equals(ownerUUID);
	}

	@Override
	protected float getBlockSpeedFactor() {
		return 1;
	}

	@Override
	//? if <= 1.21 {
	/*public boolean hurt(DamageSource source, float amount) {
		return !isOwner(source.getEntity()) && super.hurt(source, amount);
	}
	*///?} else {
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return !isOwner(source.getEntity()) && super.hurtServer(level, source, amount);
	}
	//?}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModifiableSound.FINALLIFE_SNAIL_PROTECT_HURT.get().orElse(null);
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModifiableSound.FINALLIFE_SNAIL_PROTECT_DEATH.get().orElse(null);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(Entity entity) {
	}

	@Override
	public void checkDespawn() {
	}

	@Override
	public boolean shouldBeSaved() {
		return bedPos != null && super.shouldBeSaved();
	}

	@Override
	//? if <= 1.21.5 {
	/*public void addAdditionalSaveData(CompoundTag output) {
	*///?} else {
	protected void addAdditionalSaveData(ValueOutput output) {
	//?}
		super.addAdditionalSaveData(output);
		if (bedPos == null) return;
		output.putString("SnailOwner", ownerUUID.toString());
		output.putString("SnailSkin", getSkinName());
		output.putLong("SnailBed", BlockPos.containing(bedPos).asLong());
	}

	@Override
	//? if <= 1.21.5 {
	/*public void readAdditionalSaveData(CompoundTag input) {
	*///?} else {
	protected void readAdditionalSaveData(ValueInput input) {
	//?}
		super.readAdditionalSaveData(input);
		//? if <= 1.21.4 {
		/*String owner = input.getString("SnailOwner");
		String skin = input.getString("SnailSkin");
		long bed = input.getLong("SnailBed");
		*///?} else {
		String owner = input.getStringOr("SnailOwner", "");
		String skin = input.getStringOr("SnailSkin", "");
		long bed = input.getLongOr("SnailBed", 0);
		//?}
		if (owner.isEmpty()) return;
		ownerUUID = UUID.fromString(owner);
		setSkinName(skin);
		setBedPos(BlockPos.of(bed));
	}
}
