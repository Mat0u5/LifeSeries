package net.mat0u5.lifeseries.seasons.season.finallife.inbetween;

import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.InBetweenChoice;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.InBetweenChoiceManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.particle.InBetweenParticles;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.sound.InBetweenSounds;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.trivia.InBetweenTriviaManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.window.InBetweenWindowManager;
import net.mat0u5.matlib.utils.world.LevelUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenBuilder.Slice;


public class InBetweenInstance {
	public static final int FINAL_DEATH = -1;

	public final int inBetweenSlot;
	public final UUID playerUUID;
	public final int deathNumber;
	public int triviaTicks = -1; // Time since trivia intro
	@Nullable
	public Vec3 triviaPos = null; // Picked once the lights turn on
	public boolean finished = false;
	public int age = 0;
	public int loadedTicks = -1; // Time since the client finished loading
	@Nullable
	private Vec3 lastSafePos;
	public ServerLevel level;
	public final InBetweenParticles particleManager;
	public final InBetweenChoiceManager choiceManager;
	public final InBetweenWindowManager windowManager;
	public final InBetweenSounds soundManager;
	public final InBetweenBuilder inBetweenBuilder;


	private InBetweenInstance(int inBetweenSlot, ServerPlayer player, ServerLevel level, int deathNumber, List<InBetweenChoice> choices, List<Slice> slices) {
		this.particleManager = new InBetweenParticles(this);
		this.choiceManager = new InBetweenChoiceManager(this, choices);
		this.windowManager = new InBetweenWindowManager(player, deathNumber);
		this.soundManager = new InBetweenSounds(this);
		this.inBetweenBuilder = new InBetweenBuilder(this, slices, inBetweenSlot, level);
		this.inBetweenSlot = inBetweenSlot;
		this.playerUUID = player.getUUID();
		this.deathNumber = deathNumber;
		this.level = level;
		if (hasTrivia() && InBetweenTriviaManager.wasDone(playerUUID, deathNumber)) triviaTicks = InBetweenTriviaManager.FIREWORK_FACE;
	}

	@Nullable
	public static InBetweenInstance create(int slot, ServerPlayer player, ServerLevel level, int deathNumber, List<InBetweenChoice> choices) {
		List<Slice> slices = InBetweenBuilder.loadStructureSlices(level, InBetweenBuilder.STRUCTURE_PREFIX);
		if (slices.isEmpty()) slices = InBetweenBuilder.loadStructureSlices(level, InBetweenBuilder.DEFAULT_STRUCTURE_PREFIX);
		if (slices.isEmpty()) return null;
		return new InBetweenInstance(slot, player, level, deathNumber, choices, slices);
	}

	public void destroy() {
		InBetweenTriviaManager.onInstanceDestroyed(this);
		choiceManager.destroy();
		inBetweenBuilder.removeEntities();
		inBetweenBuilder.clearRegion();
	}

	public boolean hasTrivia() {
		return InBetweenTriviaManager.hasTrivia(deathNumber);
	}

	public boolean isFinalDeath() {
		return deathNumber == FINAL_DEATH;
	}

	public Vec3 getSpawnPos() {
		return inBetweenBuilder.spawnPos;
	}

	public float getSpawnYaw() {
		return inBetweenBuilder.spawnYaw;
	}

	public List<ItemStack> collectDroppedItems() {
		List<ItemStack> result = new ArrayList<>();
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, inBetweenBuilder.getRegion())) {
			if (!item.getItem().isEmpty()) result.add(item.getItem().copy());
			item.discard();
		}
		return result;
	}

	private void removeOldItems() {
		level.getEntitiesOfClass(ItemEntity.class, inBetweenBuilder.getRegion(), item -> item.getAge() > age).forEach(ItemEntity::discard);
	}

	public void tick(ServerPlayer player) {
		if (finished) return;
		if (age % 100 == 0) inBetweenBuilder.keepChunksLoaded();
		age++;
		if (age % 10 == 0) removeOldItems();
		if (loadedTicks >= 0) loadedTicks++;
		for (ServerPlayer target : InBetweenManager.withSoulmate(player)) {
			forceInBounds(target);
			particleManager.tick(target);
		}
		if (isFinalDeath()) {
			InBetweenFinalDeath.tick(player, this);
			return;
		}
		choiceManager.tick(player, age);
		if (finished) return; // choice manager can change this, needs to be checked again.
		soundManager.tick(player);
		InBetweenTriviaManager.tick(player, this);
	}

	public void forceInBounds(ServerPlayer player) {
		if (player.isCreative() || player.isSpectator()) return;
		Vec3 pos = player.position();
		if (!inBetweenBuilder.isInsideBounds(pos)) {
			if (player.isFallFlying()) player.stopFallFlying();
			player.setDeltaMovement(Vec3.ZERO);
			player.resetFallDistance();
			Vec3 target = lastSafePos != null && inBetweenBuilder.isInsideBounds(lastSafePos) ? lastSafePos : inBetweenBuilder.spawnPos;
			LevelUtils.teleport(player, level, target, player.getYRot(), player.getXRot());
			return;
		}
		if (player.onGround()) {
			lastSafePos = pos;
		}
	}
}
