package net.mat0u5.lifeseries.seasons.season.finallife;

import net.mat0u5.lifeseries.config.SeasonConfig;
import net.mat0u5.lifeseries.entity.snail.SnailProtectEntity;
import net.mat0u5.lifeseries.entity.triviabot.server.trivia.TriviaHandler;
import net.mat0u5.lifeseries.seasons.season.Season;
import net.mat0u5.lifeseries.seasons.season.Seasons;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeaponManager;
import net.mat0u5.lifeseries.seasons.season.finallife.boogeyman.FinalLifeBoogeymanManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons.ThrownWeapon;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenFinalDeath;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SummonAbility;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.trivia.InBetweenTriviaHandler;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.trivia.InBetweenTriviaManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.window.InBetweenFileSync;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.snails.PreBuiltSnailSkins;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.snails.Snails;
import net.mat0u5.lifeseries.seasons.util.LivesManager;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.OtherUtils;
import net.mat0u5.matlib.events.EventResult;
import net.mat0u5.matlib.utils.player.ScoreboardUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class FinalLife extends Season {
	public static final String DEATHS_SCOREBOARD = "FinalLifeDeaths";
	public FinalLifeBoogeymanManager finalLifeBoogeymanManager = new FinalLifeBoogeymanManager();
	public FinalDeathManager finalDeathManager = new FinalDeathManager();

	@Override
	public Seasons getSeason() {
		return Seasons.FINAL_LIFE;
	}

	@Override
	public SeasonConfig createConfig() {
		return new FinalLifeConfig();
	}

	@Override
	public void onConfigFilesReset() {
		InBetweenTriviaManager.reloadQuestionConfigs();
	}

	@Override
	public LivesManager createLivesManager() {
		return new FinalLifeLivesManager();
	}

	@Override
	public void initialize() {
		super.initialize();
		InBetweenTriviaHandler.initializeItemSpawners();
		InBetweenTriviaManager.initialize();
		AbilityManager.loadStoredAbilities();
		Snails.loadConfig();
		Snails.loadSnailNames();
	}

	@Override
	public void reload() {
		super.reload();
		finalLifeBoogeymanManager.onReload();
		if (InBetweenManager.ENABLED.get()) InBetweenFileSync.onReload();
		TriviaHandler.guiType = FinalLifeConfig.get().TRIVIA_GUI_TYPE.get();
		AbilityManager.onReload();
		Snails.loadConfig();
		Snails.loadSnailNames();
	}

	@Override
	public String getTeamForPlayer(ServerPlayer player) {
		if (finalLifeBoogeymanManager.isBoogeyman(player)) {
			return finalLifeBoogeymanManager.getTeamForPlayer(player);
		}
		return super.getTeamForPlayer(player);
	}

	@Override
	public void createTeams() {
		super.createTeams();
		finalLifeBoogeymanManager.deleteUnusedBoogeymanTeams();
	}

	@Override
	public void playerChangedTeam(ServerPlayer player) {
		super.playerChangedTeam(player);
		finalLifeBoogeymanManager.deleteUnusedBoogeymanTeams();
	}

	@Override
	public void createScoreboards() {
		super.createScoreboards();
		finalLifeBoogeymanManager.createScoreboardsIfNecessary();
		PreBuiltSnailSkins.initialize();
		ScoreboardUtils.createObjective(DEATHS_SCOREBOARD, DEATHS_SCOREBOARD, ObjectiveCriteria.DEATH_COUNT);
		ScoreboardUtils.createObjective(InBetweenTriviaManager.LAST_TRIVIA_VISIT_SCOREBOARD);
	}

	@Override
	public void onPlayerJoin(ServerPlayer player) {
		boolean hadAssignedLives = ((IPlayer)player).ls$hasAssignedLives() && !((IPlayer)player).ls$isWatcher();
		finalLifeBoogeymanManager.onPlayerJoin(player);
		super.onPlayerJoin(player);
		if (InBetweenManager.ENABLED.get()) InBetweenFileSync.checkPlayerMemories(player);
		if (!hadAssignedLives) { // First join
			InBetweenManager.startTransition(player);
			InBetweenManager.playDimensionTransition(player);
		}
		AbilityManager.onPlayerJoin(player);
		PreBuiltSnailSkins.onPlayerJoin(player);
	}

	@Override
	public boolean sessionStart() {
		super.sessionStart();
		InBetweenTriviaManager.killAllBots();
		AbilityManager.onSessionStart();
		finalLifeBoogeymanManager.onSessionStart();
		return true;
	}

	@Override
	public void sessionEnd() {
		finalLifeBoogeymanManager.onSessionEnd();
		super.sessionEnd();
		InBetweenTriviaManager.killAllBots();
	}

	@Override
	public void onPlayerDisconnect(ServerPlayer player) {
		finalLifeBoogeymanManager.onPlayerDisconnect(player);
		super.onPlayerDisconnect(player);
		ThrownWeapon.returnWeapons(player);
		InBetweenManager.onPlayerDisconnect(player);
		InBetweenFileSync.onPlayerDisconnect(player);
		AbilityManager.onPlayerDisconnect(player);
	}

	@Override
	public void preSubIn(ServerPlayer player) {
		super.preSubIn(player);
		AbilityManager.preSubIn(player);
	}

	@Override
	public void postSubIn(ServerPlayer player) {
		super.postSubIn(player);
		AbilityManager.postSubIn(player);
	}

	@Override
	public void switchOutOfSeason(Seasons changedTo) {
		super.switchOutOfSeason(changedTo);
		ScoreboardUtils.removeObjective(DEATHS_SCOREBOARD);
		ScoreboardUtils.removeObjective(InBetweenTriviaManager.LAST_TRIVIA_VISIT_SCOREBOARD);
		createScoreboards();
		ThrownWeapon.returnAllWeapons();
		ThrownWeaponManager.removeAllThrowableWeaponNBTs();
		InBetweenManager.exitInBetweenAllPlayers();
		InBetweenFileSync.switchOutOfSeason();
		InBetweenTriviaManager.killAllBots();
		finalLifeBoogeymanManager.switchOutOfSeason();
		finalDeathManager.stop();
	}

	@Override
	public void tick(MinecraftServer server) {
		super.tick(server);
		finalLifeBoogeymanManager.tick();
		ThrownWeaponManager.onTick();
		InBetweenManager.tick();
		InBetweenFileSync.tick();
		AbilityManager.tick();
		finalDeathManager.tick();
	}

	@Override
	public void onPlayerRespawn(ServerPlayer player) {
		if (!InBetweenManager.isInInBetween(player)) {
			super.onPlayerRespawn(player);
		}
		InBetweenManager.onPlayerRespawn(player);
	}

	@Override
	public void onPlayerDeath(ServerPlayer player, DamageSource source) {
		SummonAbility.onPlayerDeath(player);
		InBetweenManager.onPlayerDeath(player);
		boolean wasAlive = ((IPlayer) player).ls$isAlive();
		super.onPlayerDeath(player, source);
		if (wasAlive && ((IPlayer) player).ls$isDead()) {
			InBetweenFinalDeath.onFinalDeath(player);
			if (AbilityManager.hasAbility(player, Abilities.SNAIL_PROTECT)) {
				SnailProtectEntity.startTrackingBed(player);
			}
		}
		finalDeathManager.onPlayerDeath(player, wasAlive);
	}

	@Override
	public void onPlayerDamage(ServerPlayer player, DamageSource source, float amount) {
		super.onPlayerDamage(player, source, amount);
		AbilityManager.onPlayerDamage(player, source, amount);
	}

	@Override
	public void onAttackEntity(ServerPlayer player, Level level, Entity entity) {
		super.onAttackEntity(player, level, entity);
		AbilityManager.onAttackEntity(player, entity);
	}

	@Override
	public EventResult onPrePlayerDamage(ServerPlayer player, DamageSource source, float amount) {
		EventResult res = InBetweenManager.onPrePlayerDamage(player, source);
		if (!res.isPass()) return res;
		if (SummonAbility.isBeingSummoned(player) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return EventResult.DENY; //Disable damaging players that are being summoned
		if (AbilityManager.preventDamage(player, source, amount)) return EventResult.DENY;
		return super.onPrePlayerDamage(player, source, amount);
	}

	@Override
	public EventResult onPlayerPreDeath(ServerPlayer player, DamageSource source) {
		EventResult res = super.onPlayerPreDeath(player, source);
		if (res.isPass()) {
			return finalLifeBoogeymanManager.onPlayerPreDeath(player, source);
		}
		return res;
	}

	@Override
	public boolean isAllowedToAttack(ServerPlayer attacker, ServerPlayer victim, boolean allowSelfDefense) {
		if (finalLifeBoogeymanManager.isBoogeyman(attacker)) {
			return true;
		}
		return super.isAllowedToAttack(attacker, victim, allowSelfDefense);
	}

	@Override
	public boolean shouldHideEquipment(ServerPlayer player, EquipmentSlot slot, ItemStack stack) {
		if (stack != null && !stack.isEmpty()) {
			if (finalLifeBoogeymanManager.isBoogeyman(player) && OtherUtils.isArmorSlot(slot) && FinalLifeBoogeymanManager.BOOGEYMAN_HIDE_ARMOR.get()) {
				return true;
			}
		}
		return super.shouldHideEquipment(player, slot, stack);
	}

	public int getDeaths(ServerPlayer player) {
		Integer deathsNum = ScoreboardUtils.getScore(player, DEATHS_SCOREBOARD);
		if (deathsNum == null) {
			setDeaths(player, 0);
			return 0;
		}
		return deathsNum;
	}

	public void setDeaths(ServerPlayer player, int deaths) {
		ScoreboardUtils.setScore(player, DEATHS_SCOREBOARD, deaths);
	}
}
