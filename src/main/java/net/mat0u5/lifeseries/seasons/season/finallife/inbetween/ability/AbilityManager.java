package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.events.Events;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.ParryAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SmokeScreenAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SnailProtectAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.ThrowEndCrystalsAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.seasons.subin.SubInManager;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.utils.player.AttributeUtils;
import net.mat0u5.matlib.utils.player.PlayerReference;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class AbilityManager {
	private static final Map<UUID, List<Ability>> abilities = new HashMap<>();
	private static final Set<Abilities> disabledAbilities = EnumSet.noneOf(Abilities.class);
	public static final Map<UUID, Integer> permanentHearts = new HashMap<>();
	private static final Map<UUID, List<Abilities>> pendingMessages = new HashMap<>();

	// Sub-ins use the abilities of the player they are substituting
	private static UUID getOwner(ServerPlayer player) {
		return SubInManager.subOrSubout(player.getUUID());
	}

	public static void saveStoredAbilities() {
		AbilityStorage.save(abilities);
	}

	public static void loadStoredAbilities() {
		abilities.clear();
		abilities.putAll(AbilityStorage.load());
		disabledAbilities.clear();
		for (Abilities ability : Abilities.values()) {
			if (!ability.isEnabled()) disabledAbilities.add(ability);
		}
		abilities.forEach((uuid, list) -> list.forEach(ability -> {
			assignTriggerSlot(uuid, ability); // Older saves have no slots
			ability.bindOwner(uuid);
			if (ability.getPlayer() != null && ability.ability().isEnabled()) ability.onStart();
		}));
		sendUpdatePacket(PlayerUtils.getAllPlayers());
	}

	public static void tick() {
		checkDisabledAbilities();
		PlayerUtils.getAllPlayers().forEach(SummonAbility::setToSpectatorIfWaitingSummon);
		for (ServerPlayer player : PlayerUtils.getAllFunctioningPlayers()) {
			getActiveAbilities(player).forEach(Ability::tick);
		}
		SnailProtectAbility.updateShoulderSnails();
		SmokeScreenAbility.tickClouds();
		ParryAbility.tickDiscombobulated();
	}

	private static void checkDisabledAbilities() {
		for (Abilities ability : Abilities.values()) {
			boolean disabled = !ability.isEnabled();
			boolean storedDisabled = disabledAbilities.contains(ability);
			if (disabled == storedDisabled) continue;

			if (disabled) {
				disabledAbilities.add(ability);
			}
			else {
				disabledAbilities.remove(ability);
			}

			for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
				Ability abilityInstance = getStoredAbility(player, ability);
				if (abilityInstance == null) continue;
				if (disabled) {
					abilityInstance.onEnd();
				}
				else {
					abilityInstance.onStart();
				}
				resetPlayerMaxHealth(player);
				sendUpdatePacket(player);
			}
		}
	}

	public static void onReload() {
		abilities.values().forEach(abilityList -> abilityList.forEach(Ability::reloadHeartsChange));
		PlayerUtils.getAllPlayers().forEach(AbilityManager::resetPlayerMaxHealth);
		sendUpdatePacket(PlayerUtils.getAllPlayers());
	}

	public static void resetAllAbilities() {
		permanentHearts.clear();
		pendingMessages.clear();
		PlayerUtils.getAllPlayers().forEach(AbilityManager::clearAbilities);
		abilities.clear();
		SummonAbility.waitingPlayers.clear();
		saveStoredAbilities();
		sendUpdatePacket(PlayerUtils.getAllPlayers());
	}

	public static void onSessionStart() {
		abilities.values().forEach(list -> list.forEach(ability -> {
			if (ability instanceof SummonAbility summonAbility) {
				summonAbility.onSessionStart();
			}
		}));
		saveStoredAbilities();
		Events.updatePlayerListsNextTick = true;
	}

	public static void onPlayerJoin(ServerPlayer player) {
		SummonAbility.setToSpectatorIfWaitingSummon(player);
		Events.updatePlayerListsNextTick = true;
		sendUpdatePacket(player);
		PlayerReference ref = PlayerReference.of(player);
		TaskScheduler.scheduleTask(1, () -> {
			ServerPlayer joined = ref.get();
			if (joined != null) getActiveAbilities(joined).forEach(Ability::onStart);
		});
	}

	public static void onPlayerDisconnect(ServerPlayer player) {
		getActiveAbilities(player).forEach(Ability::onEnd);
	}

	public static void preSubIn(ServerPlayer player) {
		getActiveAbilities(player).forEach(Ability::onEnd);
	}

	public static void postSubIn(ServerPlayer player) {
		resetPlayerMaxHealth(player);
		getActiveAbilities(player).forEach(Ability::onStart);
		sendUpdatePacket(PlayerUtils.getAllPlayers());
		Events.updatePlayerListsNextTick = true;
	}

	public static float modifyDamage(ServerPlayer player, DamageSource source, float amount) {
		for (Ability ability : getActiveAbilities(player)) {
			amount = ability.modifyDamage(source, amount);
		}
		return amount;
	}

	public static float capDamageAfterArmor(DamageSource source, float amount) {
		float cap1 = ThrowEndCrystalsAbility.capCrystalDamage(source, amount);
		float cap2 = ParryAbility.capCounterDamage(source, cap1);
		return cap2;
	}

	public static boolean preventDamage(ServerPlayer player, DamageSource source, float amount) {
		for (Ability ability : getActiveAbilities(player)) {
			if (ability.preventDamage(source, amount)) return true;
		}
		return false;
	}

	// This runs after all the damage calculation, when we know at what health the player will end up at.
	public static boolean preventHealthLoss(ServerPlayer player, DamageSource source, float newHealth) {
		for (Ability ability : getActiveAbilities(player)) {
			if (ability.preventHealthLoss(source, newHealth)) return true;
		}
		return false;
	}

	public static void onPlayerDamage(ServerPlayer player, DamageSource source, float amount) {
		getActiveAbilities(player).forEach(ability -> ability.onDamaged(source, amount));
		if (source.getEntity() instanceof ServerPlayer attacker && attacker != player) {
			onAttackEntity(attacker, player);
		}
	}

	public static void onAttackEntity(ServerPlayer player, Entity target) {
		getActiveAbilities(player).forEach(ability -> ability.onAttack(target));
	}

	public static void onChosen(ServerPlayer player, InBetweenChoice choice) {
		if (choice.isEmpty()) return;
		Ability abilityInstance = choice.ability();
		addAbility(player, abilityInstance, true);
	}

	public static void addAbility(ServerPlayer player, Abilities ability, boolean delayedMessage) {
		addAbility(player, ability.createAbility(), delayedMessage);
	}

	public static void addAbility(ServerPlayer player, Ability abilityInstance, boolean delayedMessage) {
		if (!abilityInstance.ability().isEnabled() || hasStoredAbility(player, abilityInstance.ability())) return;
		abilityInstance.reloadHeartsChange();

		UUID owner = getOwner(player);
		if (!abilities.containsKey(owner)) {
			abilities.put(owner, new ArrayList<>());
		}
		assignTriggerSlot(owner, abilityInstance);
		abilities.get(owner).add(abilityInstance);
		saveStoredAbilities();
		resetPlayerMaxHealth(player);
		player.heal(abilityInstance.getHeartsChange()*2);
		abilityInstance.bindOwner(owner);
		abilityInstance.onStart();
		sendUpdatePacket(player);

		Abilities ability = abilityInstance.ability();
		if (delayedMessage) {
			pendingMessages.computeIfAbsent(player.getUUID(), key -> new ArrayList<>()).add(ability);
			schedulePendingMessages(PlayerReference.of(player), 100);
		}
		else {
			addAbilityMessage(player, ability);
		}
	}

	public static void setForcedAbility(ServerPlayer player, Abilities ability, boolean shouldHave) {
		UUID owner = getOwner(player);
		Ability current = getStoredAbility(player, ability);
		if (shouldHave && current == null) {
			Ability abilityInstance = ability.createAbility().setForced();
			assignTriggerSlot(owner, abilityInstance);
			abilities.computeIfAbsent(owner, uuid -> new ArrayList<>()).add(abilityInstance);
			abilityInstance.bindOwner(owner);
			if (ability.isEnabled()) abilityInstance.onStart();
			sendUpdatePacket(player);
		}
		else if (!shouldHave && current != null && current.isForced()) {
			if (ability.isEnabled()) current.onEnd();
			abilities.get(owner).remove(current);
			sendUpdatePacket(player);
		}
	}

	public static void clearAbilities(ServerPlayer player) {
		boolean hadAbilities = !getPlayerAbilities(player).isEmpty();
		getActiveAbilities(player).forEach(Ability::onEnd);
		abilities.put(getOwner(player), new ArrayList<>());
		permanentHearts.remove(getOwner(player));
		pendingMessages.remove(player.getUUID());
		saveStoredAbilities();
		resetPlayerMaxHealth(player);
		sendUpdatePacket(player);
		if (hadAbilities) removeAbilityMessage(player);
	}

	public static void removeAbilitiesKeepHearts(UUID uuid) {
		UUID owner = PlayerUtils.getPlayer(uuid) == null ? uuid : SubInManager.subOrSubout(uuid);
		List<Ability> currentAbilities = abilities.get(owner);
		if (currentAbilities == null || currentAbilities.isEmpty()) return;
		ServerPlayer player = PlayerUtils.getPlayer(SubInManager.subOrSubout(owner));
		int hearts = 0;
		for (Ability ability : getActiveAbilities(owner)) {
			if (ability.isForced()) continue;
			hearts += ability.getHeartsChange();
			if (player != null) {
				ability.onEnd();
			}
		}
		currentAbilities.removeIf(ability -> !ability.isForced());
		pendingMessages.remove(uuid);

		if (hearts != 0) {
			permanentHearts.merge(owner, hearts, Integer::sum);
		}
		saveStoredAbilities();
		if (player != null) {
			resetPlayerMaxHealth(player);
			sendUpdatePacket(player);
		}
	}

	public static void removeAbility(ServerPlayer player, Abilities ability) {
		Ability abilityInstance = getStoredAbility(player, ability);
		if (abilityInstance == null) return; // Does not have this ability
		if (ability.isEnabled()) abilityInstance.onEnd();
		abilities.get(getOwner(player)).remove(abilityInstance);
		saveStoredAbilities();
		resetPlayerMaxHealth(player);
		sendUpdatePacket(player);
		removeAbilityMessage(player);
	}

	// Gives the ability the first free trigger keybind
	private static void assignTriggerSlot(UUID owner, Ability abilityInstance) {
		if (!abilityInstance.hasKeyTrigger() || abilityInstance.getTriggerSlot() >= 0) return;
		Set<Integer> used = new HashSet<>();
		for (Ability other : abilities.getOrDefault(owner, List.of())) {
			if (other != abilityInstance) used.add(other.getTriggerSlot());
		}
		for (int slot = 0; slot < Ability.TRIGGER_KEYBIND_SLOTS; slot++) {
			if (!used.contains(slot)) {
				abilityInstance.setTriggerSlot(slot);
				return;
			}
		}
	}

	private static void addAbilityMessage(ServerPlayer player, Abilities ability) {
		SimplePackets.ABILITY_GAIN_MESSAGE.sendToClient(ability.name(), player);
		ModifiableSound.FINALLIFE_ABILITY_GAIN.play(player);
	}

	private static void schedulePendingMessages(PlayerReference ref, int delay) {
		TaskScheduler.schedulePriorityTask(delay, () -> {
			ServerPlayer player = ref.get();
			if (player == null || !pendingMessages.containsKey(player.getUUID())) return;
			if (InBetweenManager.isInInBetween(player)) {
				schedulePendingMessages(ref, 20);
				return;
			}
			pendingMessages.remove(player.getUUID()).forEach(ability -> SimplePackets.ABILITY_GAIN_MESSAGE.sendToClient(ability.name(), player));
			ModifiableSound.FINALLIFE_ABILITY_GAIN.play(player);
		});
	}

	private static void removeAbilityMessage(ServerPlayer player) {
		ModifiableSound.FINALLIFE_ABILITY_LOSE.play(player);
	}

	// Includes disabled abilities
	public static List<Ability> getPlayerAbilities(ServerPlayer player) {
		return abilities.getOrDefault(getOwner(player), List.of());
	}

	public static List<Ability> getActiveAbilities(ServerPlayer player) {
		return getActiveAbilities(getOwner(player));
	}

	private static List<Ability> getActiveAbilities(UUID owner) {
		List<Ability> active = new ArrayList<>();
		for (Ability ability : abilities.getOrDefault(owner, List.of())) {
			if (ability.ability().isEnabled()) {
				active.add(ability);
			}
		}
		return active;
	}

	public static boolean hasAbility(ServerPlayer player, Abilities ability) {
		Ability abilityInstance = getAbility(player, ability);
		return abilityInstance != null;
	}

	// Only returns if the ability is enabled
	public static Ability getAbility(ServerPlayer player, Abilities ability) {
		if (!ability.isEnabled()) return null;
		return getStoredAbility(player, ability);
	}

	public static boolean hasStoredAbility(ServerPlayer player, Abilities ability) {
		return getStoredAbility(player, ability) != null;
	}

	private static Ability getStoredAbility(ServerPlayer player, Abilities ability) {
		for (Ability abilityInstance : getPlayerAbilities(player)) {
			if (abilityInstance.ability() == ability) {
				return abilityInstance;
			}
		}
		return null;
	}

	// Gets the summon ability, uuid can be both the summoner and summoned player.
	@Nullable
	public static SummonAbility getSummonAbility(UUID uuid) {
		for (UUID owner : abilities.keySet()) {
			for (Ability ability : getActiveAbilities(owner)) {
				if (!(ability instanceof SummonAbility summonAbility)) continue;
				if (summonAbility.getSoulmateUUID() == null) continue;
				if (summonAbility.getPlayerUUID().equals(uuid) || summonAbility.getSoulmateUUID().equals(uuid)) {
					return summonAbility;
				}
			}
		}
		return null;
	}

	public static SummonAbility.SummonType pickSummonType() {
		List<SummonAbility.SummonType> types = Arrays.asList(SummonAbility.SummonType.values());
		Collections.shuffle(types);

		SummonAbility.SummonType leastUsed = null;
		int leastUses = 0;
		for (SummonAbility.SummonType type : types) {
			int uses = countSummonType(type);
			if (leastUsed == null || uses < leastUses) {
				leastUsed = type;
				leastUses = uses;
			}
		}
		return leastUsed;
	}

	private static int countSummonType(SummonAbility.SummonType type) {
		int count = 0;
		for (List<Ability> list : abilities.values()) {
			for (Ability ability : list) {
				if (ability instanceof SummonAbility summonAbility && summonAbility.getType() == type) {
					count++;
				}
			}
		}
		return count;
	}

	public static void resetPlayerMaxHealth(ServerPlayer player) {
		UUID healthOwner = SubInManager.subOrSubout(SummonAbility.getUUIDOrSummonerUUID(player.getUUID()));
		double health = LifeSeries.seasonConfig.MAX_PLAYER_HEALTH.get() + permanentHearts.getOrDefault(healthOwner, 0) * 2;
		for (Ability ability : getActiveAbilities(healthOwner)) {
			health += ability.getHeartsChange()*2;
		}
		AttributeUtils.MAX_HEALTH.of(player).set(health);
		ServerPlayer soulmate = SummonAbility.getSoulmate(player.getUUID());
		if (soulmate != null) {
			AttributeUtils.MAX_HEALTH.of(soulmate).set(health);
		}
	}

	public static void sendUpdatePacket(ServerPlayer player) {
		sendUpdatePacket(List.of(player));
	}

	public static void sendUpdatePacket(List<ServerPlayer> players) {
		if (!LifeSeries.isSeason(Seasons.FINAL_LIFE)) {
			SimplePackets.ACTIVE_ABILITIES.sendToClient(List.of(), players);
			SimplePackets.SHOULDER_SNAILS_INFO.sendToClient(List.of(), players);
			return;
		}
		SnailProtectAbility.sendShoulderSnailPackets(players);
		for (ServerPlayer player : players) {
			List<String> abilities = new ArrayList<>();
			for (Ability ability : getActiveAbilities(player)) {
				String extraInfo = "";
				if (ability instanceof SummonAbility summonAbility) {
					extraInfo = summonAbility.getInfoForPacket();
				}
				abilities.add(ability.ability().name() + ";" + ability.getHeartsChange() + ";" + ability.getTriggerSlot() + ";" + extraInfo);
			}
			SimplePackets.ACTIVE_ABILITIES.sendToClient(abilities, player);
		}
	}

	public static void onTriggerAbilityPacket(ServerPlayer player, int slot) {
		if (InBetweenManager.isInInBetween(player)) return;
		for (Ability ability : getActiveAbilities(player)) {
			if (!ability.hasKeyTrigger() || ability.getTriggerSlot() != slot) continue;
			if (ability instanceof ChargeAbility chargeAbility && chargeAbility.isOnCooldown()) {
				chargeAbility.sendChargesPacket(player);
				((IPlayer) player).ls$message(ModifiableText.FINALLIFE_ABILITIES_ON_COOLDOWN.get(ability.ability().title()), true);
				return;
			}
			ability.trigger(player);
			return;
		}
	}
}
