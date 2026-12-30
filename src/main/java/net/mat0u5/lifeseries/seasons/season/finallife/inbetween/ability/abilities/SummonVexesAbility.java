package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
//? if <= 26.1 {
/*import net.minecraft.world.entity.EntityType;
*///?} else {
import net.minecraft.world.entity.EntityTypes;
//?}

public class SummonVexesAbility extends ChargeAbility {
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SUMMON_VEXES_RECHARGE_TICKS);
	private static final int VEX_COUNT = 3;
	private static final double FLY_PAST_DISTANCE = 4;
	private static final float DAMAGE = 1;

	private final List<Vex> vexes = new ArrayList<>();
	@Nullable
	private Player targetPlayer;

	public SummonVexesAbility() {
		super(Abilities.SUMMON_VEXES, RECHARGE_TICKS, 1);
	}

	@Override
	protected boolean isInUse() {
		return !vexes.isEmpty();
	}

	@Override
	public boolean isOnCooldown() {
		return !isInUse() && super.isOnCooldown();
	}

	@Override
	public boolean hasKeyTrigger() {
		return true;
	}

	@Override
	public void trigger(ServerPlayer player) {
		if (isInUse()) {
			int cooldown = RECHARGE_TICKS.get();
			int deadVexCooldown = cooldown / (VEX_COUNT+1);
			int disableCooldown = Math.min(3 * 20, deadVexCooldown);
			int currentCooldown = disableCooldown + (VEX_COUNT - vexes.size()) * deadVexCooldown;
			rechargeTicks = Math.max(0, cooldown - currentCooldown);
			removeVexes();
			return;
		}
		if (!useCharge(player)) return;
		targetPlayer = null;
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		for (int i = 0; i < VEX_COUNT; i++) {
			double angle = i * Math.PI * 2 / VEX_COUNT;
			Vex vex = createVex(level);
			//? if <= 1.21.4 {
			/*vex.moveTo(player.getX() + Math.cos(angle), player.getY() + 1, player.getZ() + Math.sin(angle), player.getYRot(), 0);
			*///?} else {
			vex.snapTo(player.getX() + Math.cos(angle), player.getY() + 1, player.getZ() + Math.sin(angle), player.getYRot(), 0);
			//?}
			level.addFreshEntity(vex);
			vexes.add(vex);
		}
		playSound(player, ModifiableSound.FINALLIFE_SUMMON_VEXES, 0.5f, 1);
	}

	private static Vex createVex(ServerLevel level) {
		Vex vex = new SummonedVex(level);
		vex.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STICK));
		vex.setDropChance(EquipmentSlot.MAINHAND, 0);
		vex.setPersistenceRequired();
		return vex;
	}

	@Override
	public void tick() {
		vexes.removeIf(vex -> !vex.isAlive());
		if (!vexes.isEmpty()) {
			ServerPlayer player = getPlayer();
			if (player == null || !player.isAlive() || player.isSpectator() || InBetweenManager.isInInBetween(player) || player.level() != vexes.get(0).level()) {
				removeVexes();
			}
			else {
				if (targetPlayer != null && (!targetPlayer.isAlive() || targetPlayer.isSpectator() || targetPlayer.level() != player.level())) {
					targetPlayer = null;
				}
				LivingEntity follow = targetPlayer != null ? targetPlayer : player;
				for (Vex vex : vexes) {
					vex.setTarget(targetPlayer);
					vex.setBoundOrigin(follow.blockPosition().above(2));
					if (targetPlayer != null) {
						tickChargeAttack(vex);
					}
					else {
						vex.setIsCharging(false);
					}
				}
			}
		}
		super.tick();
	}

	private void tickChargeAttack(Vex vex) {
		if (!vex.isCharging()) {
			if (vex.getMoveControl().hasWanted()) return;
			startCharging(vex);
		}
		Vec3 pos = targetPlayer.getEyePosition();
		if (vex.getBoundingBox().intersects(targetPlayer.getBoundingBox())) {
			//? if <= 1.21 {
			/*vex.doHurtTarget(targetPlayer);
			*///?} else {
			vex.doHurtTarget((ServerLevel) vex.level(), targetPlayer);
			//?}
			vex.setIsCharging(false);
			pos = pos.add(vex.getDeltaMovement().normalize().scale(FLY_PAST_DISTANCE));
		}
		vex.getMoveControl().setWantedPosition(pos.x, pos.y, pos.z, 1);
	}

	public static boolean ignoresArmor(DamageSource source) {
		return source.getEntity() instanceof SummonedVex;
	}

	private static void startCharging(Vex vex) {
		vex.setIsCharging(true);
		vex.playSound(SoundEvents.VEX_CHARGE, 1, 1);
	}

	@Override
	public void onAttack(Entity entity) {
		if (entity instanceof Player player && isInUse() && player != targetPlayer) {
			targetPlayer = player;
			vexes.forEach(SummonVexesAbility::startCharging);
		}
	}

	@Override
	public void onDamaged(DamageSource source, float amount) {
		if (source.getEntity() != getPlayer()) {
			onAttack(source.getEntity());
		}
	}

	@Override
	public void onEnd() {
		super.onEnd();
		removeVexes();
	}

	private void removeVexes() {
		for (Vex vex : vexes) {
			vex.discard();
		}
		vexes.clear();
		targetPlayer = null;
	}

	private static class SummonedVex extends Vex {
		private SummonedVex(ServerLevel level) {
			super(EntityTypes.VEX, level);
		}

		@Override
		protected void registerGoals() {
			super.registerGoals();
			targetSelector.removeAllGoals(goal -> true);
		}

		@Override
		public boolean shouldBeSaved() {
			return false;
		}

		@Override
		//? if <= 1.21 {
		/*public boolean doHurtTarget(Entity target) {
		*///?} else {
		public boolean doHurtTarget(ServerLevel level, Entity target) {
		//?}
			if (!(target instanceof ServerPlayer player)) return false;
			DamageSource source = new DamageSource(damageSources().mobAttack(this).typeHolder(), this) {
				@Override
				public boolean scalesWithDifficulty() {
					return false;
				}
			};
			((IPlayer) player).ls$hurt(source, DAMAGE);
			return true;
		}
	}
}
