package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.ParticleRegistry;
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
	private static final float INSTANT_HEAL = 6;
	private static final int HEARTBEAT_INTERVAL = 12; // 0.6 seconds
	public static final ConfigRef<Integer> COOLDOWN = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SECOND_WIND_COOLDOWN_TICKS);

	private int cooldown;
	private boolean healing;
	private int heartbeatTimer;
	private float remainingHeal;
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
			else if (heartbeatTimer == HEARTBEAT_INTERVAL - 4) {
				healHalfHeart(player);
			}
		}
		float health = player.getHealth();
		if (cooldown == 0 && player.isAlive() && health <= TRIGGER_HEALTH.get() && health < player.getMaxHealth()) {
			activate(player);
		}
	}

	@Override
	public boolean preventHealthLoss(DamageSource source, float newHealth) {
		ServerPlayer player = getPlayer();
		if (player == null || cooldown > 0 || newHealth > TRIGGER_HEALTH.get() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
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
		float health = Math.min(player.getHealth(), TRIGGER_HEALTH.get());
		float totalHeal = Math.max(0, Math.min(TARGET_HEALTH.get(), player.getMaxHealth()) - health);
		float instantHeal = Math.min(INSTANT_HEAL, totalHeal);
		remainingHeal = totalHeal - instantHeal;
		player.setHealth(health + instantHeal);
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
		healHalfHeart(player);
		boolean lastHeartbeat = remainingHeal <= 1;
		ModifiableSound.FINALLIFE_SECOND_WIND_HEARTBEAT.playWithSource(player, SoundSource.PLAYERS, 1, 1);
		SimplePackets.SECOND_WIND.sendToClient(List.of("heartbeat", lastHeartbeat ? "0" : "1"), player);
	}

	private void healHalfHeart(ServerPlayer player) {
		float amount = Math.min(1, remainingHeal);
		if (amount > 0) player.heal(amount);
		remainingHeal -= amount;
		if (remainingHeal <= 0) {
			healing = false;
			heartbeatPlayer = null;
			spawnSteam(player);
		}
	}

	private void spawnSteam(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		double startAngle = player.getRandom().nextDouble() * Math.PI * 2;
		for (int i = 0; i < 15; i++) {
			boolean moving = i % 2 == 0;
			double angle = startAngle + Math.PI * 2 * (i + player.getRandom().nextDouble() * 0.6) / 5;
			double x = Math.cos(angle);
			double z = Math.sin(angle);
			double spread = moving ? 0.8 + player.getRandom().nextDouble() * 0.8 : 0.15;
			double fall = moving ? player.getBbHeight() + player.getRandom().nextDouble() * 0.4 : 0.15;
			double y = moving ? fall + 0.2 : player.getBbHeight() * (0.4 + player.getRandom().nextDouble() * 0.6);
			level.sendParticles(ParticleRegistry.toPacket(ParticleRegistry.SECOND_WIND_STEAM), player.getX() + x * 0.4, player.getY() + y, player.getZ() + z * 0.4, 0, x * spread, fall, z * spread, 1);
		}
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
