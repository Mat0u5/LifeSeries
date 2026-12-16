package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.utils.player.AttributeUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class KnockbackResistanceAbility extends Ability {
	private static final AttributeUtils.AttributeHolder KNOCKBACK_RESISTANCE = new AttributeUtils.AttributeHolder(Attributes.KNOCKBACK_RESISTANCE);
	public static final ConfigRef<Double> VALUE = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_KNOCKBACK_RESISTANCE_VALUE);

	public KnockbackResistanceAbility() {
		super(Abilities.KNOCKBACK_RESISTANCE);
	}

	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		KNOCKBACK_RESISTANCE.of(player).set(VALUE.get());
	}

	@Override
	public void onEnd() {
		super.onEnd();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		KNOCKBACK_RESISTANCE.of(player).reset();
	}
}
