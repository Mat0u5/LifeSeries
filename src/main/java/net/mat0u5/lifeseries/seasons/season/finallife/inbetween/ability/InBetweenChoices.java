package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability;

import net.mat0u5.lifeseries.seasons.season.finallife.boogeyman.FinalLifeBoogeymanManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability.AbilityType;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility;
import net.mat0u5.matlib.utils.other.IntegerRange;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class InBetweenChoices {
	private static final List<Abilities> registered = new ArrayList<>();

	static {
		register(Abilities.AIR_JUMP);
		register(Abilities.BLAST_RESISTANCE);
		register(Abilities.DASH);
		register(Abilities.GRAPPLING_CROSSBOW);
		register(Abilities.GROUND_POUND);
		//? if > 1.20.3 {
		register(Abilities.EXTRA_REACH);
		//?}
		register(Abilities.FEATHER_FALLING);
		register(Abilities.FIRE_RESISTANCE);
		register(Abilities.HASTE);
		register(Abilities.HEALTH_VISION);
		register(Abilities.INVISIBILITY);
		register(Abilities.KNOCKBACK_RESISTANCE);
		register(Abilities.MORE_DROPS);
		register(Abilities.PROJECTILE_PROTECTION);
		register(Abilities.RESISTANCE);
		register(Abilities.SATURATION);
		register(Abilities.SECOND_WIND);
		register(Abilities.SHIELD_BASH);
		register(Abilities.SMOKE_SCREEN);
		//? if > 1.20.3 {
		register(Abilities.SMALLER);
		//?}
		register(Abilities.SNAIL_PROTECT);
		register(Abilities.SPEED);
		register(Abilities.SUMMON);
		register(Abilities.THROW_SWORDS);
		register(Abilities.THROW_AXES);
		register(Abilities.THROW_END_CRYSTALS);
		register(Abilities.TRIDENT);
	}

	public static void register(Abilities ability) {
		registered.add(ability);
	}

	public static List<InBetweenChoice> getPossibleChoices(ServerPlayer player, int deathNum) {
		boolean isFinalLifeBoogeyman = FinalLifeBoogeymanManager.isFinalLifeBoogeyman(player);
		Map<AbilityType, List<Abilities>> pools = new EnumMap<>(AbilityType.class);
		for (Abilities ability : registered) {
			if (ability == Abilities.SUMMON && (isFinalLifeBoogeyman || SummonAbility.getFirstWaitingPlayer() == null)) continue;
			if (!ability.isEnabled() || AbilityManager.hasStoredAbility(player, ability)) continue;
			pools.computeIfAbsent(ability.abilityType(), type -> new ArrayList<>()).add(ability);
		}

		List<InBetweenChoice> choices = new ArrayList<>();
		Set<AbilityType> types = isFinalLifeBoogeyman ? pools.keySet() : getAllowedTypes(player, deathNum, pools);
		for (AbilityType type : types) {
			for (Abilities ability : pools.get(type)) {
				choices.add(InBetweenChoice.of(ability));
			}
		}
		Collections.shuffle(choices);
		return choices;
	}

	private static Set<AbilityType> getAllowedTypes(ServerPlayer player, int deathNum, Map<AbilityType, List<Abilities>> pools) {
		Map<AbilityType, Integer> playerCounts = new EnumMap<>(AbilityType.class);
		for (Ability ability : AbilityManager.getPlayerAbilities(player)) {
			if (!ability.isForced()) playerCounts.merge(ability.ability().abilityType(), 1, Integer::sum);
		}
		Map<AbilityType, Integer> neededCounts = new EnumMap<>(AbilityType.class);
		for (Map.Entry<AbilityType, List<Abilities>> entry : pools.entrySet()) {
			AbilityType type = entry.getKey();
			int need = Math.min(type.targetCount() - playerCounts.getOrDefault(type, 0), entry.getValue().size());
			if (need > 0) {
				neededCounts.put(type, need);
			}
		}

		Set<AbilityType> inRange = EnumSet.noneOf(AbilityType.class);
		for (AbilityType type : pools.keySet()) {
			if (type.deathsRange().contains(deathNum)) inRange.add(type);
		}

		Set<AbilityType> allowed = EnumSet.noneOf(AbilityType.class);
		for (AbilityType type : neededCounts.keySet()) {
			if (!inRange.contains(type)) continue;
			Map<AbilityType, Integer> after = new EnumMap<>(neededCounts);
			after.merge(type, -1, Integer::sum);
			if (canFillTargets(after, deathNum + 1)) allowed.add(type);
		}
		if (!allowed.isEmpty()) {
			return allowed;
		}

		// Targets cannot be reached / are already reached.
		for (AbilityType type : neededCounts.keySet()) {
			if (inRange.contains(type)) {
				allowed.add(type);
			}
		}
		if (!allowed.isEmpty()) {
			return allowed;
		}
		if (!inRange.isEmpty()) {
			return inRange;
		}
		return pools.keySet();
	}

	private static boolean canFillTargets(Map<AbilityType, Integer> needed, int firstDeath) {
		List<IntegerRange> remaining = new ArrayList<>();
		for (Map.Entry<AbilityType, Integer> entry : needed.entrySet()) {
			IntegerRange range = entry.getKey().deathsRange();
			for (int i = 0; i < entry.getValue(); i++) remaining.add(range);
		}
		remaining.sort(Comparator.comparingInt(IntegerRange::max));
		int death = firstDeath;
		while (!remaining.isEmpty()) {
			IntegerRange next = null;
			for (IntegerRange range : remaining) {
				if (range.max() < death) return false;
				if (range.min() <= death) {
					next = range;
					break;
				}
			}
			if (next != null) {
				remaining.remove(next);
			}
			death++;
		}
		return true;
	}
}
