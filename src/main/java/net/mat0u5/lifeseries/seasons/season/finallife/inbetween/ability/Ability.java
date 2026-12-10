package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability;

import com.google.gson.JsonObject;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.utils.other.IntegerRange;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

import java.util.UUID;

public abstract class Ability {
	public static final int TRIGGER_KEYBIND_SLOTS = 5;
	private UUID playerUUID;
	private final Abilities ability;
	private int heartsChange;
	private boolean forced; // Given by default, e.g. boogeyman
	private int triggerSlot = -1; // Stored so that it does not change

	public Ability(Abilities ability) {
		this.ability = ability;
	}

	public int getHeartsChange() {
		return forced ? 0 : this.heartsChange;
	}

	public boolean isForced() {
		return forced;
	}

	public Ability setForced() {
		this.forced = true;
		return this;
	}

	public int getTriggerSlot() {
		return triggerSlot;
	}

	public void setTriggerSlot(int triggerSlot) {
		this.triggerSlot = triggerSlot;
	}

	public boolean hasKeyTrigger() {
		return false;
	}

	// Triggered via packet sent from client
	public void trigger(ServerPlayer player) {
	}

	public void reloadHeartsChange() {
		this.heartsChange = this.ability.getHearts();
	}

	public void bindPlayer(ServerPlayer player) {
		bindPlayer(player.getUUID());
	}

	public void bindPlayer(UUID playerUUID) {
		this.playerUUID = playerUUID;
	}

	public void saveExtraData(JsonObject json) {
	}

	public void loadExtraData(JsonObject json) {
	}

	public UUID getPlayerUUID() {
		return playerUUID;
	}

	public ServerPlayer getPlayer() {
		return PlayerUtils.getPlayer(playerUUID);
	}

	public Abilities ability() {
		return this.ability;
	}

	public void onStart() {
	}

	public void onEnd() {
	}

	public void tick() {
	}

	public float modifyDamage(DamageSource source, float amount) {
		return amount;
	}

	public boolean preventDamage(DamageSource source, float amount) {
		return false;
	}

	public boolean preventHealthLoss(DamageSource source, float newHealth) {
		return false;
	}

	public void onDamaged(DamageSource source, float amount) {
	}

	public void onAttack(Entity target) {
	}

	public enum AbilityType {
		GREEN(ChatFormatting.GREEN),
		YELLOW(ChatFormatting.YELLOW),
		RED(ChatFormatting.RED);

		private final ChatFormatting color;

		AbilityType(ChatFormatting color) {
			this.color = color;
		}

		public ChatFormatting color() {
			return color;
		}

		public IntegerRange deathsRange() {
			FinalLifeConfig config = FinalLifeConfig.get();
			return switch (this) {
				case GREEN -> config.ABILITY_GREEN_DEATHS.get();
				case YELLOW -> config.ABILITY_YELLOW_DEATHS.get();
				case RED -> config.ABILITY_RED_DEATHS.get();
			};
		}

		public int targetCount() {
			FinalLifeConfig config = FinalLifeConfig.get();
			return switch (this) {
				case GREEN -> config.ABILITY_GREEN_TARGET.get();
				case YELLOW -> config.ABILITY_YELLOW_TARGET.get();
				case RED -> config.ABILITY_RED_TARGET.get();
			};
		}
	}
}
