package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.EffectRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeaponManager;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ParryAbility extends ChargeAbility {
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_PARRY_RECHARGE_TICKS);
	public static final ConfigRef<Integer> DISCOMBOBULATE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_PARRY_STUNNED_TICKS);
	private static final double KNOCKBACK = 0.15;
	private static final float MAX_DAMAGE = 4;
	private static boolean countering;
	private static final Map<LivingEntity, Integer> discombobulatedFor = new HashMap<>();

	private int parryTicks;

	public ParryAbility() {
		super(Abilities.PARRY, RECHARGE_TICKS, 1);
	}

	public static boolean isParryWeapon(ItemStack stack) {
		//? if >= 1.21
		if (stack.is(Items.MACE)) return true;
		//? if >= 1.21.11
		if (stack.is(ItemTags.SPEARS)) return true;
		return ThrownWeaponManager.isWeapon(stack) || stack.is(Items.TRIDENT);
	}

	private static boolean isWeaponOrTool(ItemStack stack) {
		return isParryWeapon(stack) || stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES) || stack.is(Items.BOW) || stack.is(Items.CROSSBOW);
	}

	public static float capCounterDamage(DamageSource source, float amount) {
		return countering ? Math.min(amount, MAX_DAMAGE) : amount;
	}

	public static boolean isParrying(Player player) {
		if (player instanceof ServerPlayer serverPlayer) {
			for (Ability activeAbility : AbilityManager.getActiveAbilities(serverPlayer)) {
				if (activeAbility instanceof ParryAbility parry && parry.isInUse()) {
					return true;
				}
			}
		}
		return false;
	}

	public static boolean isDiscombobulated(LivingEntity entity) {
		return discombobulatedFor.containsKey(entity);
	}

	@Override
	protected boolean isInUse() {
		return parryTicks > 0;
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
	protected boolean blockedByStickyFeet() {
		return false;
	}

	@Override
	public void trigger(ServerPlayer player) {
		if (isInUse()) {
			endParry();
			return;
		}
		if (!isParryWeapon(player.getMainHandItem())) {
			((IPlayer) player).ls$message(ModifiableText.FINALLIFE_PARRY_NO_WEAPON.get(), true);
			sendChargesPacket(player);
			return;
		}
		if (!useCharge(player)) return;
		parryTicks = 5*20;
		playSound(player, ModifiableSound.FINALLIFE_PARRY_START);
		sendParryPacket("stance");
	}

	@Override
	public void tick() {
		ServerPlayer player = getPlayer();
		if (parryTicks > 0 && (player == null || !player.isAlive() || player.isSpectator() || !isParryWeapon(player.getMainHandItem()) || --parryTicks <= 0)) {
			endParry();
		}
		super.tick();
	}

	@Override
	public void onEnd() {
		super.onEnd();
		if (parryTicks > 0) {
			endParry();
		}
	}

	@Override
	public boolean preventDamage(DamageSource source, float amount) {
		ServerPlayer player = getPlayer();
		Entity attacker = source.getEntity() != null ? source.getEntity() : source.getDirectEntity();
		if (parryTicks <= 0 || player == null || attacker == null || attacker == player) return false;

		parryTicks = 0;
		sendParryPacket("jab");
		playSound(player, ModifiableSound.FINALLIFE_PARRY_HIT);
		if (attacker instanceof LivingEntity target && target.isAlive()) {
			counter(player, target, amount);
		}
		return true;
	}

	private void counter(ServerPlayer player, LivingEntity target, float amount) {
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		countering = true;
		//? if <= 1.21 {
		/*target.hurt(level.damageSources().playerAttack(player), amount);
		*///?} else {
		target.hurtServer(level, level.damageSources().playerAttack(player), amount);
		//?}
		countering = false;
		Vec3 away = new Vec3(target.getX() - player.getX(), 0, target.getZ() - player.getZ()).normalize().scale(KNOCKBACK);
		target.setDeltaMovement(away.x, 0.35, away.z);
		//? if <= 26.2 {
		/*target.hurtMarked = true;
		*///?} else {
		target.syncVelocity = true;
		//?}
		target.stopUsingItem();
		target.addEffect(new MobEffectInstance(EffectRegistry.STICKY_FEET, DISCOMBOBULATE_TICKS.get()+40, 0, true, true, true), player);
		discombobulatedFor.put(target, DISCOMBOBULATE_TICKS.get());
		if (target instanceof ServerPlayer targetPlayer) {
			cooldownWeaponsAndTools(targetPlayer, DISCOMBOBULATE_TICKS.get());
			SimplePackets.PARRY.sendToClient(List.of(targetPlayer.getUUID().toString(), "discombobulated", String.valueOf(DISCOMBOBULATE_TICKS.get())), targetPlayer);
		}

		double y = target.getY() + target.getBbHeight() / 2;
		level.sendParticles(ParticleTypes.EXPLOSION, target.getX(), y, target.getZ(), 1, 0, 0, 0, 0);
		//? if = 1.20.3
		//level.sendParticles(ParticleTypes.GUST_EMITTER, target.getX(), y, target.getZ(), 1, 0, 0, 0, 0);
		//? if > 1.20.3
		level.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, target.getX(), y, target.getZ(), 1, 0, 0, 0, 0);
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getEyeY(), target.getZ(), 20, 0.4, 0.3, 0.4, 0.3);
	}

	public static void tickDiscombobulated() {
		discombobulatedFor.entrySet().removeIf(entry -> {
			LivingEntity entity = entry.getKey();
			entry.setValue(entry.getValue() - 1);
			if (entry.getValue() % 7 == 0 && entity.level() instanceof ServerLevel level) {
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getEyeY() + 0.2, entity.getZ(), 6, entity.getBbWidth() * 0.6, 0.25, entity.getBbWidth() * 0.6, 0.05);
			}
			return entry.getValue() <= 0 || !entity.isAlive();
		});
	}

	private static void cooldownWeaponsAndTools(Player player, int ticks) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (!isWeaponOrTool(stack)) continue;
			//? if <= 1.21 {
			/*if (!player.getCooldowns().isOnCooldown(stack.getItem())) player.getCooldowns().addCooldown(stack.getItem(), ticks);
			*///?} else {
			if (!player.getCooldowns().isOnCooldown(stack)) player.getCooldowns().addCooldown(stack, ticks);
			//?}
		}
	}

	private void endParry() {
		parryTicks = 0;
		sendParryPacket("end");
	}

	private void sendParryPacket(String state) {
		SimplePackets.PARRY.sendToAllClients(List.of(getPlayerUUID().toString(), state));
	}
}
