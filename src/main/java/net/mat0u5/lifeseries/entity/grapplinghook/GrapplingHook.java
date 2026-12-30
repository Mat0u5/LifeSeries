package net.mat0u5.lifeseries.entity.grapplinghook;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.registries.MobRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.GrapplingCrossbowAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.ThrowEndCrystalsAbility;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

//? if <= 1.21.5 {
/*import net.minecraft.nbt.CompoundTag;
*///?} else {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}
//? if >= 1.21.2 {
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
//?}

// Similar to vanilla FishingHook
public class GrapplingHook extends Entity implements ItemSupplier {
	public static final Identifier ID = IdentifierHelper.lifeseries("grappling_hook");
	private static final EntityDataAccessor<Integer> DATA_OWNER = SynchedEntityData.defineId(GrapplingHook.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_HOOKED_ENTITY = SynchedEntityData.defineId(GrapplingHook.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_HOOKED_IN_BLOCK = SynchedEntityData.defineId(GrapplingHook.class, EntityDataSerializers.BOOLEAN);
	public static final double THROW_SPEED = 4;
	private static final double PULL_STRENGTH = 0.25; // Fishing rod uses 0.1
	@Nullable
	private Entity hookedIn;
	private final ItemStack item = new ItemStack(Items.TRIPWIRE_HOOK);
	private double range;
	private double travelled;

	public GrapplingHook(EntityType<? extends GrapplingHook> type, Level level) {
		super(type, level);
		//? if <= 1.21 {
		/*noCulling = true;
		*///?}
	}

	public GrapplingHook(ServerPlayer player, double range) {
		this(MobRegistry.GRAPPLING_HOOK, player.level());
		this.setOwner(player);
		this.range = range;
		this.setPos(player.getEyePosition().subtract(0, 0.1, 0));
		this.setDeltaMovement(player.getLookAngle().scale(THROW_SPEED));
	}

	//? if <= 1.20.3 {
	/*@Override
	protected void defineSynchedData() {
		entityData.define(DATA_OWNER, 0);
		entityData.define(DATA_HOOKED_ENTITY, 0);
		entityData.define(DATA_HOOKED_IN_BLOCK, false);
	}
	*///?} else {
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		entityData.define(DATA_OWNER, 0);
		entityData.define(DATA_HOOKED_ENTITY, 0);
		entityData.define(DATA_HOOKED_IN_BLOCK, false);
	}
	//?}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		if (DATA_HOOKED_ENTITY.equals(accessor)) {
			int id = this.getEntityData().get(DATA_HOOKED_ENTITY);
			this.hookedIn = id > 0 ? this.level().getEntity(id - 1) : null;
		}
		super.onSyncedDataUpdated(accessor);
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < 128 * 128;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) return;
		if (!(this.getPlayerOwner() instanceof ServerPlayer owner)) {
			this.discard();
			return;
		}
		if (this.shouldStopGrappling(owner)) return;
		if (this.hookedIn != null) {
			if (!this.hookedIn.isRemoved() && this.hookedIn.isAlive() && !this.hookedIn.isSpectator()) {
				this.setPos(this.hookedIn.getX(), this.hookedIn.getY(0.8), this.hookedIn.getZ());
			}
			else {
				this.discard();
			}
			return;
		}
		if (this.isHooked()) return;
		this.checkCollision();
		if (this.isHooked() || this.isRemoved()) return;
		Vec3 movement = this.getDeltaMovement();
		this.setPos(this.position().add(movement));
		this.travelled += movement.length();
		if (this.travelled >= this.range) {
			this.discard();
		}
	}

	private boolean shouldStopGrappling(ServerPlayer owner) {
		if (owner.isAlive() && !owner.isSpectator() && owner.level() == this.level()) {
			if (GrapplingCrossbowAbility.holdsCrossbow(owner) && AbilityManager.hasAbility(owner, Abilities.GRAPPLING_CROSSBOW) && this.distanceToSqr(owner) <= 4 * this.range * this.range) {
				return false;
			}
		}
		this.discard();
		return true;
	}

	private void checkCollision() {
		HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
		if (hitResult instanceof EntityHitResult entityHitResult) {
			this.onHitEntity(entityHitResult);
		}
		else if (hitResult instanceof BlockHitResult blockHitResult && hitResult.getType() != HitResult.Type.MISS) {
			this.onHitBlock(blockHitResult);
		}
	}

	private boolean canHitEntity(Entity entity) {
		return entity != this.getPlayerOwner() && entity.isAlive() && entity.isPickable() && !entity.isSpectator();
	}

	private void onHitEntity(EntityHitResult hitResult) {
		Entity entity = hitResult.getEntity();
		if (this.hook(new Vec3(entity.getX(), entity.getY(0.8), entity.getZ()))) {
			this.setHookedEntity(entity);
		}
	}

	private void onHitBlock(BlockHitResult hitResult) {
		if (this.hook(hitResult.getLocation().subtract(this.getDeltaMovement().normalize().scale(0.1)))) {
			this.getEntityData().set(DATA_HOOKED_IN_BLOCK, true);
		}
	}

	private boolean hook(Vec3 pos) {
		if (!(this.getPlayerOwner() instanceof ServerPlayer owner) || !(AbilityManager.getAbility(owner, Abilities.GRAPPLING_CROSSBOW) instanceof GrapplingCrossbowAbility ability) || !ability.onHooked(owner)) {
			this.discard();
			return false;
		}
		this.setPos(pos);
		float pitch = 1.2F / (this.random.nextFloat() * 0.2F + 0.9F);
		ModifiableSound.FINALLIFE_GRAPPLING_CROSSBOW_HOOK.playFromWorld(this.level(), this.getX(), this.getY(), this.getZ(), SoundSource.PLAYERS, 1, pitch);
		return true;
	}

	private void setHookedEntity(@Nullable Entity hookedIn) {
		this.hookedIn = hookedIn;
		this.getEntityData().set(DATA_HOOKED_ENTITY, hookedIn == null ? 0 : hookedIn.getId() + 1);
	}

	//? if <= 1.21.5 {
	/*@Override
	protected void readAdditionalSaveData(CompoundTag tag) {}
	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {}
	*///?} else {
	@Override
	protected void readAdditionalSaveData(ValueInput input) {}
	@Override
	protected void addAdditionalSaveData(ValueOutput output) {}
	//?}

	public void retrieve() {
		if (this.hookedIn != null) {
			this.pullEntity(this.hookedIn);
		}
		this.discard();
	}

	protected void pullEntity(Entity entity) {
		Player owner = this.getPlayerOwner();
		if (owner != null && ThrowEndCrystalsAbility.isThrownCrystal(entity)) {
			ThrowEndCrystalsAbility.pullTowards(entity, owner);
		}
		else if (owner != null) {
			Vec3 offset = owner.position().subtract(entity.position());
			Vec3 delta = offset.scale(PULL_STRENGTH);
			if (offset.y > 0) {
				double y = getLaunchSpeed(offset.y + 0.5);
				double horizontal = 1 / getAirTravel(y);
				delta = new Vec3(offset.x * horizontal, y, offset.z * horizontal);
			}
			entity.addDeltaMovement(delta);
			//? if <= 26.2 {
			/*entity.hurtMarked = true;
			*///?} else {
			entity.syncVelocity = true;
			//?}
		}
	}

	private static double getLaunchSpeed(double height) {
		return Math.sqrt(0.16 * height) * (1 + 0.006 * height);
	}

	private static double getAirTravel(double ySpeed) {
		double travel = 0;
		double factor = 1;
		for (double y = ySpeed; y > 0; y = (y - 0.08) * 0.98) {
			travel += factor;
			factor *= 0.91;
		}
		return Math.max(1, travel);
	}

	//? if >= 1.21.2 {
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}
	//?}

	public void setOwner(Player owner) {
		this.getEntityData().set(DATA_OWNER, owner.getId() + 1);
	}

	@Nullable
	public Player getPlayerOwner() {
		int id = this.getEntityData().get(DATA_OWNER);
		return id > 0 && this.level().getEntity(id - 1) instanceof Player player ? player : null;
	}

	@Nullable
	public Entity getHookedIn() {
		return this.hookedIn;
	}

	public boolean isHooked() {
		return this.hookedIn != null || this.getEntityData().get(DATA_HOOKED_IN_BLOCK);
	}

	@Override
	public ItemStack getItem() {
		return this.item;
	}
}
