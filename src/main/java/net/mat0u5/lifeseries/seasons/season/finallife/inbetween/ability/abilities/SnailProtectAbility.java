package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.entity.snail.SnailProtectEntity;
import net.mat0u5.lifeseries.entity.snail.server.SnailServerData;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeaponManager;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SnailProtectAbility extends Ability {
	public static final ConfigRef<Integer> HEAL_SECONDS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SNAIL_PROTECT_HEAL_SECONDS);
	public static final ConfigRef<Double> DAMAGE = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SNAIL_PROTECT_DAMAGE);
	public static final ConfigRef<Integer> PICKUP_COOLDOWN = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SNAIL_PROTECT_PICKUP_COOLDOWN);
	private static List<String> shoulderSnailsInfo = List.of();

	@Nullable
	private SnailProtectEntity snailEntity; // Is null when on the player's shoulder
	private int healTicks;

	public SnailProtectAbility() {
		super(Abilities.SNAIL_PROTECT);
	}

	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		if (healTicks > 0) {
			healTicks--;
			if (healTicks == 0) {
				playSound(player, ModifiableSound.FINALLIFE_SNAIL_PROTECT_READY, 0.25F, 1);
			}
		}
		if (snailEntity == null) return; // Snail is on players shoulder
		if (snailEntity.isDeadOrDying()) {
			snailEntity = null;
			healTicks = HEAL_SECONDS.get() * 20;
		}
		else if (snailEntity.isTrackingBed()) {
			if (snailEntity.canBePickedUp(player)) pickUpSnail(player);
		}
		else if (snailEntity.isRemoved() || !player.isAlive() || player.isSpectator()) {
			removeSnail();
		}
		else if (snailEntity.shouldGiveUp(player)) {
			snailEntity.teleportEffects();
			removeSnail();
			playSound(player, ModifiableSound.FINALLIFE_SNAIL_PROTECT_TELEPORT, 1, 1);
		}
		else {
			boolean reachedTarget = snailEntity.tickProtect(player);
			if (reachedTarget && snailEntity.tickCount >= PICKUP_COOLDOWN.get()) {
				pickUpSnail(player);
			}
		}
	}

	@Override
	public void onEnd() {
		super.onEnd();
		if (snailEntity != null && snailEntity.isTrackingBed()) {
			snailEntity = null; // Keeps waiting at the bed
		}
		removeSnail();
	}

	public static void onPlayerDeath(ServerPlayer player) {
		if (!(AbilityManager.getAbility(player, Abilities.SNAIL_PROTECT) instanceof SnailProtectAbility snailAbility)) return;
		SnailProtectEntity snail = snailAbility.snailEntity;
		if (snail == null && snailAbility.healTicks <= 0) return; // Snail is on players shoulder
		if (snail != null && snail.isTrackingBed()) return;
		if (snail == null || !snail.isAlive()) {
			snail = new SnailProtectEntity(player, player);
		}
		snail = snail.startTrackingBed(player);
		if (!snail.isTrackingBed()) return;
		snailAbility.snailEntity = snail;
		snailAbility.healTicks = 0;
	}

	public static boolean claimBedSnail(ServerPlayer player, SnailProtectEntity snail) {
		if (!(AbilityManager.getAbility(player, Abilities.SNAIL_PROTECT) instanceof SnailProtectAbility snailAbility)) return false;
		if (snailAbility.snailEntity == null || snailAbility.snailEntity.isRemoved()) {
			snailAbility.snailEntity = snail;
		}
		return snailAbility.snailEntity == snail;
	}

	private void pickUpSnail(ServerPlayer player) {
		removeSnail();
		playSound(player, ModifiableSound.FINALLIFE_SNAIL_PROTECT_RETURN, 0.2F, 2 + (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 1.4F);
	}

	private void removeSnail() {
		if (snailEntity != null) {
			snailEntity.discard();
		}
		snailEntity = null;
	}

	@Override
	public boolean preventDamage(DamageSource source, float amount) {
		ServerPlayer player = getPlayer();
		if (player == null || healTicks > 0 || amount <= 0) return false;
		if (snailEntity != null) return false; // Snail already sent out, can't block again now
		if (!(source.getEntity() instanceof ServerPlayer attacker)) return false;
		if (attacker == player || source.is(DamageTypes.THORNS)) return false;
		if (!player.isAlive() || player.getAbilities().invulnerable || ThrownWeaponManager.isBlockedByShield(player, source, amount)) return false;

		snailEntity = new SnailProtectEntity(player, attacker);
		player.level().addFreshEntity(snailEntity);
		playSound(player, ModifiableSound.FINALLIFE_SNAIL_PROTECT_BLOCK, 1, 0.8F + player.getRandom().nextFloat() * 0.4F);
		return true;
	}

	public static boolean ignoresArmor(DamageSource source) {
		return source.getEntity() instanceof SnailProtectEntity;
	}

	private static void playSound(ServerPlayer player, ModifiableSound sound, float volume, float pitch) {
		sound.playFromWorld(player.level(), player.getX(), player.getY(), player.getZ(), SoundSource.PLAYERS, volume, pitch);
	}

	// uuid;remainingHealSeconds;skinName
	public static void updateShoulderSnails() {
		List<String> currentInfo = new ArrayList<>();
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			if (!(AbilityManager.getAbility(player, Abilities.SNAIL_PROTECT) instanceof SnailProtectAbility snailAbility)) continue;
			if (snailAbility.snailEntity != null) continue;
			currentInfo.add(player.getUUID() + ";" + Mth.positiveCeilDiv(snailAbility.healTicks, 20) + ";" + SnailServerData.getSkinName(player));
		}
		if (currentInfo.equals(shoulderSnailsInfo)) return;
		shoulderSnailsInfo = currentInfo;
		sendShoulderSnailPackets(PlayerUtils.getAllPlayers());
	}

	public static void sendShoulderSnailPackets(List<ServerPlayer> players) {
		SimplePackets.SHOULDER_SNAILS_INFO.sendToClient(shoulderSnailsInfo, players);
	}
}
