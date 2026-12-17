package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.weapons;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLife;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.ThrowSwordsAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.utils.world.ItemStackUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static net.mat0u5.lifeseries.LifeSeries.currentSeason;

//? if <= 1.20.3 {
/*import net.minecraft.world.entity.MobType;
*///?}
//? if <= 1.21.4
//import net.minecraft.world.item.ShieldItem;
//? if >= 1.21.2 {
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Consumable;
//?}
//? if >= 1.21.5 {
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.Weapon;
//?}
//? if >= 1.21.2 && <= 26.3 {
/*import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
*///?}

public class ThrownWeaponManager {
	public static final String THROWABLE_WEAPON_NBT = "ThrowableWeapon";
	public static final int CONSUME_DURATION = 100000;
	public static final float THROW_SPEED = 1.0F;
	public static final double SOUND_RANGE = 32;

	public static final ConfigRef<Double> SWORD_RANGE = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_THROW_SWORDS_THROW_RANGE);
	public static final ConfigRef<Double> SWORD_CHARGE_TIME = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_THROW_SWORDS_THROW_CHARGE_TIME);
	public static final ConfigRef<Integer> SWORD_COOLDOWN = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_THROW_SWORDS_COOLDOWN_TICKS);
	public static final ConfigRef<Double> AXE_RANGE = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_THROW_AXES_THROW_RANGE);
	public static final ConfigRef<Double> AXE_CHARGE_TIME = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_THROW_AXES_THROW_CHARGE_TIME);
	public static final ConfigRef<Integer> AXE_COOLDOWN = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_THROW_AXES_COOLDOWN_TICKS);

	public static boolean isWeapon(ItemStack stack) {
		return stack != null && !stack.isEmpty() && (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES));
	}

	public static boolean isAxe(ItemStack stack) {
		return stack != null && !stack.isEmpty() && stack.is(ItemTags.AXES);
	}

	public static boolean isThrowableWeapon(ItemStack stack) {
		return isWeapon(stack) && ItemStackUtils.hasCustomComponentEntry(stack, THROWABLE_WEAPON_NBT);
	}

	public static boolean isShield(ItemStack stack) {
		//? if <= 1.21.4 {
		/*return stack.getItem() instanceof ShieldItem;
		*///?} else {
		return stack.has(DataComponents.BLOCKS_ATTACKS);
		//?}
	}

	public static int getSelectedSlot(Player player) {
		//? if <= 1.21.4 {
		/*return player.getInventory().selected;
		*///?} else {
		return player.getInventory().getSelectedSlot();
		//?}
	}

	private static InteractionHand getOtherHand(InteractionHand hand) {
		return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
	}

	private static boolean canCharge(ItemStack stack) {
		return isThrowableWeapon(stack) && getSyncedChargeTicks(stack) != -1;
	}

	@Nullable
	public static InteractionHand getChargingHand(LivingEntity entity) {
		if (!entity.isUsingItem()) return null;
		InteractionHand usedHand = entity.getUsedItemHand();
		if (canCharge(entity.getItemInHand(usedHand))) return usedHand;
		InteractionHand otherHand = getOtherHand(usedHand);
		if (isShield(entity.getItemInHand(usedHand)) && canCharge(entity.getItemInHand(otherHand))) return otherHand;
		return null;
	}

	public static boolean hasShieldInOtherHand(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(getOtherHand(hand));
		//? if <= 1.21 {
		/*return isShield(stack) && !player.getCooldowns().isOnCooldown(stack.getItem());
		*///?} else {
		return isShield(stack) && !player.getCooldowns().isOnCooldown(stack);
		//?}
	}

	public static boolean areWeaponsActive() {
		return !LifeSeries.modDisabled() && currentSeason instanceof FinalLife;
	}

	private static boolean hasThrowAbility(ServerPlayer player, ItemStack stack) {
		if (!isWeapon(stack)) return false;
		return getThrowAbility(player, stack) != null;
	}

	@Nullable
	private static ThrowSwordsAbility getThrowAbility(ServerPlayer player, ItemStack stack) {
		return AbilityManager.getAbility(player, isAxe(stack) ? Abilities.THROW_AXES : Abilities.THROW_SWORDS) instanceof ThrowSwordsAbility ability ? ability : null;
	}

	private static boolean isOnCooldown(ServerPlayer player, ItemStack stack) {
		ThrowSwordsAbility ability = getThrowAbility(player, stack);
		return ability != null && ability.isOnCooldown();
	}

	public static int getCooldownTicks(Abilities ability) {
		return ability == Abilities.THROW_AXES ? AXE_COOLDOWN.get() : SWORD_COOLDOWN.get();
	}

	public static void startCooldown(ServerPlayer player, ItemStack stack) {
		ThrowSwordsAbility ability = getThrowAbility(player, stack);
		if (ability == null) return;
		ability.startCooldown(player);
		addThrowableWeaponNBT(player, stack);
	}

	public static boolean canThrowWeapon(ServerPlayer player, ItemStack stack) {
		if (player == null || !areWeaponsActive()) return false;
		return hasThrowAbility(player, stack) && !player.isSpectator();
	}

	public static boolean isBlacklistedFor(ServerPlayer player, ItemStack stack) {
		if (player == null || !isThrowableWeapon(stack) || !areWeaponsActive()) return false;
		return !hasThrowAbility(player, stack);
	}

	private static final class WeaponCharge {
		private final ItemStack stack;
		private final InteractionHand hand;
		private int ticks;
		private int ticksSinceReleased;

		private WeaponCharge(ItemStack stack, InteractionHand hand) {
			this.stack = stack;
			this.hand = hand;
		}
	}

	private static final Map<UUID, WeaponCharge> currentCharges = new HashMap<>();

	private static void tickCharge(ServerPlayer player) {
		WeaponCharge charge = currentCharges.get(player.getUUID());
		InteractionHand hand = getChargingHand(player);
		if (hand == null) {
			if (charge != null && ++charge.ticksSinceReleased > 3) currentCharges.remove(player.getUUID());
			return;
		}
		ItemStack stack = player.getItemInHand(hand);
		if (charge != null && charge.stack == stack && charge.hand == hand && charge.ticksSinceReleased == 0) {
			charge.ticks++;
			return;
		}
		currentCharges.put(player.getUUID(), new WeaponCharge(stack, hand));
		ModifiableSound.FINALLIFE_ABILITY_THROWABLE_WEAPON_CHARGING.playWithSource(getNearbyPlayers(player.level(), player.position(), SOUND_RANGE), player, SoundSource.PLAYERS, 1.0F, 1.0F);
	}

	// Triggered via packet sent from client
	public static void onThrowPacket(ServerPlayer player) {
		WeaponCharge charge = currentCharges.get(player.getUUID());
		if (charge == null || player.getItemInHand(charge.hand) != charge.stack) return;
		if (!player.isAlive() || !canThrowWeapon(player, charge.stack) || isOnCooldown(player, charge.stack)) return;
		if (charge.ticks < getChargeTicks(charge.stack) - 3) return;
		currentCharges.remove(player.getUUID());
		throwWeapon(player, charge.stack, charge.hand);
	}

	public enum UseResult {
		PASS,
		ACCEPT,
		DENY
	}

	public static UseResult onUseItem(ItemStack stack, Level level, Player player, InteractionHand hand) {
		if (LifeSeries.modDisabled() || !isThrowableWeapon(stack)) return UseResult.PASS;
		if (level.isClientSide() || (player instanceof ServerPlayer serverPlayer && canThrowWeapon(serverPlayer, stack))) {
			return canCharge(stack) && !hasShieldInOtherHand(player, hand) ? UseResult.ACCEPT : UseResult.DENY;
		}
		if (!areWeaponsActive() || (player instanceof ServerPlayer serverPlayer && isBlacklistedFor(serverPlayer, stack))) {
			removeThrowableWeaponNBT(stack);
		}
		return UseResult.DENY;
	}

	public static int getSyncedChargeTicks(ItemStack stack) {
		Integer chargeTicks = ItemStackUtils.getCustomComponentInt(stack, THROWABLE_WEAPON_NBT);
		return chargeTicks == null ? 0 : chargeTicks;
	}

	public static int getChargeTicks(ItemStack stack) {
		if (!(currentSeason instanceof FinalLife)) return 0;
		double seconds = isAxe(stack) ? AXE_CHARGE_TIME.get() : SWORD_CHARGE_TIME.get();
		return Math.max(0, (int) Math.round(seconds * 20));
	}

	public static void throwWeapon(ServerPlayer player, ItemStack stack, InteractionHand hand) {
		if (stack == null || stack.isEmpty()) return;
		ServerLevel level = ((IPlayer)player).ls$getServerLevel();
		if (player.isUsingItem() && player.getUsedItemHand() == hand) player.stopUsingItem();
		damageWeapon(player, stack, 1, level, player.getEyePosition());
		if (stack.isEmpty()) return;
		Vec3 speed = player.getLookAngle().normalize().scale(THROW_SPEED);
		double range = isAxe(stack) ? AXE_RANGE.get() : SWORD_RANGE.get();
		ThrownWeapon.spawn(new ThrownWeapon(player, stack.copy(), hand, range, speed));
		player.setItemInHand(hand, ItemStack.EMPTY);
		ModifiableSound.FINALLIFE_ABILITY_THROWABLE_WEAPON_THROW.playWithSource(getNearbyPlayers(level, player.position(), SOUND_RANGE), player, SoundSource.PLAYERS, 0.5F, 1.0F);
	}

	public static void damageWeapon(ServerPlayer owner, ItemStack stack, int amount, ServerLevel level, Vec3 pos) {
		//? if <= 1.20.3 {
		/*stack.hurtAndBreak(amount, owner, player -> {});
		*///?} else if <= 1.20.5 {
		/*if (!owner.hasInfiniteMaterials()) {
			stack.hurtAndBreak(amount, owner.getRandom(), owner, () -> stack.shrink(1));
		}
		*///?} else {
		stack.hurtAndBreak(amount, level, owner, item -> {});
		//?}
		if (stack.isEmpty()) {
			ModifiableSound.FINALLIFE_ABILITY_THROWABLE_WEAPON_BREAK.playFromWorld(level, pos.x, pos.y, pos.z, SoundSource.PLAYERS, 0.8F, 1.0F);
		}
	}

	//? if >= 1.21.2 {
	private static final Consumable THROW_CONSUMABLE = Consumable.builder()
			.consumeSeconds(CONSUME_DURATION)
			.animation(ItemUseAnimation.NONE)
			//? if <= 26.3 {
			/*.sound(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EMPTY))
			*///?} else {
			.noSound()
			//?}
			.hasConsumeParticles(false)
			.build();
	//?}

	public static void onTick() {
		currentCharges.keySet().removeIf(uuid -> PlayerUtils.getPlayer(uuid) == null);
		boolean removeWeapons = !areWeaponsActive();
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			if (removeWeapons) {
				removeThrowableWeaponNBTs(player);
				continue;
			}
			Inventory inventory = player.getInventory();
			for (int i = 0; i < inventory.getContainerSize(); i++) {
				ItemStack stack = inventory.getItem(i);
				if (canThrowWeapon(player, stack)) {
					addThrowableWeaponNBT(player, stack);
				}
				else if (isBlacklistedFor(player, stack)) {
					removeThrowableWeaponNBT(stack);
				}
			}
			preventUseEnd(player);
			tickCharge(player);
		}
	}

	public static void removeAllThrowableWeaponNBTs() {
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			removeThrowableWeaponNBTs(player);
		}
	}

	public static void removeThrowableWeaponNBTs(ServerPlayer player) {
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			removeThrowableWeaponNBT(inventory.getItem(i));
		}
	}

	public static void addThrowableWeaponNBT(ServerPlayer player, ItemStack stack) {
		if (!isWeapon(stack)) return;
		int chargeTicks = isOnCooldown(player, stack) ? -1 : getChargeTicks(stack);
		if (!Integer.valueOf(chargeTicks).equals(ItemStackUtils.getCustomComponentInt(stack, THROWABLE_WEAPON_NBT))) {
			ItemStackUtils.setCustomComponentInt(stack, THROWABLE_WEAPON_NBT, chargeTicks);
		}
		//? if >= 1.21.2 {
		if (!THROW_CONSUMABLE.equals(stack.get(DataComponents.CONSUMABLE))) {
			stack.set(DataComponents.CONSUMABLE, THROW_CONSUMABLE);
		}
		//?}
	}

	public static void removeThrowableWeaponNBT(ItemStack stack) {
		if (!isWeapon(stack)) return;
		if (ItemStackUtils.hasCustomComponentEntry(stack, THROWABLE_WEAPON_NBT)) {
			ItemStackUtils.removeCustomComponentEntry(stack, THROWABLE_WEAPON_NBT);
		}
		//? if >= 1.21.2 {
		if (stack.has(DataComponents.CONSUMABLE) && !stack.getPrototype().has(DataComponents.CONSUMABLE)) {
			stack.remove(DataComponents.CONSUMABLE);
		}
		//?}
	}

	private static void preventUseEnd(ServerPlayer player) {
		if (player.isUsingItem() && isThrowableWeapon(player.getUseItem()) && player.getUseItemRemainingTicks() <= 20) {
			player.stopUsingItem();
		}
	}

	public static float getAttackDamage(ItemStack stack, ServerLevel level, Entity target, DamageSource source) {
		double[] damage = {1.0};
		//? if <= 1.20.3 {
		/*for (AttributeModifier modifier : stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)) {
			if (modifier.getOperation() == AttributeModifier.Operation.ADDITION) {
				damage[0] += modifier.getAmount();
			}
		}
		float result = (float) damage[0];
		MobType mobType = target instanceof LivingEntity livingTarget ? livingTarget.getMobType() : MobType.UNDEFINED;
		result += EnchantmentHelper.getDamageBonus(stack, mobType);
		*///?} else {
		stack.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
			if (attribute.value() == Attributes.ATTACK_DAMAGE.value() && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
				damage[0] += modifier.amount();
			}
		});
		float result = (float) damage[0];
		//? if <= 1.20.5 {
		/*result += EnchantmentHelper.getDamageBonus(stack, target.getType());
		*///?} else {
		result = EnchantmentHelper.modifyDamage(level, stack, target, source, result);
		//?}

		//?}
		return result;
	}

	public static boolean isBlockedByShield(LivingEntity target, DamageSource source, float damage) {
		//? if <= 1.21.4 {
		/*return target.isDamageSourceBlocked(source);
		*///?} else {
		if (damage <= 0.0F) return false;
		ItemStack blockingWith = target.getItemBlockingWith();
		if (blockingWith == null) return false;
		BlocksAttacks blocksAttacks = blockingWith.get(DataComponents.BLOCKS_ATTACKS);
		if (blocksAttacks == null) return false;
		//? if <= 1.21.11 {
		/*if (blocksAttacks.bypassedBy().map(source::is).orElse(false)) return false;
		*///?} else {
		if (blocksAttacks.bypassedBy().map(set -> set.contains(source.typeHolder())).orElse(false)) return false;
		//?}
		Vec3 sourcePos = source.getSourcePosition();
		double angle = Math.PI;
		if (sourcePos != null) {
			Vec3 viewVector = Vec3.directionFromRotation(0.0F, target.getYHeadRot());
			Vec3 toSource = sourcePos.subtract(target.position());
			toSource = new Vec3(toSource.x, 0.0, toSource.z).normalize();
			angle = Math.acos(toSource.dot(viewVector));
		}
		//? if <= 26.3 {
		/*return blocksAttacks.resolveBlockedDamage(source, damage, angle) > 0.0F;
		*///?} else {
		return blocksAttacks.resolveBlockedDamage(source, damage, angle).isPresent();
		//?}
		//?}
	}

	public static void disableShield(ServerLevel level, LivingEntity target) {
		//? if <= 1.20.3 {
		/*if (target instanceof Player player) player.disableShield(true);
		*///?} else if <= 1.21 {
		/*if (target instanceof Player player) player.disableShield();
		*///?} else if <= 1.21.4 {
		/*if (target instanceof Player player) player.disableShield(player.getUseItem());
		*///?} else {
		ItemStack blockingWith = target.getItemBlockingWith();
		if (blockingWith == null) return;
		BlocksAttacks blocksAttacks = blockingWith.get(DataComponents.BLOCKS_ATTACKS);
		if (blocksAttacks != null) {
			blocksAttacks.disable(level, target, Weapon.AXE_DISABLES_BLOCKING_FOR_SECONDS, blockingWith);
		}
		//?}
	}

	public static List<ServerPlayer> getNearbyPlayers(Level level, Vec3 pos, double range) {
		List<ServerPlayer> result = new ArrayList<>();
		double rangeSuared = range * range;
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			if (player.level() != level) continue;
			if (player.position().distanceToSqr(pos) > rangeSuared) continue;
			result.add(player);
		}
		return result;
	}
}
