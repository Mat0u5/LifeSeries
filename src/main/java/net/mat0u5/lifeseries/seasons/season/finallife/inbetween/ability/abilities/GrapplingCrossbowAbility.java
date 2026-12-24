package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.entity.grapplinghook.GrapplingHook;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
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
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static net.mat0u5.lifeseries.LifeSeries.blacklist;

//? if >= 1.20.5
import net.minecraft.core.component.DataComponents;

public class GrapplingCrossbowAbility extends ChargeAbility {
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_GRAPPLING_CROSSBOW_RECHARGE_TICKS);
	public static final ConfigRef<Double> RANGE = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_GRAPPLING_CROSSBOW_RANGE);
	public static final double HUNGER_PER_TICK = 0.05; // While swinging, 1 per second.
	public static final String CROSSBOW_TAG = "GrapplingCrossbowAbility";

	@Nullable
	private GrapplingHook hook;
	private boolean isSwinging; // The client moves the player while swinging
	private double usedHunger;

	public GrapplingCrossbowAbility() {
		super(Abilities.GRAPPLING_CROSSBOW, RECHARGE_TICKS);
	}

	public static boolean isHooked(ServerPlayer player) {
		return AbilityManager.getAbility(player, Abilities.GRAPPLING_CROSSBOW) instanceof GrapplingCrossbowAbility ability && ability.isInUse();
	}

	public static boolean holdsCrossbow(Player player) {
		return player.getMainHandItem().getItem() instanceof CrossbowItem;
	}

	@Override
	public void tick() {
		super.tick();
		ServerPlayer player = getPlayer();
		if (hook != null && (hook.isRemoved() || player == null || isInLazyChunk(hook))) {
			removeHook();
		}
		else if (isSwinging && player.isPassenger()) {
			removeHook();
		}
		else if (isSwinging) {
			player.resetFallDistance();
			useFood(player);
		}
	}

	private static boolean isInLazyChunk(GrapplingHook hook) {
		return hook.level() instanceof ServerLevel level && !level.isPositionEntityTicking(hook.blockPosition());
	}

	private void useFood(ServerPlayer player) {
		usedHunger += HUNGER_PER_TICK;
		int take = (int) usedHunger;
		usedHunger -= take;
		takeHunger(player, take);
	}

	@Override
	protected boolean isInUse() {
		// Stops the recharging while the hook is being used.
		return hook != null && hook.isHooked();
	}

	@Override
	public void onStart() {
		super.onStart();
		ServerPlayer player = getPlayer();
		if (player == null) return;
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (ItemStackUtils.hasCustomComponentEntry(inventory.getItem(i), CROSSBOW_TAG)) return;
		}
		inventory.add(createCrossbow());
	}

	@Override
	public void onEnd() {
		super.onEnd();
		removeHook();
		UUID uuid = getPlayerUUID();
		TaskScheduler.scheduleTask(1, () -> {
			ServerPlayer player = PlayerUtils.getPlayer(uuid);
			if (player != null) blacklist.onInventoryUpdated(player);
		});
	}

	private static ItemStack createCrossbow() {
		ItemStack crossbow = new ItemStack(Items.CROSSBOW);
		//? if <= 1.20.5 {
		/*crossbow.enchant(Enchantments.MULTISHOT, 1);
		crossbow.enchant(Enchantments.QUICK_CHARGE, 2);
		crossbow.enchant(Enchantments.UNBREAKING, 3);
		*///?} else {
		crossbow.enchant(ItemStackUtils.getEnchantmentEntry(Enchantments.MULTISHOT), 1);
		crossbow.enchant(ItemStackUtils.getEnchantmentEntry(Enchantments.QUICK_CHARGE), 2);
		crossbow.enchant(ItemStackUtils.getEnchantmentEntry(Enchantments.UNBREAKING), 3);
		//?}
		//? if <= 1.20.3 {
		/*crossbow.setHoverName(Component.literal("Grappling Crossbow").withStyle(style -> style.withItalic(false)));
		*///?} else {
		crossbow.set(DataComponents.ITEM_NAME, Component.literal("Grappling Crossbow"));
		//?}
		ItemStackUtils.setCustomComponentBoolean(crossbow, "IgnoreBlacklist", true);
		ItemStackUtils.setCustomComponentBoolean(crossbow, "NoModifications", true);
		ItemStackUtils.setCustomComponentBoolean(crossbow, "FromSuperpower", true);
		ItemStackUtils.setCustomComponentBoolean(crossbow, CROSSBOW_TAG, true);
		return crossbow;
	}

	public void onTrigger(ServerPlayer player) {
		if (hook == null) {
			if (!holdsCrossbow(player) || !canUseCharge(player)) {
				return;
			}
			hook = new GrapplingHook(player, RANGE.get());
			((IPlayer)player).ls$getServerLevel().addFreshEntity(hook);
			playSound(player, ModifiableSound.FINALLIFE_GRAPPLING_CROSSBOW_SHOOT, 1.1F);
			return;
		}
		if (!hook.isHooked()) return;

		if (player.isPassenger()) {
			removeHook();
			return;
		}

		if (!isSwinging && hook.getHookedIn() == null && !hasEnoughFood(player)) {
			ModifiableSound.FINALLIFE_ABILITY_NO_FOOD.play(player);
			removeHook();
			return;
		}

		if (!isSwinging) {
			playSound(player, ModifiableSound.FINALLIFE_GRAPPLING_CROSSBOW_PULL, 1);
		}

		if (isSwinging || hook.getHookedIn() != null) {
			hook.retrieve();
			removeHook();
		}
		else {
			isSwinging = true;
		}
	}

	public boolean onHooked(ServerPlayer player) {
		return useCharge(player);
	}

	private void removeHook() {
		if (hook != null) {
			hook.discard();
		}
		hook = null;
		isSwinging = false;
	}

	private static void playSound(ServerPlayer player, ModifiableSound sound, float pitch) {
		sound.playFromWorld(player.level(), player.getX(), player.getY(), player.getZ(), SoundSource.PLAYERS, 1, pitch);
	}
}
