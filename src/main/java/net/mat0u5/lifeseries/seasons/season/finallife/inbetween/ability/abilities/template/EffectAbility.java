package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template;

import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
//? if > 1.20.3
import net.minecraft.core.Holder;

import java.util.function.Supplier;

public abstract class EffectAbility extends Ability {
	//? if <= 1.20.3 {
	/*private final MobEffect effect;
	*///?} else {
	private final Holder<MobEffect> effect;
	//?}

	private final Supplier<Integer> amplifier;
	private int appliedAmplifier = -1;

	//? if <= 1.20.3 {
	/*public EffectAbility(Abilities ability, MobEffect effect, Supplier<Integer> amplifier) {
	*///?} else {
	public EffectAbility(Abilities ability, Holder<MobEffect> effect, Supplier<Integer> amplifier) {
	//?}
		super(ability);
		this.effect = effect;
		this.amplifier = amplifier;
	}

	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		if (player == null || player.isSpectator()) return;
		int amplifier = this.amplifier.get();
		MobEffectInstance effect = player.getEffect(this.effect);
		if (effect != null && (effect.getAmplifier() > amplifier || !effect.endsWithin(20))) return;
		player.addEffect(new MobEffectInstance(this.effect, 100, amplifier, false, false, false));
		appliedAmplifier = amplifier;
	}

	@Override
	public void onEnd() {
		super.onEnd();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		MobEffectInstance effect = player.getEffect(this.effect);
		if (effect != null && effect.getAmplifier() == appliedAmplifier && effect.endsWithin(100) && !effect.showIcon()) {
			player.removeEffect(this.effect);
		}
	}
}
