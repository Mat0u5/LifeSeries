package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeaponManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeapon;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class ThrowSwordsAbility extends Ability {
	private int cooldown;
	private boolean cooldownPaused;

	public ThrowSwordsAbility() {
		this(Abilities.THROW_SWORDS);
	}

	protected ThrowSwordsAbility(Abilities ability) {
		super(ability);
	}

	@Override
	public void onStart() {
		super.onStart();
		ServerPlayer player = getPlayer();
		if (player != null) sendCooldownPacket(player);
	}

	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		if (cooldown <= 0 || player == null) return;
		boolean paused = player.isBlocking();
		if (!paused) cooldown--;
		if (paused != cooldownPaused || cooldown == 0) {
			cooldownPaused = paused;
			sendCooldownPacket(player);
		}
	}

	public boolean isOnCooldown() {
		return cooldown > 0;
	}

	public void startCooldown(ServerPlayer player) {
		cooldown = ThrownWeaponManager.getCooldownTicks(ability());
		cooldownPaused = player.isBlocking();
		sendCooldownPacket(player);
	}

	private void sendCooldownPacket(ServerPlayer player) {
		SimplePackets.THROW_WEAPON_COOLDOWN.sendToClient(List.of(ability().name(), String.valueOf(cooldown), String.valueOf(ThrownWeaponManager.getCooldownTicks(ability())), String.valueOf(cooldownPaused)), player);
	}

	@Override
	public void onEnd() {
		ServerPlayer player = getPlayer();
		if (player == null) return;
		ThrownWeapon.returnWeapons(player);
		ThrownWeaponManager.removeThrowableWeaponNBTs(player);
	}
}
