package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.network.packets.simple.SimplePackets;
import net.mat0u5.lifeseries.registries.EffectRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;

//? if >= 26.3
import net.minecraft.world.item.component.SwingAnimation;

//? if > 1.20.3 {
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.FireworkExplosion;
//?}

public class SmokeScreenAbility extends ChargeAbility {
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SMOKE_SCREEN_RECHARGE_TICKS);
	public static final ConfigRef<Integer> SMOKE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SMOKE_SCREEN_SMOKE_TICKS);
	public static final ConfigRef<Double> RADIUS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_SMOKE_SCREEN_RADIUS);
	private static final float THROW_SPEED = 1.5f;
	private static final int MAX_FLIGHT_TICKS = 20;
	private static final int BOMB_COLOR = 0x1D1D21;
	private static final int EFFECT_EXTRA_TICKS = 20;

	private static final List<SmokeCloud> thrownSmokeClouds = new ArrayList<>();
	private static final Map<UUID, Integer> affectedPlayers = new HashMap<>();

	@Nullable
	private SmokeCloud cloud;

	public SmokeScreenAbility() {
		super(Abilities.SMOKE_SCREEN, RECHARGE_TICKS, 1);
	}

	@Override
	protected boolean isInUse() {
		// Charging only starts after cloud is gone
		return cloud != null && !cloud.isFinished();
	}

	@Override
	public boolean hasKeyTrigger() {
		return true;
	}

	@Override
	public void trigger(ServerPlayer player) {
		if (isInUse() || InBetweenManager.isInInBetween(player) || !useCharge(player)) {
			sendChargesPacket(player);
			return;
		}
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		//? if <= 1.21 {
		/*Snowball bomb = new Snowball(level, player);
		bomb.setItem(createBombItem());
		*///?} else {
		Snowball bomb = new Snowball(level, player, createBombItem());
		//?}
		bomb.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, THROW_SPEED, 1);
		level.addFreshEntity(bomb);
		//? if <= 26.2 {
		/*player.swing(InteractionHand.MAIN_HAND, true);
		*///?} else {
		player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
		//?}
		cloud = new SmokeCloud(player.getUUID(), level, bomb);
		thrownSmokeClouds.add(cloud);
		sendChargesPacket(player);
	}

	private static ItemStack createBombItem() {
		ItemStack stack = new ItemStack(Items.FIREWORK_STAR);
		//? if <= 1.20.3 {
		/*stack.getOrCreateTagElement("Explosion").putIntArray("Colors", new int[]{BOMB_COLOR});
		*///?} else {
		stack.set(DataComponents.FIREWORK_EXPLOSION, new FireworkExplosion(FireworkExplosion.Shape.SMALL_BALL, IntList.of(BOMB_COLOR), IntList.of(), false, false));
		//?}
		return stack;
	}

	public static void tickClouds() {
		thrownSmokeClouds.removeIf(cloud -> {
			cloud.tick();
			return cloud.isFinished();
		});

		var iterator = affectedPlayers.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, Integer> entry = iterator.next();
			int ticksLeft = entry.getValue() - 1;
			if (ticksLeft > 0) {
				entry.setValue(ticksLeft);
				continue;
			}
			iterator.remove();
			sendMuffledPlayers();
			ServerPlayer player = PlayerUtils.getPlayer(entry.getKey());
			if (player == null) continue;
			removeSmokeEffects(player);
		}
	}

	private static void affectPlayer(ServerPlayer player, ServerPlayer owner, int ticksLeft) {
		Integer previous = affectedPlayers.get(player.getUUID());
		if (previous != null && previous >= ticksLeft) {
			return;
		}
		affectedPlayers.put(player.getUUID(),ticksLeft);
		int duration = ticksLeft + EFFECT_EXTRA_TICKS;
		addEffect(player, owner, MobEffects.BLINDNESS, duration,false);
		addEffect(player, owner, MobEffects.NAUSEA, duration, false);
		addEffect(player, owner, MobEffects.HUNGER, duration, false);
		addEffect(player, owner, EffectRegistry.STICKY_FEET, duration, true);
		if (previous == null) {
			sendMuffledPlayers();
		}
	}

	private static void sendMuffledPlayers() {
		SimplePackets.SMOKE_SCREEN_MUFFLED.sendToAllClients(affectedPlayers.keySet().stream().map(UUID::toString).toList()); // SVC effects
	}

	//? if <= 1.20.3 {
	/*private static void addEffect(ServerPlayer player, @Nullable ServerPlayer owner, MobEffect effect, int duration, boolean visible) {
	*///?} else {
	private static void addEffect(ServerPlayer player, @Nullable ServerPlayer owner, Holder<MobEffect> effect, int duration, boolean visible) {
	//?}
		MobEffectInstance current = player.getEffect(effect);
		if (current != null && (current.getAmplifier() > 0 || !current.endsWithin(duration - 1))) return;
		player.addEffect(new MobEffectInstance(effect, duration, 0, visible, visible, visible), owner);
	}

	public static void removeSmokeEffects(ServerPlayer player) {
		removeEffect(player, MobEffects.BLINDNESS);
		removeEffect(player, MobEffects.NAUSEA);
		removeEffect(player, MobEffects.HUNGER);
		removeEffect(player, EffectRegistry.STICKY_FEET);
	}

	//? if <= 1.20.3 {
	/*private static void removeEffect(ServerPlayer player, MobEffect effect) {
	*///?} else {
	private static void removeEffect(ServerPlayer player, Holder<MobEffect> effect) {
	//?}
		MobEffectInstance current = player.getEffect(effect);
		if (current != null && current.getAmplifier() == 0 && current.endsWithin(EFFECT_EXTRA_TICKS + 1)) {
			player.removeEffect(effect);
		}
	}

	private static class SmokeCloud {
		private final UUID ownerUUID;
		private final ServerLevel level;
		@Nullable
		private Snowball bomb;
		private Vec3 pos;
		private int flightTicks;
		private int ticksLeft = SMOKE_TICKS.get();

		private SmokeCloud(UUID ownerUUID, ServerLevel level, Snowball bomb) {
			this.ownerUUID = ownerUUID;
			this.level = level;
			this.bomb = bomb;
		}

		private boolean isFinished() {
			return bomb == null && ticksLeft <= 0;
		}

		private void tick() {
			if (level.getServer().getLevel(level.dimension()) != level) {
				bomb = null;
				ticksLeft = 0;
				return;
			}

			if (bomb != null) {
				flightTicks++;
				if (bomb.isRemoved() || flightTicks >= MAX_FLIGHT_TICKS) {
					popBomb();
				}
				return;
			}

			if (ticksLeft <= 0) return;
			ticksLeft--;
			level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y + 1.2, pos.z, 30, 2.2, 1.2, 2.2, 0.02);
			ServerPlayer owner = PlayerUtils.getPlayer(ownerUUID);
			double radius = RADIUS.get();
			for (ServerPlayer player : level.players()) {
				if (player.getUUID().equals(ownerUUID) || !player.isAlive() || player.isSpectator() || InBetweenManager.isInInBetween(player)) continue;
				if (player.position().distanceToSqr(pos) > radius * radius) continue;
				affectPlayer(player, owner, ticksLeft);
			}
		}

		private void popBomb() {
			if (bomb == null) return;
			pos = bomb.position();
			if (!bomb.isRemoved()) bomb.discard();
			bomb = null;
			ModifiableSound.FINALLIFE_SMOKE_SCREEN.playFromWorld(level, pos.x, pos.y, pos.z, SoundSource.PLAYERS, 0.15f, 1);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y + 1, pos.z, 150, 1.2, 0.8, 1.2, 0.15);
		}
	}
}
