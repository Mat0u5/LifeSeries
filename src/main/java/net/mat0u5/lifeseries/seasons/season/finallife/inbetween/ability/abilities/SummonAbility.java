package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import com.google.gson.JsonObject;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.config.modifiable.ModifiableText;
import net.mat0u5.lifeseries.events.Events;
import net.mat0u5.lifeseries.seasons.season.doublelife.DoubleLife;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.window.InBetweenFileSync;
import net.mat0u5.lifeseries.seasons.subin.SubInManager;
import net.mat0u5.lifeseries.seasons.util.WatcherManager;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.utils.player.PlayerReference;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SummonAbility extends Ability {
	// Waiting players = specators that can be summoned if anyone gets the summon ability
	// List is saved and loaded in AbilityStorafe
	public static final List<UUID> waitingPlayers = new ArrayList<>();

	private static final int EMERGE_TICKS = 134; //Same as warden
	private static final int DIGGING_PARTICLES_TICKS = 90;

	@Nullable
	private UUID soulmateUUID;
	private boolean summoned;
	private float lastHealth = -1;
	private float lastSoulmateHealth;
	@Nullable
	private Integer lastLives;

	public SummonAbility() {
		super(Abilities.SUMMON);
	}

	@Override
	public void saveExtraData(JsonObject json) {
		if (soulmateUUID != null) {
			json.addProperty("soulmate", soulmateUUID.toString());
			json.addProperty("summoned", summoned);
		}
	}

	@Override
	public void loadExtraData(JsonObject json) {
		if (json.has("soulmate")) {
			soulmateUUID = UUID.fromString(json.get("soulmate").getAsString());
			summoned = !json.has("summoned") || json.get("summoned").getAsBoolean();
		}
	}

	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		ServerPlayer soulmate = summoned ? getSoulmatePlayer() : null;
		syncLives(player, soulmate);
		if (!isAliveInSurvival(player) || !isAliveInSurvival(soulmate)) { // Also does null checks
			lastHealth = -1;
			return;
		}
		if (lastHealth >= 0) {
			float playerHealthChange = player.getHealth() - Math.min(lastHealth, player.getMaxHealth());
			float soulmateHealthChange = soulmate.getHealth() - Math.min(lastSoulmateHealth, soulmate.getMaxHealth());
			float newHealth = player.getHealth() + soulmateHealthChange;
			if (newHealth <= 0) {
				lastHealth = -1;
				DoubleLife.killSoulmate(soulmate, player);
				return;
			}
			if (playerHealthChange < 0 && soulmateHealthChange >= 0) {
				PlayerUtils.damageTick(soulmate); // Player lost damage, soulmate didnt
			}
			if (soulmateHealthChange < 0 && playerHealthChange >= 0) {
				PlayerUtils.damageTick(player); // soulmate lost damage, Player didnt
			}
			player.setHealth(newHealth);
		}
		soulmate.setHealth(player.getHealth());
		lastHealth = player.getHealth();
		lastSoulmateHealth = soulmate.getHealth();
	}

	public void syncLives(ServerPlayer player, ServerPlayer soulmate) {
		if (player == null || soulmate == null) return;
		Integer lives = ((IPlayer) player).ls$getLives();
		Integer soulmateLives = ((IPlayer) soulmate).ls$getLives();
		if (lives == null || soulmateLives == null) return;
		if (!lives.equals(soulmateLives)) {
			if (lives.equals(lastLives)) {
				lives = soulmateLives;
				((IPlayer) player).ls$setLives(lives);
			}
			else {
				((IPlayer) soulmate).ls$setLives(lives);
			}
		}
		lastLives = lives;
	}

	@Override
	public void onEnd() {
		super.onEnd();
		lastHealth = -1;
		TaskScheduler.scheduleTask(1, () -> {
			ServerPlayer soulmate = getSoulmatePlayer();
			if (soulmate != null) {
				AbilityManager.resetPlayerMaxHealth(soulmate);
				if (isAliveInSurvival(soulmate) && InBetweenManager.isInInBetween(soulmate) && !InBetweenManager.hasInBetweenInstance(soulmate)) {
					InBetweenManager.exitInBetween(soulmate, null);
				}
			}
		});
	}

	@Override
	public boolean hasKeyTrigger() {
		return true;
	}

	@Override
	public void trigger(ServerPlayer player) {
		if (summoned) return; // Already summoned this session
		if (!isAliveInSurvival(player) || InBetweenManager.isInInBetween(player)) return;
		ServerPlayer soulmate = soulmateUUID == null ? getFirstWaitingPlayer() : getSoulmatePlayer();
		if (soulmate == null || !soulmate.isAlive()) {
			Component message = soulmateUUID == null ? ModifiableText.FINALLIFE_ABILITIES_SUMMON_NONE_ONLINE.get() : ModifiableText.FINALLIFE_ABILITIES_SUMMON_SOULMATE_OFFLINE.get(SubInManager.getNameFromUUID(soulmateUUID));
			PlayerUtils.displayMessageToPlayer(player, message, 80);
			return;
		}

		soulmateUUID = SubInManager.subOrSubout(soulmate.getUUID());
		summoned = true;
		waitingPlayers.remove(soulmateUUID);
		AbilityManager.saveStoredAbilities();
		AbilityManager.resetPlayerMaxHealth(player);
		AbilityManager.sendUpdatePacket(player);
		Events.updatePlayerListsNextTick = true;

		if (WatcherManager.isWatcher(soulmate)) {
			WatcherManager.removeWatcher(soulmate);
		}

		// Sync lives, deaths etc.
		Integer lives = ((IPlayer) player).ls$getLives();
		if (lives != null) {
			((IPlayer) soulmate).ls$setLives(lives);
		}

		InBetweenManager.setDeaths(soulmate, InBetweenManager.getDeaths(player));
		InBetweenFileSync.checkPlayerMemories(soulmate);

		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		LevelUtils.teleport(soulmate, level, LevelUtils.getCloseBlockPos(level, player.blockPosition(), 3, 2, true));
		soulmate.setGameMode(GameType.SURVIVAL);
		soulmate.lookAt(EntityAnchorArgument.Anchor.EYES, player.getEyePosition());
		emergeFromGround(soulmate, level);
	}

	private static void emergeFromGround(ServerPlayer player, ServerLevel level) {
		player.setPose(Pose.EMERGING);
		ModifiableSound.FINALLIFE_ABILITY_SUMMON.playFromWorld(level, player.getX(), player.getY(), player.getZ(), SoundSource.PLAYERS, 5, 1);
		PlayerReference ref = PlayerReference.of(player);
		for (int i = 0; i < DIGGING_PARTICLES_TICKS; i++) {
			TaskScheduler.scheduleTask(i, () -> spawnDiggingParticles(ref.get()));
		}
		TaskScheduler.scheduleTask(EMERGE_TICKS, () -> {
			ServerPlayer emerged = ref.get();
			if (emerged != null && emerged.hasPose(Pose.EMERGING)) {
				emerged.setPose(Pose.STANDING);
				PlayerUtils.broadcastMessage(ModifiableText.FINALLIFE_ABILITIES_SUMMON_MESSAGE_JOIN.get(emerged.getDisplayName()));
			}
		});
	}

	private static void spawnDiggingParticles(ServerPlayer player) {
		if (player == null) return;
		BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, player.getBlockStateOn());
		((IPlayer) player).ls$getServerLevel().sendParticles(particle, player.getX(), player.getY(), player.getZ(), 30, 0.35, 0, 0.35, 0);
	}

	private static boolean isAliveInSurvival(ServerPlayer player) {
		return player != null && player.isAlive() && !player.isSpectator();
	}

	// uuid;username
	public String getSoulmateInfoForPacket() {
		if (soulmateUUID == null) return "";
		return getSoulmateUUID() + ";" + SubInManager.getNameFromUUID(soulmateUUID);
	}

	@Nullable
	public UUID getSoulmateUUID() {
		return SubInManager.subOrSubout(soulmateUUID);
	}

	@Nullable
	private ServerPlayer getSoulmatePlayer() {
		return PlayerUtils.getPlayer(getSoulmateUUID());
	}

	public static UUID getUUIDOrSummonerUUID(UUID uuid) {
		SummonAbility ability = AbilityManager.getSummonAbility(uuid);
		return ability == null ? uuid : ability.getPlayerUUID();
	}

	public static boolean isSummoned(UUID uuid) {
		return !getUUIDOrSummonerUUID(uuid).equals(uuid);
	}

	@Nullable
	public static ServerPlayer getSoulmate(UUID summoner) {
		SummonAbility ability = AbilityManager.getSummonAbility(summoner);
		if (ability == null || summoner.equals(ability.getSoulmateUUID())) return null;
		return ability.getSoulmatePlayer();
	}

	public static boolean shouldShareLives(ServerPlayer player, ServerPlayer other) {
		SummonAbility ability = AbilityManager.getSummonAbility(player.getUUID());
		return ability != null && ability.summoned && player != other && ability == AbilityManager.getSummonAbility(other.getUUID());
	}

	public static void onPlayerDeath(ServerPlayer player) {
		UUID uuid = player.getUUID();
		ServerPlayer soulmate = isSummoned(uuid) ? PlayerUtils.getPlayer(getUUIDOrSummonerUUID(uuid)) : getSoulmate(uuid); // The other person in the duo
		if (isAliveInSurvival(soulmate)) {
			DoubleLife.killSoulmate(player, soulmate);
		}
	}

	public static boolean preventsFoodHeal(ServerPlayer player) {
		SummonAbility ability = AbilityManager.getSummonAbility(player.getUUID());
		if (ability == null) return false;
		ServerPlayer summoner = ability.getPlayer();
		ServerPlayer soulmate = ability.getSoulmatePlayer();
		if (!isAliveInSurvival(summoner) || !isAliveInSurvival(soulmate)) return false;

		//Only one player heals from food.
		if (player == summoner) {
			return getFoodRegenRate(soulmate) > getFoodRegenRate(summoner);
		}
		return getFoodRegenRate(summoner) >= getFoodRegenRate(soulmate);
	}

	private static int getFoodRegenRate(ServerPlayer player) {
		FoodData food = player.getFoodData();
		if (food.getFoodLevel() >= 20 && food.getSaturationLevel() > 0) return 2;
		return food.getFoodLevel() >= 18 ? 1 : 0;
	}

	public static boolean isAwaitingSummon(ServerPlayer player) {
		if (player == null) return false;
		if (waitingPlayers.contains(SubInManager.subOrSubout(player.getUUID()))) return true;
		SummonAbility ability = AbilityManager.getSummonAbility(player.getUUID());
		return ability != null && !ability.summoned && player.getUUID().equals(ability.getSoulmateUUID());
	}

	public void onSessionStart() {
		if (soulmateUUID == null || !summoned) return;
		summoned = false;
		lastHealth = -1;
		ServerPlayer player = getPlayer();
		if (player != null) {
			AbilityManager.sendUpdatePacket(player);
		}
	}

	@Nullable
	public static ServerPlayer getFirstWaitingPlayer() {
		for (UUID uuid : waitingPlayers) {
			ServerPlayer player = PlayerUtils.getPlayer(SubInManager.subOrSubout(uuid));
			if (player != null && player.isAlive()) {
				return player;
			}
		}
		return null;
	}

	public static void setToSpectatorIfWaitingSummon(ServerPlayer player) {
		if (isAwaitingSummon(player) && !player.isSpectator() && !InBetweenManager.isInInBetween(player)) {
			player.setGameMode(GameType.SPECTATOR);
		}
	}

	public static void addWaitingPlayer(UUID uuid) {
		waitingPlayers.add(uuid);
		AbilityManager.saveStoredAbilities();
		Events.updatePlayerListsNextTick = true;
	}

	public static void removeWaitingPlayer(UUID uuid) {
		waitingPlayers.remove(uuid);
		AbilityManager.saveStoredAbilities();
		Events.updatePlayerListsNextTick = true;
		ServerPlayer player = PlayerUtils.getPlayer(SubInManager.subOrSubout(uuid));
		if (player != null && ((IPlayer) player).ls$isAlive()) {
			PlayerUtils.safelyPutIntoSurvival(player);
		}
	}
}
