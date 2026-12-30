package net.mat0u5.lifeseries.seasons.season.finallife.inbetween;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.entity.triviabot.TriviaBot;
import net.mat0u5.lifeseries.network.LifeSeriesNetworkHandlerServer;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.ParticleRegistry;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLife;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.InBetweenChoice;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.InBetweenChoiceManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.InBetweenChoices;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.sound.InBetweenSounds;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.trivia.InBetweenTriviaManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.window.InBetweenFileSync;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.window.InBetweenWindowManager;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.events.EventResult;
import net.mat0u5.matlib.utils.player.PlayerReference;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if >= 1.20.5
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;

//? if <= 1.20.5 {
/*import net.minecraft.core.BlockPos;
*///?} else if <= 1.21 {
/*import net.minecraft.world.level.portal.DimensionTransition;
*///?} else {
import net.minecraft.world.level.portal.TeleportTransition;
//?}

import static net.mat0u5.lifeseries.LifeSeries.currentSeason;
import static net.mat0u5.lifeseries.LifeSeries.livesManager;
import static net.mat0u5.matlib.MatLib.server;

public class InBetweenManager {
	public static final String DIMENSION_ID = "in_between";
	public static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, IdentifierHelper.lifeseries(DIMENSION_ID));

	public static final ConfigRef<Boolean> ENABLED = ConfigRef.of(() -> FinalLifeConfig.get().IN_BETWEEN);
	public static final ConfigRef<Boolean> ISOLATE_CHAT = ConfigRef.of(() -> FinalLifeConfig.get().IN_BETWEEN_ISOLATE_CHAT); // Synced Value

	private static final Map<UUID, InBetweenInstance> instances = new HashMap<>();
	private static final Set<UUID> preparedRespawns = new HashSet<>();
	private static final Map<UUID, SavedChoices> savedChoices = new HashMap<>(); // To prevent disconnect abusing getting new choices
	private record SavedChoices(int deathNumber, List<InBetweenChoice> choices) {}

	@Nullable
	public static ServerLevel getLevel() {
		if (server == null) return null;
		return server.getLevel(DIMENSION);
	}

	public static boolean isInInBetween(Entity entity) {
		return entity != null && entity.level().dimension() == DIMENSION;
	}

	public static boolean shouldBlockInteractions(Player player) {
		return isInInBetween(player) && !player.isCreative() && !player.isSpectator();
	}

	public static boolean shouldBlockEntityInteraction(Player player, Entity entity) {
		if (entity instanceof TriviaBot) return false;
		return shouldBlockInteractions(player);
	}

	public static boolean shouldBlockItemUse(Player player, ItemStack stack) {
		if (isFood(stack)) return false;
		return shouldBlockInteractions(player);
	}

	private static boolean isFood(ItemStack stack) {
		//? if <= 1.20.3 {
		/*return stack.isEdible();
		*///?} else {
		return stack.has(DataComponents.FOOD);
		//?}
	}

	private static boolean isFinalLife() {
		return LifeSeries.isSeason(Seasons.FINAL_LIFE);
	}

	public static boolean shouldEnterAfterDeath(ServerPlayer player) {
		if (!isFinalLife() || !ENABLED.get()) return false;
		if (getLevel() == null) return false;
		if (!livesManager.canChangeLivesNoExclusions(player)) return false;
		IPlayer pl = (IPlayer) player;
		if (pl.ls$isWatcher()) return false;
		if (!pl.ls$hasAssignedLives() || !pl.ls$isAlive()) return false;
		return true;
	}

	public static boolean hasInBetweenInstance(ServerPlayer player) {
		return getInstance(player) != null;
	}

	@Nullable
	public static InBetweenInstance getInstance(ServerPlayer player) {
		// Summoned players are in the same instance as their sumoners
		if (player == null) return null;
		return instances.get(SummonAbility.getUUIDOrSummonerUUID(player.getUUID()));
	}

	public static List<ServerPlayer> withSoulmate(ServerPlayer player) {
		ServerPlayer soulmate = SummonAbility.getSoulmate(player.getUUID());
		return isInInBetween(soulmate) ? List.of(player, soulmate) : List.of(player);
	}

	private static void exitSoulmateFromInBetween(UUID uuid) {
		ServerPlayer soulmate = SummonAbility.getSoulmate(uuid);
		if (soulmate == null) return;
		if (soulmate.isAlive() && isInInBetween(soulmate)) {
			exitInBetween(soulmate,null);
		}
	}

	private static void forceRespawnPlayer(ServerPlayer player) {
		if (player == null || player.isAlive()) return;
		player.connection.handleClientCommand(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
	}

	public static void onPlayerRespawn(ServerPlayer player) {
		boolean prepared = preparedRespawns.remove(player.getUUID());
		if (hasInBetweenInstance(player) && isInInBetween(player)) {
			if (prepared) {
				onEnteredInBetween(player, getInstance(player));
			}
			return;
		}
		// Fallback, in case the instant respawn failed
		if (shouldEnterAfterDeath(player)) {
			enterInBetween(player);
		}
	}

	public static void onPlayerJoin(ServerPlayer originalPlayer) {
		PlayerReference ref = PlayerReference.of(originalPlayer);
		TaskScheduler.scheduleTask(1, () -> {
			ServerPlayer player = ref.get();
			if (player == null || !isInInBetween(player) || instances.containsKey(player.getUUID())) return;
			if (InBetweenFinalDeath.hasFinalDied(player)) {
				InBetweenFinalDeath.exit(player);
			}
			else if (!isFinalLife() || !ENABLED.get() || player.isSpectator() || !enterInBetween(player)) {
				exitInBetween(player, null);
			}
		});
	}

	public static void onPlayerDeath(ServerPlayer player) {
		discardInstance(player);
		savedChoices.remove(player.getUUID());
		InBetweenTriviaManager.clearDone(player.getUUID());
	}

	public static void onPlayerDisconnect(ServerPlayer player) {
		discardInstance(player);
	}

	public static EventResult onPrePlayerDamage(ServerPlayer player, DamageSource source) {
		if (!isInInBetween(player)) return EventResult.PASS;
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return EventResult.PASS;
		return EventResult.DENY;
	}

	public static void tick() {
		for (Map.Entry<UUID, InBetweenInstance> entry : new ArrayList<>(instances.entrySet())) {
			UUID uuid = entry.getKey();
			InBetweenInstance instance = entry.getValue();
			ServerPlayer player = PlayerUtils.getPlayer(uuid);
			if (player == null || !isInInBetween(player)) {
				if (player != null) savedChoices.remove(uuid);
				discardInstance(uuid);
				continue;
			}
			instance.tick(player);
		}
	}

	public static void onServerStopping() {
		instances.values().forEach(InBetweenInstance::destroy);
		instances.clear();
		preparedRespawns.clear();
	}

	public static void exitInBetweenAllPlayers() {
		for (UUID uuid : new ArrayList<>(instances.keySet())) {
			ServerPlayer player = PlayerUtils.getPlayer(uuid);
			if (player != null) {
				exitInBetween(player, null);
			}
			else {
				InBetweenInstance instance = instances.remove(uuid);
				if (instance != null) instance.destroy();
			}
		}
		savedChoices.clear();
	}

	@Nullable
	public static InBetweenInstance prepareInBetweenInstance(ServerPlayer deadPlayer) {
		if (!shouldEnterAfterDeath(deadPlayer) && !InBetweenFinalDeath.hasFinalDied(deadPlayer)) return null;
		discardInstance(deadPlayer); // In case there already was one
		if (SummonAbility.isSummoned(deadPlayer.getUUID())) {
			// No waiting for them to click respawn.
			forceRespawnPlayer(PlayerUtils.getPlayer(SummonAbility.getUUIDOrSummonerUUID(deadPlayer.getUUID())));
		}
		InBetweenInstance instance = createInstance(deadPlayer);
		if (instance == null) return null;
		preparedRespawns.add(deadPlayer.getUUID());
		if (!InBetweenFinalDeath.hasFinalDied(deadPlayer)) startEnterTransition(deadPlayer);
		return instance;
	}

	@Nullable
	private static InBetweenInstance createInstance(ServerPlayer player) {
		if (SummonAbility.isSummoned(player.getUUID())) {
			return getInstance(player);
		}
		ServerLevel level = getLevel();
		if (level == null) {
			LifeSeries.LOGGER.error("[In-Between] Dimension not found.");
			return null;
		}
		removeWorldBorder(level);

		discardInstance(player); // Remove any old instances

		boolean finalDeath = InBetweenFinalDeath.hasFinalDied(player);
		int deathNumber = finalDeath ? InBetweenInstance.FINAL_DEATH : getDeaths(player);
		InBetweenInstance instance = InBetweenInstance.create(getFirstFreeSlot(), player, level, deathNumber, finalDeath ? List.of() : getChoices(player, deathNumber));
		if (instance == null) {
			LifeSeries.LOGGER.error("[In-Between] Structure files not found.");
			return null;
		}
		instance.inBetweenBuilder.build();
		instances.put(player.getUUID(), instance);
		return instance;
	}

	private static void removeWorldBorder(ServerLevel level) {
		WorldBorder border = level.getWorldBorder();
		if (border.getCenterX() != 0 || border.getCenterZ() != 0) border.setCenter(0, 0);
		if (border.getSize() < WorldBorder.MAX_SIZE || border.getLerpTarget() < WorldBorder.MAX_SIZE) border.setSize(WorldBorder.MAX_SIZE);
	}

	private static List<InBetweenChoice> getChoices(ServerPlayer player, int deathNumber) {
		// Get saved choices or create new ones
		SavedChoices saved = savedChoices.get(player.getUUID());
		if (saved != null && saved.deathNumber() == deathNumber) return saved.choices();
		List<InBetweenChoice> choices = InBetweenChoices.getPossibleChoices(player, deathNumber);
		savedChoices.put(player.getUUID(), new SavedChoices(deathNumber, choices));
		return choices;
	}

	public static boolean enterInBetween(ServerPlayer player) {
		InBetweenInstance instance = createInstance(player);
		if (instance == null) return false;

		player.resetFallDistance();
		player.setDeltaMovement(Vec3.ZERO);
		startEnterTransition(player);
		LevelUtils.teleport(player, instance.level, instance.getSpawnPos(), instance.getSpawnYaw(), 0);
		onEnteredInBetween(player, instance);
		return true;
	}

	private static void onEnteredInBetween(ServerPlayer player, InBetweenInstance instance) {
		sendPathYaw(player, instance);
		if (instance.isFinalDeath()) {
			InBetweenFinalDeath.onEntered(player);
			return;
		}
		if (player.gameMode.getGameModeForPlayer() == GameType.SURVIVAL) {
			player.setGameMode(GameType.ADVENTURE);
		}
		instance.windowManager.sendWindowsToClient(player);
		instance.soundManager.sendToClient(player);
		instance.choiceManager.sendLabelsToClient(player);
		InBetweenFileSync.updatePlayer(player);
		playDimensionTransition(player, ModifiableSound.FINALLIFE_INBETWEEN_ENTER);

		ServerPlayer soulmate = SummonAbility.getSoulmate(player.getUUID());
		if (soulmate == null || isInInBetween(soulmate) || soulmate.isSpectator()) return;
		if (soulmate.isAlive()) {
			enterInBetween(soulmate);
		}
		else {
			PlayerReference ref = PlayerReference.of(soulmate);
			TaskScheduler.scheduleTask(1, () -> forceRespawnPlayer(ref.get()));
		}
	}

	// Received from the client once the in-between is visible after loading
	public static void onClientLoaded(ServerPlayer player) {
		InBetweenInstance instance = instances.get(player.getUUID());
		if (instance != null && instance.loadedTicks < 0 && isInInBetween(player)) instance.loadedTicks = 0;
	}

	// Info on which way the fog should drift client-side.
	private static void sendPathYaw(ServerPlayer player, InBetweenInstance instance) {
		List<Vec3> path = instance.inBetweenBuilder.pathPoints;
		double yaw = instance.getSpawnYaw();
		if (path.size() >= 2) {
			Vec3 direction = path.get(path.size() - 1).subtract(path.get(0));
			if (direction.horizontalDistanceSqr() > 1.0E-6) yaw = Math.toDegrees(Math.atan2(-direction.x, direction.z));
		}
		SimplePackets.IN_BETWEEN_PATH_YAW.sendToClient(yaw, player);
	}

	public static void exitInBetween(ServerPlayer player, @Nullable InBetweenChoice choice) {
		if (player == null) return;
		UUID uuid = player.getUUID();
		savedChoices.remove(uuid);
		InBetweenTriviaManager.clearDone(uuid);
		InBetweenInstance instance = instances.remove(uuid);
		if (choice != null) {
			AbilityManager.onChosen(player, choice);
		}
		List<ItemStack> droppedItems = new ArrayList<>();
		if (instance != null) {
			droppedItems.addAll(instance.collectDroppedItems());
			instance.destroy();
		}
		InBetweenWindowManager.sendClientClearWindows(player);
		InBetweenSounds.sendClientClearSounds(player);
		InBetweenChoiceManager.sendClientClearLabels(player);
		SimplePackets.IN_BETWEEN_CREDITS.sendToClient(List.of(), player);

		restoreGameMode(player);
		startTransition(player);
		teleportToRespawnPoint(player);
		InBetweenFileSync.updatePlayer(player);

		for (ItemStack stack : droppedItems) {
			if (!player.getInventory().add(stack) && !stack.isEmpty()) {
				ItemEntity item = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack);
				item.setNoPickUpDelay();
				player.level().addFreshEntity(item);
			}
		}
		playDimensionTransition(player);
		exitSoulmateFromInBetween(uuid);
	}

	public static void discardInstance(ServerPlayer player) {
		if (instances.containsKey(player.getUUID())) {
			InBetweenWindowManager.sendClientClearWindows(player);
			InBetweenSounds.sendClientClearSounds(player);
			InBetweenChoiceManager.sendClientClearLabels(player);
			SimplePackets.IN_BETWEEN_CREDITS.sendToClient(List.of(), player);
		}
		discardInstance(player.getUUID());
	}

	public static void discardInstance(UUID uuid) {
		preparedRespawns.remove(uuid);
		InBetweenInstance instance = instances.remove(uuid);
		if (instance != null) {
			instance.destroy();
			exitSoulmateFromInBetween(uuid);
		}
		InBetweenTriviaManager.onInstanceDiscarded(uuid);
	}

	private static void restoreGameMode(ServerPlayer player) {
		if (player.gameMode.getGameModeForPlayer() != GameType.ADVENTURE) return;
		player.setGameMode(GameType.SURVIVAL);
	}

	private static void teleportToRespawnPoint(ServerPlayer player) {
		if (server == null) return;
		player.resetFallDistance();
		player.setDeltaMovement(Vec3.ZERO);

		//? if <= 1.20.5 {
		/*ServerLevel respawnLevel = server.getLevel(player.getRespawnDimension());
		BlockPos respawnPos = player.getRespawnPosition();
		if (respawnLevel != null && respawnPos != null && respawnLevel.dimension() != DIMENSION) {
			Optional<Vec3> pos = Player.findRespawnPositionAndUseSpawnBlock(respawnLevel, respawnPos, player.getRespawnAngle(), player.isRespawnForced(), true);
			if (pos.isPresent()) {
				LevelUtils.teleport(player, respawnLevel, pos.get(), player.getRespawnAngle(), 0);
				return;
			}
		}
		ServerLevel overworld = server.overworld();
		LevelUtils.teleport(player, overworld, Vec3.atBottomCenterOf(overworld.getSharedSpawnPos()), overworld.getSharedSpawnAngle(), 0);
		*///?} else if <= 1.21 {
		/*DimensionTransition transition = player.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING);
		player.changeDimension(transition);
		*///?} else {
		TeleportTransition transition = player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING);
		player.teleport(transition);
		//?}
	}

	public static void playDimensionTransition(ServerPlayer player) {
		playDimensionTransition(player, ModifiableSound.FINALLIFE_INBETWEEN_EXIT);
	}

	public static void playDimensionTransition(ServerPlayer player, ModifiableSound sound) {
		if (LifeSeriesNetworkHandlerServer.wasHandshakeSuccessful(player)) {
			SimplePackets.IN_BETWEEN_TRANSITION.sendToClient("sound:" + sound.getCurrentSoundId(), player);
			return;
		}
		PlayerReference ref = PlayerReference.of(player);
		TaskScheduler.scheduleTask(1, () -> {
			ServerPlayer target = ref.get();
			if (target != null) sound.play(target);
		});
	}

	public static void startTransition(ServerPlayer player) {
		SimplePackets.IN_BETWEEN_TRANSITION.sendToClient("fade_in", player);
	}

	public static void startEnterTransition(ServerPlayer player) {
		SimplePackets.IN_BETWEEN_TRANSITION.sendToClient("fade_in_black", player);
	}

	private static int getFirstFreeSlot() {
		Set<Integer> used = new HashSet<>();
		for (InBetweenInstance instance : instances.values()) {
			used.add(instance.inBetweenSlot);
		}
		int slot = 0;
		while (used.contains(slot)) {
			slot++;
		}
		return slot;
	}

	public static int getDeaths(ServerPlayer player) {
		if (currentSeason instanceof FinalLife finalLife) {
			return finalLife.getDeaths(player);
		}
		return 0;
	}

	public static void setDeaths(ServerPlayer player, int deaths) {
		if (currentSeason instanceof FinalLife finalLife) {
			finalLife.setDeaths(player, deaths);
		}
	}

	public static ParticleOptions getAmbientParticles(InBetweenInstance inBetween) {
		if (inBetween.triviaTicks >= InBetweenTriviaManager.LIGHTS_ON) { // Once the trivia intro starts
			return ParticleRegistry.IN_BETWEEN_BACKGROUND_TRIVIA;
		}
		return ParticleRegistry.IN_BETWEEN_BACKGROUND;
	}

	public static boolean shouldIsolateChat(Player receiver) {
		if (!isFinalLife() || !ISOLATE_CHAT.get() || receiver == null) return false;
		return isInInBetween(receiver);
	}

	public static void onChoiceEntered(ServerPlayer player) {
		SimplePackets.IN_BETWEEN_TRANSITION.sendToClient("swallow", withSoulmate(player));
		ModifiableSound.FINALLIFE_DIMENSION_LEAVE.play(withSoulmate(player), 0.25f, 1);
	}

	public static void onChoiceLeft(ServerPlayer player) {
		SimplePackets.IN_BETWEEN_TRANSITION.sendToClient("unswallow", withSoulmate(player));
		withSoulmate(player).forEach(ModifiableSound.FINALLIFE_DIMENSION_LEAVE::stop);
		ModifiableSound.FINALLIFE_DIMENSION_LEAVE_CANCEL.play(withSoulmate(player));
	}
}
