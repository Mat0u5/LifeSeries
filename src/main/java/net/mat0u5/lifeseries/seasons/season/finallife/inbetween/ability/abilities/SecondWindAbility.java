package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;

import java.util.List;

public class SecondWindAbility extends Ability {
	public static final ConfigRef<Integer> TRIGGER_HEALTH = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SECOND_WIND_TRIGGER_HEALTH); // Synced vlaue
	public static final ConfigRef<Integer> TARGET_HEALTH = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SECOND_WIND_TARGET_HEALTH);
	private static final float HEARTBEAT_HEAL = 2;
	private static final int HEARTBEAT_INTERVAL = 12; // 0.6 seconds
	public static final ConfigRef<Integer> COOLDOWN = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SECOND_WIND_COOLDOWN_TICKS);

	private int cooldown;
	private boolean healing;
	private int heartbeatTimer;
	private ServerPlayer heartbeatPlayer; // The heartbeats stop when this player dies or respawns

	public SecondWindAbility() {
		super(Abilities.SECOND_WIND);
	}

	@Override
	public void onStart() {
		super.onStart();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		sendCooldown(player);
	}

	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		if (cooldown > 0 && --cooldown == 0) {
			sendCooldown(player);
		}
		if (healing) {
			if (player != heartbeatPlayer || !player.isAlive()) {
				stopHeartbeats(player);
			}
			else if (--heartbeatTimer <= 0) {
				heartbeat(player);
			}
		}
		float health = player.getHealth();
		if (cooldown == 0 && player.isAlive() && health < TRIGGER_HEALTH.get()) {
			activate(player);
		}
	}

	@Override
	public boolean preventHealthLoss(DamageSource source, float newHealth) {
		ServerPlayer player = getPlayer();
		if (player == null || cooldown > 0 || newHealth >= TRIGGER_HEALTH.get() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
		activate(player);
		return true;
	}

	@Override
	public void onEnd() {
		super.onEnd();
		ServerPlayer player = getPlayer();
		if (player != null && healing) {
			stopHeartbeats(player);
		}
		healing = false;
		heartbeatPlayer = null;
	}

	private void activate(ServerPlayer player) {
		player.setHealth(Math.min(TRIGGER_HEALTH.get() + 2, player.getMaxHealth()));
		PlayerUtils.damageTick(player);

		cooldown = COOLDOWN.get();
		healing = true;
		heartbeatTimer = HEARTBEAT_INTERVAL / 3; // Faster start
		heartbeatPlayer = player;
		((ServerLevel) player.level()).sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + player.getBbHeight() * 0.6, player.getZ(), 15, 0.5, 0.4, 0.5, 0);
		SimplePackets.SECOND_WIND.sendToClient(List.of("trigger", String.valueOf(cooldown)), player);
	}

	private void heartbeat(ServerPlayer player) {
		heartbeatTimer = HEARTBEAT_INTERVAL;
		float target = Math.min(TARGET_HEALTH.get(), player.getMaxHealth());
		player.heal(Math.max(0, Math.min(HEARTBEAT_HEAL, target - player.getHealth())));
		healing = player.getHealth() < target;
		ModifiableSound.FINALLIFE_SECOND_WIND_HEARTBEAT.playWithSource(player, SoundSource.PLAYERS, 1, 1);
		SimplePackets.SECOND_WIND.sendToClient(List.of("heartbeat", healing ? "1" : "0"), player);
		if (!healing) heartbeatPlayer = null;
	}

	private void stopHeartbeats(ServerPlayer player) {
		healing = false;
		heartbeatPlayer = null;
		SimplePackets.SECOND_WIND.sendToClient(List.of("stop"), player);
	}

	private void sendCooldown(ServerPlayer player) {
		SimplePackets.SECOND_WIND.sendToClient(List.of("cooldown", String.valueOf(cooldown), String.valueOf(COOLDOWN.get())), player);
	}
}
