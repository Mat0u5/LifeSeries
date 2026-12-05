package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeaponManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeapon;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.minecraft.server.level.ServerPlayer;

public class ThrowSwordsAbility extends Ability {

	public ThrowSwordsAbility() {
		this(Abilities.THROW_SWORDS);
	}

	protected ThrowSwordsAbility(Abilities ability) {
		super(ability);
	}

	@Override
	public void onEnd() {
		ServerPlayer player = getPlayer();
		if (player == null) return;
		ThrownWeapon.returnWeapons(player);
		ThrownWeaponManager.removeThrowableWeaponNBTs(player);
	}
}
