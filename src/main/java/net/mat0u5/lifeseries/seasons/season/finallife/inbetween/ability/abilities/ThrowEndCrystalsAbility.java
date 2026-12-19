package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.mixin.EntityRidingAccessor;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public class ThrowEndCrystalsAbility extends ChargeAbility {
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_THROW_END_CRYSTALS_RECHARGE_TICKS);
	public static final ConfigRef<Boolean> REQUIRE_EMPTY_HAND = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_THROW_END_CRYSTALS_REQUIRE_EMPTY_HAND);
	public static final String HELD_CRYSTAL_TAG = "lifeseries_held_end_crystal";
	public static final String THROWN_CRYSTAL_TAG = "lifeseries_thrown_end_crystal";
	public static final ConfigRef<Double> MAX_PLAYER_DAMAGE = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_THROW_END_CRYSTALS_MAX_PLAYER_DAMAGE);
	private static final double THROW_SPEED = 1.6;
	private static final double MAX_SPEED = 2.5;
	private static final double GRAVITY = 0.05;
	private static final double AIR_DRAG = 0.99;
	private static final double GROUND_FRICTION = 0.6;
	private static final double WALL_BOUNCE = 0.6;
	private static final double GROUND_BOUNCE = 0.5;
	private static final double MIN_BOUNCE_SPEED = 0.3;
	private static final double STOP_SPEED = 0.03;
	private static final int SYNC_POS_INTERVAL = 10;

	@Nullable
	private EndCrystal heldCrystal;

	public ThrowEndCrystalsAbility() {
		super(Abilities.THROW_END_CRYSTALS, RECHARGE_TICKS, 1);
	}

	@Override
	public boolean hasKeyTrigger() {
		return true;
	}

	@Override
	public void trigger(ServerPlayer player) {
		if (heldCrystal != null) {
			if (!canHoldCrystal(player)) {
				removeHeldCrystal();
				sendHandError(player);
			}
			else if (useCharge(player)) {
				throwCrystal(player);
			}
			else {
				removeHeldCrystal();
			}
			return;
		}

		if (!canHoldCrystal(player)) {
			sendHandError(player);
			return;
		}

		if (InBetweenManager.isInInBetween(player) || player.isPassenger() || !canUseCharge(player)) {
			sendChargesPacket(player);
			return;
		}

		EndCrystal crystal = new EndCrystal(player.level(), player.getX(), player.getY() + player.getBbHeight(), player.getZ());
		crystal.addTag(HELD_CRYSTAL_TAG);
		crystal.setShowBottom(false);
		setCrystalInvulnerable(crystal, true); //TODO it is unknown whether this is true.

		((IPlayer) player).ls$getServerLevel().addFreshEntity(crystal);
		mountCrystalOnPlayer(crystal, player);
		heldCrystal = crystal;
		playSound(player, ModifiableSound.FINALLIFE_THROW_END_CRYSTALS);
		((IPlayer) player).ls$message(ModifiableText.FINALLIFE_THROW_END_CRYSTALS_PRESS_AGAIN.get(), true);
	}

	private void throwCrystal(ServerPlayer player) {
		EndCrystal crystal = heldCrystal;
		heldCrystal = null;
		if (crystal == null || crystal.isRemoved()) return;
		crystal.stopRiding();
		player.connection.send(new ClientboundSetPassengersPacket(player));

		crystal.removeTag(HELD_CRYSTAL_TAG);
		crystal.addTag(THROWN_CRYSTAL_TAG);

		setCrystalInvulnerable(crystal, false);
		crystal.setPos(player.getX(), player.getY() + player.getBbHeight(), player.getZ());
		crystal.setDeltaMovement(player.getLookAngle().scale(THROW_SPEED).add(player.getDeltaMovement()));
		crystal.setNoGravity(true); // They have artificial gravity insted.
		syncPosition(crystal);
	}

	@Override
	public void tick() {
		if (heldCrystal != null) {
			ServerPlayer player = getPlayer();
			if (player == null || !player.isAlive() || player.isSpectator() || heldCrystal.isRemoved() || heldCrystal.level() != player.level() || InBetweenManager.isInInBetween(player)) {
				removeHeldCrystal();
			}
			else if (!canHoldCrystal(player)) {
				removeHeldCrystal();
			}
			else if (heldCrystal.getVehicle() != player) {
				heldCrystal.stopRiding();
				mountCrystalOnPlayer(heldCrystal, player);
			}
		}
		super.tick();
	}

	@Override
	public void onEnd() {
		super.onEnd();
		removeHeldCrystal();
	}

	private static void mountCrystalOnPlayer(EndCrystal crystal, ServerPlayer player) {
		((EntityRidingAccessor) crystal).ls$setVehicle(player);
		((EntityRidingAccessor) player).ls$addPassenger(crystal);
		player.connection.send(new ClientboundSetPassengersPacket(player));
	}

	private static boolean canHoldCrystal(Player player) {
		return !REQUIRE_EMPTY_HAND.get() || player.getMainHandItem().isEmpty();
	}

	private static void sendHandError(ServerPlayer player) {
		((IPlayer) player).ls$message(ModifiableText.FINALLIFE_THROW_END_CRYSTALS_HAND_NOT_EMPTY.get(), true);
	}

	private void removeHeldCrystal() {
		if (heldCrystal != null) {
			heldCrystal.discard();
			heldCrystal = null;
		}
	}

	public static void tickCrystal(EndCrystal crystal) {
		if (!crystal.isNoGravity() || crystal.isPassenger() || crystal.isRemoved()) return;
		boolean isServerSide = !crystal.level().isClientSide();
		if (isServerSide && !isThrownCrystal(crystal)) return; // thrown crystals have movement logic client side to prevent jittering.
		//? if <= 1.21 {
		/*int minY = crystal.level().getMinY();
		*///?} else {
		int minY = crystal.level().getMinY();
		//?}
		if (isServerSide && crystal.getY() < minY - 64) {
			crystal.discard();
			return;
		}

		Vec3 movement = crystal.getDeltaMovement();

		//Check for stopping the crystal
		boolean hasSupport = !crystal.level().noCollision(crystal, crystal.getBoundingBox().move(0, -0.05, 0));
		if (hasSupport && movement.horizontalDistanceSqr() < STOP_SPEED * STOP_SPEED && Math.abs(movement.y) < GRAVITY * 2) {
			if (movement.lengthSqr() > 0) {
				crystal.setDeltaMovement(Vec3.ZERO);
				if (isServerSide) {
					syncPosition(crystal);
				}
			}
			return;
		}

		movement = movement.add(0, -GRAVITY, 0);
		Vec3 start = crystal.position();
		crystal.move(MoverType.SELF, movement);
		Vec3 end = crystal.position().subtract(start);

		double x = movement.x;
		double y = movement.y;
		double z = movement.z;
		boolean bounced = false;
		if (Math.abs(end.x - movement.x) > 1.0E-5) {
			bounced = Math.abs(x) > MIN_BOUNCE_SPEED;
			x = -x * WALL_BOUNCE;
		}
		if (Math.abs(end.z - movement.z) > 1.0E-5) {
			bounced |= Math.abs(z) > MIN_BOUNCE_SPEED;
			z = -z * WALL_BOUNCE;
		}

		if (Math.abs(end.y - movement.y) > 1.0E-5) {
			if (movement.y < 0) {
				x *= GROUND_FRICTION;
				z *= GROUND_FRICTION;
				if (-movement.y > MIN_BOUNCE_SPEED) {
					bounced = true;
					y = -movement.y * GROUND_BOUNCE;
				}
				else {
					y = 0;
				}
			}
			else {
				y = -y * WALL_BOUNCE;
			}
		}
		crystal.setDeltaMovement(new Vec3(x, y, z).scale(AIR_DRAG));
		if (!isServerSide) return;
		if (bounced || crystal.tickCount % SYNC_POS_INTERVAL == 0) {
			syncPosition(crystal);
		}
	}

	private static void syncPosition(Entity crystal) {
		//? if <= 1.21.9 {
		/*crystal.hasImpulse = true;
		*///?} else {
		crystal.needsSync = true;
		//?}
	}

	private static void setCrystalInvulnerable(Entity crystal, boolean invulnerable) {
		//? if <= 26.2 {
		/*crystal.setInvulnerable(invulnerable);
		*///?} else {
		crystal.setPermanentlyInvulnerable(invulnerable);
		//?}
	}

	private static Set<String> getTags(Entity entity) {
		//? if <= 1.21.11 {
		/*return entity.getTags();
		*///?} else {
		return entity.entityTags();
		//?}
	}

	public static boolean isThrownCrystal(@Nullable Entity entity) {
		return entity instanceof EndCrystal && getTags(entity).contains(THROWN_CRYSTAL_TAG);
	}

	public static boolean isHeldCrystal(Entity entity) {
		return entity instanceof EndCrystal && getTags(entity).contains(HELD_CRYSTAL_TAG);
	}

	public static void push(Entity entity, Vec3 velocity) {
		if (!(entity instanceof EndCrystal crystal) || !isThrownCrystal(crystal) || crystal.isPassenger()) return;
		if (velocity.lengthSqr() > MAX_SPEED * MAX_SPEED) {
			velocity = velocity.normalize().scale(MAX_SPEED);
		}
		crystal.setDeltaMovement(velocity);
		syncPosition(crystal);
	}

	public static void pullTowards(Entity entity, Player player) {
		Vec3 offset = player.position().subtract(entity.position());
		push(entity, new Vec3(offset.x * 0.1, offset.y * 0.1 + Math.sqrt(offset.length()) * 0.08, offset.z * 0.1));
	}

	public static float capCrystalDamage(DamageSource source, float amount) {
		return isThrownCrystal(source.getDirectEntity()) ? Math.min(amount, MAX_PLAYER_DAMAGE.get().floatValue() * 2) : amount;
	}

	public static boolean shouldBeDiscarded(Entity entity) {
		return isHeldCrystal(entity) && !(entity.getVehicle() instanceof Player) && entity.tickCount > 20;
	}

	@Override
	protected boolean blockedByStickyFeet() {
		return false;
	}
}
