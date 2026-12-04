package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.DamageReductionAbility;
import net.minecraft.tags.DamageTypeTags;

public class FireResistanceAbility extends DamageReductionAbility {
	public FireResistanceAbility() {
		super(Abilities.FIRE_RESISTANCE, DamageTypeTags.IS_FIRE, 0.5F);
	}
}
