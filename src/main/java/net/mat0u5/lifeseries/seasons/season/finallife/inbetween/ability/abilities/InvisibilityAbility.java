package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.lifeseries.registries.EffectRegistry;
import net.mat0u5.lifeseries.registries.ParticleRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
//? if > 1.20.3
import net.minecraft.core.Holder;

public class InvisibilityAbility extends ChargeAbility {
	public static final ConfigRef<Integer> INVIS_DURATION_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_INVISIBILITY_DURATION_TICKS);
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_INVISIBILITY_RECHARGE_TICKS); // 9.2s? TODO check further

	private static final int WARNING_TICKS_BEFORE_END = 40;
	private int invisibleFor;
	private int invisDuration; // current invis, in case of config changes.

	public InvisibilityAbility() {
		super(Abilities.INVISIBILITY, RECHARGE_TICKS, 1);
	}

	@Override
	protected boolean isInUse() {
		return invisibleFor > 0;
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
			endInvisibility(player, true);
			return;
		}
		if (InBetweenManager.isInInBetween(player) || !canUseCharge(player)) return;
		invisDuration = INVIS_DURATION_TICKS.get();
		invisibleFor = invisDuration;
		playSound(player, ModifiableSound.FINALLIFE_INVISIBILITY_START);
		makeSmoke(player);
		useCharge(player);
		tickInvisible(player);
		LifeSeriesNetworkHandlerServer.sendPlayerInvisible(player.getUUID(), -1);
	}

	@Override
	public void tick() {
		if (invisibleFor > 0) {
			invisibleFor--;
			ServerPlayer player = getPlayer();
			if (player == null || !player.isAlive() || player.isSpectator()) {
				endInvisibility(player, false);
			}
			else if (invisibleFor <= 0) {
				endInvisibility(player, true);
			}
			else {
				tickInvisible(player);
				if (invisibleFor == WARNING_TICKS_BEFORE_END) {
					ModifiableSound.FINALLIFE_INVISIBILITY_WARNING.play(player);
				}
			}
		}
		super.tick();
	}

	@Override
	public void onEnd() {
		super.onEnd();
		if (invisibleFor > 0) {
			endInvisibility(getPlayer(), false);
		}
	}

	@Override
	public void onDamaged(DamageSource source, float amount) {
		Entity attacker = source.getEntity();
		if (attacker instanceof Player && attacker != getPlayer()) {
			if (invisibleFor > 0) {
				endInvisibility(getPlayer(), true);
			}
		}
	}

	@Override
	public void onAttack(Entity target) {
		if (target instanceof Player) {
			if (invisibleFor > 0) {
				endInvisibility(getPlayer(), true);
				makeHitParticles(target);
			}
		}
	}

	private void endInvisibility(@Nullable ServerPlayer player, boolean reappearEffects) {
		invisibleFor = 0;
		LifeSeriesNetworkHandlerServer.sendPlayerInvisible(getPlayerUUID(), 0);
		if (player == null) return;
		removeOwnEffect(player, MobEffects.SPEED, invisDuration);
		removeOwnEffect(player, MobEffects.INVISIBILITY, invisDuration);
		player.removeEffect(EffectRegistry.POISON_ATTACK);
		if (reappearEffects) {
			makeSmoke(player);
			playSound(player, ModifiableSound.FINALLIFE_INVISIBILITY_END);
		}
	}

	private void tickInvisible(ServerPlayer player) {
		addEffect(player, MobEffects.INVISIBILITY, false);
		addEffect(player, MobEffects.SPEED, false);
		addEffect(player, EffectRegistry.POISON_ATTACK, true);
	}

	//? if <= 1.20.3 {
	/*private void addEffect(ServerPlayer player, MobEffect effect, boolean showIcon) {
	*///?} else {
	private void addEffect(ServerPlayer player, Holder<MobEffect> effect, boolean showIcon) {
	//?}
		MobEffectInstance current = player.getEffect(effect);
		if (current != null && (current.getAmplifier() > 0 || !current.endsWithin(invisibleFor - 1))) {
			return;
		}
		player.addEffect(new MobEffectInstance(effect, invisibleFor, 0, showIcon, false, showIcon));
	}

	//? if <= 1.20.3 {
	/*private static void removeOwnEffect(ServerPlayer player, MobEffect effect, int duration) {
	*///?} else {
	private static void removeOwnEffect(ServerPlayer player, Holder<MobEffect> effect, int duration) {
	//?}
		MobEffectInstance current = player.getEffect(effect);
		if (current != null && current.getAmplifier() == 0 && current.endsWithin(duration) && !current.showIcon()) {
			player.removeEffect(effect);
		}
	}

	private static void makeSmoke(ServerPlayer player) {
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 0.9, player.getZ(), 25, 0.3, 0.5, 0.3, 0.01d);
	}

	private static void makeHitParticles(Entity target) {
		ServerLevel level = (ServerLevel) target.level();
		double y = target.getY() + target.getBbHeight() / 2;
		//? if = 1.20.3
		//level.sendParticles(ParticleTypes.GUST_EMITTER, target.getX(), y, target.getZ(), 1, 0, 0, 0, 0);
		//? if > 1.20.3
		level.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, target.getX(), y, target.getZ(), 1, 0, 0, 0, 0);
		level.sendParticles(ParticleRegistry.POISON_CRIT, target.getX(), y, target.getZ(), 40, 0.2, 0.4, 0.2, 0.5);
	}

	@Override
	protected boolean blockedByStickyFeet() {
		return false;
	}
}
