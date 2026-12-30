package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import com.google.gson.JsonObject;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.entity.rideravager.RideRavager;
import net.mat0u5.lifeseries.registries.MobRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.Nullable;

public class RideRavagerAbility extends ChargeAbility {
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_RIDE_RAVAGER_RECHARGE_TICKS);
	public static final ConfigRef<Double> SPEED = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_RIDE_RAVAGER_SPEED);
	public static final ConfigRef<Boolean> DROP_NATURAL_BLOCKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_RIDE_RAVAGER_DROP_NATURAL_BLOCKS);

	@Nullable
	private RideRavager ravager;
	@Nullable
	private String ravagerName;

	public RideRavagerAbility() {
		super(Abilities.RIDE_RAVAGER, RECHARGE_TICKS, 1);
	}

	@Override
	public void saveExtraData(JsonObject json) {
		if (ravagerName != null) {
			json.addProperty("ravager_name", ravagerName);
		}
	}

	@Override
	public void loadExtraData(JsonObject json) {
		if (json.has("ravager_name")) {
			ravagerName = json.get("ravager_name").getAsString();
		}
	}

	@Override
	protected boolean isInUse() {
		return ravager != null;
	}

	@Override
	public boolean isOnCooldown() {
		return ravager == null && super.isOnCooldown();
	}

	@Override
	public boolean hasKeyTrigger() {
		return true;
	}

	@Override
	public void trigger(ServerPlayer player) {
		if (ravager != null) {
			if (player.getVehicle() == ravager) {
				ravager.toggleMiningMode();
			}
			else {
				removeRavager(true);
			}
			return;
		}
		if (player.isPassenger() || !useCharge(player)) return;
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		ravager = new RideRavager(MobRegistry.RIDE_RAVAGER, level);
		//? if <= 1.21.4 {
		/*ravager.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
		*///?} else {
		ravager.snapTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
		//?}
		ravager.setOwner(player);
		if (ravagerName != null) {
			ravager.setCustomName(Component.literal(ravagerName));
		}
		level.addFreshEntity(ravager);
		player.startRiding(ravager);
		smokeParticles(level, ravager);
	}

	@Override
	public void tick() {
		if (ravager != null) {
			ServerPlayer player = getPlayer();
			if (ravager.getCustomName() != null) {
				ravagerName = ravager.getCustomName().getString();
			}
			if (!ravager.isAlive()) {
				ravager = null;
			}
			else if (player == null || !player.isAlive() || player.isSpectator() || InBetweenManager.isInInBetween(player) || player.level() != ravager.level()) {
				removeRavager(true);
			}
		}
		super.tick();
	}

	@Override
	public void onEnd() {
		super.onEnd();
		removeRavager(false);
	}

	public void removeRavager(boolean effects) {
		if (ravager == null) return;
		if (effects && ravager.level() instanceof ServerLevel level) {
			smokeParticles(level, ravager);
			ModifiableSound.FINALLIFE_RIDE_RAVAGER_DESPAWN.playFromWorld(level, ravager.getX(), ravager.getY(), ravager.getZ(), SoundSource.PLAYERS, 1, 0.7f);
		}
		ravager.discard();
		ravager = null;
	}

	public static void smokeParticles(ServerLevel level, RideRavager ravager) {
		level.sendParticles(ParticleTypes.LARGE_SMOKE, ravager.getX(), ravager.getY() + 1, ravager.getZ(), 20, 0.6, 0.5, 0.6, 0.02);
	}
}
