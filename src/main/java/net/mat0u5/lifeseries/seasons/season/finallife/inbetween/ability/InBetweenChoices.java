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
		register(Abilities.RIDE_RAVAGER);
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
		if (isFinalLifeBoogeyman) {
			for (List<Abilities> pool : pools.values()) {
				for (Abilities ability : pool) choices.add(InBetweenChoice.of(ability));
			}
			Collections.shuffle(choices);
			return choices;
		}

		List<InBetweenChoice> rest = new ArrayList<>();
		for (AbilityType type : getAllowedTypes(player, deathNum, pools)) {
			List<Abilities> pool = new ArrayList<>(pools.get(type));
			Collections.shuffle(pool);
			choices.add(InBetweenChoice.of(pool.get(0)));
			for (int i = 1; i < pool.size(); i++) rest.add(InBetweenChoice.of(pool.get(i)));
		}
		Collections.shuffle(rest);
		choices.addAll(rest);
		return choices;
	}

	private static List<AbilityType> getAllowedTypes(ServerPlayer player, int deathNum, Map<AbilityType, List<Abilities>> pools) {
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

		List<AbilityType> inRange = new ArrayList<>();
		for (AbilityType type : pools.keySet()) {
			if (type.deathsRange().contains(deathNum)) inRange.add(type);
		}
		Collections.shuffle(inRange);

		Map<AbilityType, Long> paths = new EnumMap<>(AbilityType.class);
		Map<String, Long> memo = new HashMap<>();
		for (AbilityType type : neededCounts.keySet()) {
			if (!inRange.contains(type)) continue;
			Map<AbilityType, Integer> after = new EnumMap<>(neededCounts);
			after.merge(type, -1, Integer::sum);
			long count = countPaths(after, deathNum + 1, memo);
			if (count > 0) paths.put(type, count);
		}
		if (!paths.isEmpty()) {
			List<AbilityType> allowed = new ArrayList<>(paths.keySet());
			Collections.shuffle(allowed);
			allowed.sort(Comparator.comparingLong(paths::get).reversed());
			return allowed;
		}

		// Targets cannot be reached / are already reached.
		List<AbilityType> allowed = new ArrayList<>();
		for (AbilityType type : inRange) {
			if (neededCounts.containsKey(type)) allowed.add(type);
		}
		if (!allowed.isEmpty()) {
			return allowed;
		}
		if (!inRange.isEmpty()) {
			return inRange;
		}
		allowed.addAll(pools.keySet());
		Collections.shuffle(allowed);
		return allowed;
	}

	private static long countPaths(Map<AbilityType, Integer> needed, int death, Map<String, Long> memo) {
		if (!canFillTargets(needed, death)) return 0;
		if (needed.values().stream().allMatch(count -> count <= 0)) return 1;
		String key = death + needed.toString();
		Long cached = memo.get(key);
		if (cached != null) return cached;

		long paths = 0;
		boolean anyInRange = false;
		for (Map.Entry<AbilityType, Integer> entry : needed.entrySet()) {
			if (entry.getValue() <= 0 || !entry.getKey().deathsRange().contains(death)) continue;
			anyInRange = true;
			Map<AbilityType, Integer> after = new EnumMap<>(needed);
			after.merge(entry.getKey(), -1, Integer::sum);
			long count = countPaths(after, death + 1, memo);
			paths = paths + count < 0 ? Long.MAX_VALUE : paths + count;
		}
		if (!anyInRange) paths = countPaths(needed, death + 1, memo);
		memo.put(key, paths);
		return paths;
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
