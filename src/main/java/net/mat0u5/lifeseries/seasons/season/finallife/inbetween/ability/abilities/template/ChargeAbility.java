package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.EffectRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;

import java.util.List;
import java.util.function.Supplier;

public abstract class ChargeAbility extends Ability {
	public static final int MAX_CHARGES = 3;

	//Uses 6 saturation if available, else only 3 hunger
	private static final float SATURATION_COST = 6;
	private static final float HUNGER_COST = 3;

	public static final int MIN_FOOD_LEVEL = 7;

	private final Supplier<Integer> rechargeDuration; // Ticks to full refill
	private final int maxCharges;
	private int currentCharges;
	protected int rechargeTicks;
	private boolean wasInUse;

	public ChargeAbility(Abilities ability, Supplier<Integer> rechargeDuration) {
		this(ability, rechargeDuration, MAX_CHARGES);
	}

	public ChargeAbility(Abilities ability, Supplier<Integer> rechargeDuration, int maxCharges) {
		super(ability);
		this.rechargeDuration = rechargeDuration;
		this.maxCharges = maxCharges;
		this.currentCharges = maxCharges;
	}

	// Charges dont refill when in use
	protected boolean isInUse() {
		return false;
	}

	@Override
	public void onStart() {
		super.onStart();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		sendChargesPacket(player);
	}

	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		boolean inUse = isInUse();
		if (inUse != wasInUse) {
			wasInUse = inUse;
			if (inUse) rechargeTicks = 0;
			if (player != null) sendChargesPacket(player);
		}
		if (currentCharges >= maxCharges || inUse) return;
		rechargeTicks++;
		if (rechargeTicks < rechargeDuration.get()) return;
		// Charges finished
		currentCharges = maxCharges;
		rechargeTicks = 0;
		if (player != null) {
			sendChargesPacket(player);
		}
	}

	public boolean isOnCooldown() {
		return currentCharges <= 0;
	}

	protected boolean canUseCharge(ServerPlayer player) {
		if (currentCharges <= 0 || InBetweenManager.isInInBetween(player) || !player.isAlive() || player.isSpectator() || (blockedByStickyFeet() && EffectRegistry.hasStickyFeet(player))) {
			sendChargesPacket(player);
			return false;
		}
		if (usesFood(ability()) && !hasEnoughFood(player)) {
			ModifiableSound.FINALLIFE_ABILITY_NO_FOOD.play(player);
			sendChargesPacket(player);
			return false;
		}
		return true;
	}

	protected boolean useCharge(ServerPlayer player) {
		if (!canUseCharge(player)) return false;
		currentCharges--;
		rechargeTicks = 0;
		if (usesFood(ability())) useFood(player);
		sendChargesPacket(player);
		return true;
	}

	protected boolean blockedByStickyFeet() {
		return true;
	}

	public static boolean usesFood(Abilities ability) {
		return ability == Abilities.AIR_JUMP || ability == Abilities.DASH;
	}

	public static boolean hasEnoughFood(Player player) {
		return player.getFoodData().getFoodLevel() >= MIN_FOOD_LEVEL || player.getAbilities().mayfly; // mimics being able to sprint
	}

	private static void useFood(ServerPlayer player) {
		if (player.getAbilities().invulnerable) return;
		FoodData food = player.getFoodData();
		float saturation = food.getSaturationLevel();
		float usedSaturation = Math.min(saturation, SATURATION_COST);
		int usedHunger = Mth.ceil((SATURATION_COST - usedSaturation) * HUNGER_COST / SATURATION_COST);
		food.setFoodLevel(Math.max(food.getFoodLevel() - usedHunger, 0));
		food.setSaturation(Math.min(saturation - usedSaturation, food.getFoodLevel()));
	}

	public static void takeHunger(ServerPlayer player, int hunger) {
		if (hunger <= 0 || player.getAbilities().invulnerable) return;
		FoodData food = player.getFoodData();
		food.setFoodLevel(Math.max(food.getFoodLevel() - hunger, 0));
		food.setSaturation(Math.min(food.getSaturationLevel(), food.getFoodLevel()));
	}

	protected static void playSound(ServerPlayer player, ModifiableSound sound) {
		sound.playFromWorld(player.level(), player.getX(), player.getY(), player.getZ(), SoundSource.PLAYERS, 1, 1);
	}

	protected static void playSound(ServerPlayer player, ModifiableSound sound, float volume, float pitch) {
		sound.playFromWorld(player.level(), player.getX(), player.getY(), player.getZ(), SoundSource.PLAYERS, volume, pitch);
	}

	public void sendChargesPacket(ServerPlayer player) {
		SimplePackets.ABILITY_CHARGES.sendToClient(List.of(ability().name(), String.valueOf(currentCharges), String.valueOf(rechargeTicks), String.valueOf(rechargeDuration.get()), String.valueOf(isInUse()), String.valueOf(maxCharges)), player);
	}
}
