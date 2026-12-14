package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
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
	public static final int INVIS_DURATION_TICKS = 5 * 20;
	public static final int RECHARGE_TICKS = 184; // 9.2s? TODO check further

	private int invisibleFor;

	public InvisibilityAbility() {
		super(Abilities.INVISIBILITY, RECHARGE_TICKS, 1);
	}

	@Override
	protected boolean isInUse() {
		return invisibleFor > 0;
	}

	@Override
	public boolean hasKeyTrigger() {
		return true;
	}

	@Override
	public void trigger(ServerPlayer player) {
		if (isInUse() || InBetweenManager.isInInBetween(player) || !canUseCharge(player)) return;
		invisibleFor = INVIS_DURATION_TICKS;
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
			}
		}
	}

	private void endInvisibility(@Nullable ServerPlayer player, boolean reappearEffects) {
		invisibleFor = 0;
		LifeSeriesNetworkHandlerServer.sendPlayerInvisible(getPlayerUUID(), 0);
		if (player == null) return;
		removeOwnEffect(player, MobEffects.SPEED);
		removeOwnEffect(player, MobEffects.INVISIBILITY);
		if (reappearEffects) {
			makeSmoke(player);
			playSound(player, ModifiableSound.FINALLIFE_INVISIBILITY_END);
		}
	}

	private void tickInvisible(ServerPlayer player) {
		addEffect(player, MobEffects.INVISIBILITY);
		addEffect(player, MobEffects.SPEED);
	}

	//? if <= 1.20.3 {
	/*private void addEffect(ServerPlayer player, MobEffect effect) {
	*///?} else {
	private void addEffect(ServerPlayer player, Holder<MobEffect> effect) {
	//?}
		MobEffectInstance current = player.getEffect(effect);
		if (current != null && (current.getAmplifier() > 0 || !current.endsWithin(invisibleFor - 1))) {
			return;
		}
		player.addEffect(new MobEffectInstance(effect, invisibleFor, 0, false, false, false));
	}

	//? if <= 1.20.3 {
	/*private static void removeOwnEffect(ServerPlayer player, MobEffect effect) {
	*///?} else {
	private static void removeOwnEffect(ServerPlayer player, Holder<MobEffect> effect) {
	//?}
		MobEffectInstance current = player.getEffect(effect);
		if (current != null && current.getAmplifier() == 0 && current.endsWithin(INVIS_DURATION_TICKS) && !current.showIcon()) {
			player.removeEffect(effect);
		}
	}

	private static void makeSmoke(ServerPlayer player) {
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 0.9, player.getZ(), 25, 0.3, 0.5, 0.3, 0.01d);
	}

	@Override
	protected boolean blockedByStickyFeet() {
		return false;
	}
}
