package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.matlib.config.entry.ConfigRef;
//? if > 1.20.3 {
import net.mat0u5.matlib.utils.player.AttributeUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
//?}

public class ExtraReachAbility extends Ability {
	public static final ConfigRef<Double> RANGE = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_EXTRA_REACH_RANGE);
	//? if > 1.20.3 {
	private static final AttributeUtils.AttributeHolder ENTITY_INTERACTION_RANGE = new AttributeUtils.AttributeHolder(Attributes.ENTITY_INTERACTION_RANGE);
	//?}
	public ExtraReachAbility() {
		//? if <= 1.20.3 {
		/*super(Abilities.EMPTY);
		*///?} else {
		super(Abilities.EXTRA_REACH);
		//?}
	}
	//? if > 1.20.3 {
	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		AttributeUtils.AttributeEntityInstance range = ENTITY_INTERACTION_RANGE.of(player);
		range.set(range.getDefaultValue() + RANGE.get());
	}

	@Override
	public void onEnd() {
		super.onEnd();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		ENTITY_INTERACTION_RANGE.of(player).reset();
	}
	//?}
}
