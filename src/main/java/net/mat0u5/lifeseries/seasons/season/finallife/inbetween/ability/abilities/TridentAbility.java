package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.mixin.AbstractArrowAccessor;
import net.mat0u5.lifeseries.mixin.ThrownTridentAccessor;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.EffectRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Ability;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.mat0u5.matlib.utils.world.ItemStackUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static net.mat0u5.lifeseries.LifeSeries.blacklist;

//? if >= 1.20.5
import net.minecraft.core.component.DataComponents;

public class TridentAbility extends Ability {
	public static final String TRIDENT_TAG = "TridentAbility";
	public static final int SPIN_TICKS = 50;
	public static final ConfigRef<Integer> COOLDOWN = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_TRIDENT_COOLDOWN_TICKS);
	public static final ConfigRef<Double> PULL_RANGE = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_TRIDENT_PULL_RANGE);
	public static final int STUCK_TICKS = 5; // Before snapping
	public static final int MAX_HUNGER_TAKE = 6;
	public static final double HUNGER_PER_BLOCK = 0.35;
	public static final double SPIN_RANGE = 5;
	public static final double SPIN_PUSH_POWER = 0.1;
	public static final double SPIN_MAX_PUSH_SPEED = 0.6;
	public static final double SPIN_HIT_DISTANCE = 1;
	public static final double SPIN_HIT_RADIUS = 1;

	@Nullable
	private ThrownTrident thrownTrident;
	private boolean isLinkedToPlayer;
	private boolean hasLanded;
	private int pullingInTicks = -1;
	private double pullDistance;
	private int stuckTicks;
	private double usedHunger;
	private int lastThrowTotalUsedHunger;
	private int spinTicks;
	private int cooldown;

	public TridentAbility() {
		super(Abilities.TRIDENT);
	}

	public static boolean isPullingIn(ServerPlayer player) {
		if (AbilityManager.getAbility(player, Abilities.TRIDENT) instanceof TridentAbility ability) {
			return ability.pullingInTicks >= 0;
		}
		return false;
	}

	@Override
	public void onStart() {
		super.onStart();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		broadcastTridentLeads();
		sendCooldownPacket(player);
		if (thrownTrident == null && !hasTridentItem(player)) {
			player.getInventory().add(createTrident());
		}
	}

	@Override
	public void onEnd() {
		super.onEnd();
		ServerPlayer player = getPlayer();

		releaseTrident();

		if (spinTicks > 0 && player != null) {
			// Was currently spinning
			spinTicks = 0;
			sendSpinPacket(player);
		}

		UUID uuid = getPlayerUUID();
		TaskScheduler.scheduleTask(1, () -> {
			ServerPlayer updatedPlayer = PlayerUtils.getPlayer(uuid);
			if (updatedPlayer != null) {
				blacklist.onInventoryUpdated(updatedPlayer);
			}
		});
	}

	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		if (player == null) return;

		if (spinTicks > 0) {
			spinTicks--;
			if (spinTicks > 0 && isHoldingTrident(player) && player.isAlive()) {
				onSpinTick(player);
			}
			else {
				stopSpin(player);
			}
		}
		else if (cooldown > 0) {
			cooldown--;
			if (cooldown == 0) {
				sendCooldownPacket(player);
			}
		}
		captureThrownTrident(player);
		tickThrownTrident(player);
	}

	private void captureThrownTrident(ServerPlayer player) {
		List<ThrownTrident> thrown = player.level().getEntitiesOfClass(ThrownTrident.class, player.getBoundingBox().inflate(8), entity -> entity != thrownTrident && entity.tickCount <= 2 && entity.getOwner() == player);
		if (thrown.isEmpty()) return;
		releaseTrident();
		thrownTrident = thrown.get(0);
		hasLanded = false;
		isLinkedToPlayer = true;
		thrownTrident.getEntityData().set(ThrownTridentAccessor.ls$getLoyaltyIDDataAccessor(), (byte) 0); // Remvoes the loyalty
		broadcastTridentLeads();
	}

	private void tickThrownTrident(ServerPlayer player) {
		if (thrownTrident == null) return;

		if (thrownTrident.isRemoved()) {
			Entity.RemovalReason reason = thrownTrident.getRemovalReason();
			if (reason != null && reason.shouldDestroy() && isAbilityTrident(getThrownItem(thrownTrident)) && !hasTridentItem(player)) {
				player.getInventory().add(createTrident());
			}
			isLinkedToPlayer = false;
			thrownTrident = null;
			pullingInTicks = -1;
			broadcastTridentLeads();
			return;
		}

		if (!isLinkedToPlayer) {
			return;
		}

		boolean isInGround = ((AbstractArrowAccessor) thrownTrident).ls$getInGroundTime() > 0;
		if (isInGround != hasLanded) {
			hasLanded = isInGround;
			broadcastTridentLeads();
		}

		if (thrownTrident.level() != player.level() || thrownTrident.distanceTo(player) > PULL_RANGE.get()) {
			snapLead(player);
			return;
		}

		if (pullingInTicks < 0) return;
		pullingInTicks++;
		player.resetFallDistance();
		double distance = thrownTrident.position().distanceTo(player.getBoundingBox().getCenter());
		stuckTicks = distance > pullDistance - 0.1 ? stuckTicks + 1 : 0;
		useFood(player, Math.max(pullDistance - distance, 0) * HUNGER_PER_BLOCK);
		pullDistance = Math.min(pullDistance, distance);
		if (stuckTicks >= STUCK_TICKS) {
			snapLead(player);
		}
		else if (distance <= 2.5 || pullingInTicks > 40) {
			releaseTrident();
		}
	}

	private void useFood(ServerPlayer player, double hunger) {
		usedHunger = Math.min(usedHunger + hunger, MAX_HUNGER_TAKE);
		int take = (int) usedHunger - lastThrowTotalUsedHunger;
		if (take <= 0) return;
		lastThrowTotalUsedHunger += take;
		if (!player.getAbilities().invulnerable) {
			FoodData food = player.getFoodData();
			food.setFoodLevel(Math.max(food.getFoodLevel() - take, 0));
			food.setSaturation(Math.min(food.getSaturationLevel(), food.getFoodLevel()));
		}
	}

	private void snapLead(ServerPlayer player) {
		playSound(player, ModifiableSound.FINALLIFE_TRIDENT_SNAP, 1);
		releaseTrident();
	}

	private void releaseTrident() {
		pullingInTicks = -1;
		if (thrownTrident == null || !isLinkedToPlayer) return;
		thrownTrident.getEntityData().set(ThrownTridentAccessor.ls$getLoyaltyIDDataAccessor(), (byte) 3); // Adds the loyalty
		isLinkedToPlayer = false;
		broadcastTridentLeads();
	}

	public void onPullPacket(ServerPlayer player) {
		if (thrownTrident == null || !isLinkedToPlayer || !hasLanded || pullingInTicks >= 0) return;
		if (!player.getMainHandItem().isEmpty() || player.isSpectator() || InBetweenManager.isInInBetween(player)) return;
		if (EffectRegistry.hasStickyFeet(player)) {
			snapLead(player);
			return;
		}
		if (!ChargeAbility.hasEnoughFood(player)) {
			ModifiableSound.FINALLIFE_ABILITY_NO_FOOD.play(player);
			return;
		}
		stuckTicks = 0;
		usedHunger = 0;
		lastThrowTotalUsedHunger = 0;
		pullingInTicks = 0;
		pullDistance = thrownTrident.position().distanceTo(player.getBoundingBox().getCenter());
		playSound(player, ModifiableSound.FINALLIFE_TRIDENT_PULL, 1);
	}

	public void onTriggerSpinPacket(ServerPlayer player) {
		if (spinTicks > 0) {
			// Stop spinning if already spinning.
			stopSpin(player);
			return;
		}
		if (cooldown > 0 || !isHoldingTrident(player) || player.isUsingItem() || !player.isAlive() || player.isSpectator() || InBetweenManager.isInInBetween(player)) {
			sendCooldownPacket(player);
			return;
		}
		spinTicks = SPIN_TICKS;
		playSound(player, ModifiableSound.FINALLIFE_TRIDENT_SPIN, 1.4f);
		sendSpinPacket(player);
		sendCooldownPacket(player);
	}

	private void stopSpin(ServerPlayer player) {
		spinTicks = 0;
		sendSpinPacket(player);
		cooldown = COOLDOWN.get();
		sendCooldownPacket(player);
	}

	private void onSpinTick(ServerPlayer player) {
		Vec3 eyePos = player.getEyePosition();
		Vec3 lookAng = player.getLookAngle();
		AABB spinArea = player.getBoundingBox().inflate(SPIN_RANGE);

		// Push away projectiles
		for (Projectile projectile : player.level().getEntitiesOfClass(Projectile.class, spinArea, projectile -> projectile.getOwner() != player && shouldBePushed(eyePos, lookAng, projectile.position()))) {
			Vec3 away = projectile.position().subtract(eyePos).normalize();
			Vec3 projVelocity = projectile.getDeltaMovement();
			if (projVelocity.dot(away) >= 0) continue;
			projectile.setDeltaMovement(away.scale(Math.max(0.3, projVelocity.length() * 0.5)));
			syncVelocity(projectile);
		}

		// Hitting entities
		Vec3 horizontalLook = new Vec3(lookAng.x, 0, lookAng.z).normalize();
		ServerLevel level = ((IPlayer)player).ls$getServerLevel();
		float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
		Vec3 spinCenter = eyePos.add(lookAng.scale(SPIN_HIT_DISTANCE));
		for (Entity target : level.getEntitiesOfClass(Entity.class, spinArea, target -> (target instanceof LivingEntity || target instanceof EndCrystal) && target != player && target.isAlive() && !target.isSpectator() && target.getBoundingBox().inflate(SPIN_HIT_RADIUS).contains(spinCenter))) {
			//? if <= 1.21 {
			/*target.hurt(level.damageSources().playerAttack(player), damage);
			*///?} else {
			target.hurtServer(level, level.damageSources().playerAttack(player), damage);
			//?}
		}

		// Push away entities
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, spinArea, target -> target != player && target.isAlive() && !target.isSpectator() && shouldBePushed(eyePos, lookAng, target.getBoundingBox().getCenter()))) {
			double pushPower = SPIN_PUSH_POWER * (1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
			if (pushPower <= 0) continue;
			Vec3 awayDir = new Vec3(target.getX() - player.getX(), 0, target.getZ() - player.getZ());
			Vec3 direction = (awayDir.lengthSqr() < 1.0E-4 ? horizontalLook : awayDir.normalize().add(horizontalLook)).normalize();
			Vec3 movement = target.getDeltaMovement();
			if (movement.dot(direction) >= SPIN_MAX_PUSH_SPEED) continue;
			target.setDeltaMovement(movement.add(direction.scale(pushPower)).add(0, target.onGround() ? 0.1 : 0, 0));
			syncVelocity(target);
		}
		for (Entity crystal : level.getEntitiesOfClass(EndCrystal.class, spinArea, crystal -> ThrowEndCrystalsAbility.isThrownCrystal(crystal) && shouldBePushed(eyePos, lookAng, crystal.getBoundingBox().getCenter()))) {
			Vec3 awayDir = new Vec3(crystal.getX() - player.getX(), 0, crystal.getZ() - player.getZ());
			Vec3 direction = (awayDir.lengthSqr() < 1.0E-4 ? horizontalLook : awayDir.normalize().add(horizontalLook)).normalize();
			Vec3 movement = crystal.getDeltaMovement();
			if (movement.dot(direction) >= SPIN_MAX_PUSH_SPEED) continue;
			ThrowEndCrystalsAbility.push(crystal, movement.add(direction.scale(SPIN_PUSH_POWER)).add(0, crystal.onGround() ? 0.1 : 0, 0));
		}
	}

	@Override
	public boolean preventDamage(DamageSource source, float amount) {
		ServerPlayer player = getPlayer();
		// Prevent damage from projectiles which are being pushed away, justi n case.
		if (spinTicks <= 0 || player == null) return false;
		if (!(source.getDirectEntity() instanceof Projectile projectile)) return false;
		return shouldBePushed(player.getEyePosition(), player.getLookAngle(), projectile.position().subtract(projectile.getDeltaMovement()));
	}

	private static boolean shouldBePushed(Vec3 eye, Vec3 look, Vec3 pos) {
		Vec3 offset = pos.subtract(eye);
		double distance = offset.length();
		return distance <= SPIN_RANGE && (distance < 0.5 || offset.dot(look) / distance >= 0.6);
	}

	private static void syncVelocity(Entity entity) {
		//? if <= 26.2 {
		/*entity.hurtMarked = true;
		*///?} else {
		entity.syncVelocity = true;
		//?}
	}

	public static ItemStack getThrownItem(ThrownTrident trident) {
		//? if <= 1.20.2 {
		/*return ((ThrownTridentAccessor) trident).ls$getTridentItem();
		*///?} else {
		return trident.getPickupItemStackOrigin();
		//?}
	}

	public static boolean hasTridentItem(ServerPlayer player) {
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (isAbilityTrident(inventory.getItem(i))) return true;
		}
		return isAbilityTrident(player.containerMenu.getCarried());
	}

	public static boolean isHoldingTrident(Player player) {
		return player.getMainHandItem().getItem() instanceof TridentItem;
	}

	public static boolean isAbilityTrident(ItemStack stack) {
		return ItemStackUtils.hasCustomComponentEntry(stack, TRIDENT_TAG);
	}

	public static ItemStack createTrident() {
		ItemStack trident = new ItemStack(Items.TRIDENT);
		//? if <= 1.20.5 {
		/*trident.enchant(Enchantments.LOYALTY, 3);
		trident.enchant(Enchantments.UNBREAKING, 3);
		*///?} else {
		trident.enchant(ItemStackUtils.getEnchantmentEntry(Enchantments.LOYALTY), 3);
		trident.enchant(ItemStackUtils.getEnchantmentEntry(Enchantments.UNBREAKING), 3);
		//?}
		//? if <= 1.20.3 {
		/*trident.setHoverName(Component.literal("Trident").withStyle(style -> style.withItalic(false)));
		*///?} else {
		trident.set(DataComponents.ITEM_NAME, Component.literal("Trident"));
		//?}
		ItemStackUtils.setCustomComponentBoolean(trident, "IgnoreBlacklist", true);
		ItemStackUtils.setCustomComponentBoolean(trident, "NoModifications", true);
		ItemStackUtils.setCustomComponentBoolean(trident, "FromSuperpower", true);
		ItemStackUtils.setCustomComponentBoolean(trident, TRIDENT_TAG, true);
		return trident;
	}

	public static void broadcastTridentLeads() {
		List<String> leads = new ArrayList<>();
		for (ServerPlayer player : PlayerUtils.getAllPlayers()) {
			if (AbilityManager.getAbility(player, Abilities.TRIDENT) instanceof TridentAbility ability && ability.thrownTrident != null && ability.isLinkedToPlayer) {
				leads.add(ability.thrownTrident.getId() + ":" + player.getId() + ":" + ability.hasLanded);
			}
		}
		SimplePackets.TRIDENT_LEADS.sendToAllClients(leads);
	}

	public void sendSpinPacket(ServerPlayer player) {
		SimplePackets.TRIDENT_SPIN.sendToAllClients(List.of(String.valueOf(player.getId()), String.valueOf(spinTicks)));
	}

	public void sendCooldownPacket(ServerPlayer player) {
		SimplePackets.TRIDENT_COOLDOWN.sendToClient(List.of(String.valueOf(spinTicks), String.valueOf(cooldown), String.valueOf(COOLDOWN.get())), player);
	}

	public static void playSound(ServerPlayer player, ModifiableSound sound, float pitch) {
		sound.playFromWorld(player.level(), player.getX(), player.getY(), player.getZ(), SoundSource.PLAYERS, 1, pitch);
	}
}
