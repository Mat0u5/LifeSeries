package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
//? if <= 26.1 {
/*import net.minecraft.world.entity.EntityType;
*///?} else {
import net.minecraft.world.entity.EntityTypes;
//?}

public class SummonVexesAbility extends ChargeAbility {
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SUMMON_VEXES_RECHARGE_TICKS);
	private static final int VEX_COUNT = 3;

	private final List<Vex> vexes = new ArrayList<>();
	@Nullable
	private Player targetPlayer;

	public SummonVexesAbility() {
		super(Abilities.SUMMON_VEXES, RECHARGE_TICKS, 1);
	}

	@Override
	protected boolean isInUse() {
		return !vexes.isEmpty();
	}

	@Override
	public boolean isOnCooldown() {
		return !isInUse() && super.isOnCooldown();
	}

	@Override
	public boolean hasKeyTrigger() {
		return true;
	}

	@Override
	public void trigger(ServerPlayer player) {
		if (isInUse()) {
			removeVexes();
			return;
		}
		if (!useCharge(player)) return;
		targetPlayer = null;
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		for (int i = 0; i < VEX_COUNT; i++) {
			double angle = i * Math.PI * 2 / VEX_COUNT;
			Vex vex = createVex(level);
			//? if <= 1.21.4 {
			/*vex.moveTo(player.getX() + Math.cos(angle), player.getY() + 1, player.getZ() + Math.sin(angle), player.getYRot(), 0);
			*///?} else {
			vex.snapTo(player.getX() + Math.cos(angle), player.getY() + 1, player.getZ() + Math.sin(angle), player.getYRot(), 0);
			//?}
			level.addFreshEntity(vex);
			vexes.add(vex);
		}
		playSound(player, ModifiableSound.FINALLIFE_SUMMON_VEXES, 0.5f, 1);
	}

	private static Vex createVex(ServerLevel level) {
		Vex vex = new Vex(EntityTypes.VEX, level) {
			@Override
			protected void registerGoals() {
				super.registerGoals();
				targetSelector.removeAllGoals(goal -> true);
			}

			@Override
			public boolean shouldBeSaved() {
				return false;
			}
		};
		vex.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STICK));
		vex.setDropChance(EquipmentSlot.MAINHAND, 0);
		vex.setPersistenceRequired();
		return vex;
	}

	@Override
	public void tick() {
		vexes.removeIf(vex -> !vex.isAlive());
		if (!vexes.isEmpty()) {
			ServerPlayer player = getPlayer();
			if (player == null || !player.isAlive() || player.isSpectator() || InBetweenManager.isInInBetween(player) || player.level() != vexes.get(0).level()) {
				removeVexes();
			}
			else {
				if (targetPlayer != null && (!targetPlayer.isAlive() || targetPlayer.isSpectator() || targetPlayer.level() != player.level())) {
					targetPlayer = null;
				}
				LivingEntity follow = targetPlayer != null ? targetPlayer : player;
				for (Vex vex : vexes) {
					vex.setTarget(targetPlayer);
					vex.setBoundOrigin(follow.blockPosition().above(2));
				}
			}
		}
		super.tick();
	}

	@Override
	public void onAttack(Entity entity) {
		if (entity instanceof Player player && isInUse()) {
			targetPlayer = player;
		}
	}

	@Override
	public void onEnd() {
		super.onEnd();
		removeVexes();
	}

	private void removeVexes() {
		for (Vex vex : vexes) {
			vex.discard();
		}
		vexes.clear();
		targetPlayer = null;
	}
}
