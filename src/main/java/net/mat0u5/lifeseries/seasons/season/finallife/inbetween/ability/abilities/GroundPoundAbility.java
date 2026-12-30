package net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities;

import com.mojang.math.Transformation;
import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.mixin.BlockDisplayAccessor;
import net.mat0u5.lifeseries.mixin.DisplayAccessor;
import net.mat0u5.lifeseries.registries.EffectRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.FinalLifeConfig;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.InBetweenManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.Abilities;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.template.ChargeAbility;
import net.mat0u5.lifeseries.utils.interfaces.IPlayer;
import net.mat0u5.lifeseries.utils.other.TaskScheduler;
import net.mat0u5.matlib.config.entry.ConfigRef;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

//? if <= 26.1 {
/*import net.minecraft.world.entity.EntityType;
*///?} else {
import net.minecraft.world.entity.EntityTypes;
//?}

public class GroundPoundAbility extends ChargeAbility {
	public static final ConfigRef<Integer> RECHARGE_TICKS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_GROUND_POUND_RECHARGE_TICKS);
	public static final double SLAM_SPEED = 1.3;
	public static final ConfigRef<Double> RADIUS = ConfigRef.of(() -> FinalLifeConfig.get().ABILITY_GROUND_POUND_RADIUS);
	public static final int LEVITATION_TICKS = 60;
	public static final int STICKY_FEET_TICKS = 60;
	public static final double DAMAGE_HEIGHT = 5;
	public static final float DAMAGE = 4;
	public static final String BLOCK_DISPLAY_WAVE_TAG = "lifeseries_ground_pound";
	public static final double WAVE_SPEED = 0.5; // Blocks/tick
	public static final float WAVE_HEIGHT = 0.5f;
	public static final int WAVE_MOVE_TICKS = 3;

	private boolean performingPound;
	private double poundStartY;

	public GroundPoundAbility() {
		super(Abilities.GROUND_POUND, RECHARGE_TICKS, 1);
	}

	@Override
	protected boolean isInUse() {
		// Do not start recharging before landing
		return performingPound;
	}

	@Override
	public boolean hasKeyTrigger() {
		return true;
	}

	@Override
	public void trigger(ServerPlayer player) {
		if (isInUse() || player.onGround() || InBetweenManager.isInInBetween(player) || player.isPassenger() || player.isInWater() || player.getAbilities().flying || !useCharge(player)) {
			sendChargesPacket(player);
			return;
		}
		performingPound = true;
		poundStartY = player.getY();
		player.setDeltaMovement(0, -SLAM_SPEED, 0);
		//? if <= 26.2 {
		/*player.hurtMarked = true;
		*///?} else {
		player.syncVelocity = true;
		//?}
	}

	@Override
	public void tick() {
		if (performingPound) {
			tickPound();
		}
		super.tick();
	}

	private void tickPound() {
		ServerPlayer player = getPlayer();
		if (player == null || !player.isAlive() || player.isSpectator() || player.isPassenger() || player.isInWater() || player.getAbilities().flying || player.isFallFlying() || player.onClimbable()) {
			performingPound = false;
			return;
		}
		if (player.onGround()) {
			performingPound = false;
			slamGround(player);
		}
	}

	private void slamGround(ServerPlayer player) {
		ServerLevel level = ((IPlayer) player).ls$getServerLevel();
		player.resetFallDistance();
		playSound(player, ModifiableSound.FINALLIFE_GROUND_POUND, 1, 0.75f);
		level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.5, player.getZ(), 6, 1.5, 0.2, 1.5, 0);
		//? if >= 1.20.5
		level.levelEvent(2013, player.getOnPos(), 750);
		double radius = RADIUS.get();
		makeBlockWave(level, player.getOnPos(), radius);

		DamageSource damageSource = level.damageSources().playerAttack(player);
		boolean shouldDealDamage = poundStartY - player.getY() >= DAMAGE_HEIGHT;
		for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), other -> other != player && other.isAlive() && !other.isSpectator() && other.distanceToSqr(player) <= radius * radius)) {
			if (shouldDealDamage) {
				//? if <= 1.21 {
				/*other.hurt(damageSource, DAMAGE);
				*///?} else {
				other.hurtServer(level, damageSource, DAMAGE);
				//?}
			}
			other.addEffect(new MobEffectInstance(MobEffects.LEVITATION, LEVITATION_TICKS, 0, true, false, false), player);
			other.addEffect(new MobEffectInstance(EffectRegistry.STICKY_FEET, STICKY_FEET_TICKS, 0, true, true, true), player);
		}
	}

	@Override
	public boolean preventDamage(DamageSource source, float amount) {
		return performingPound && source.is(DamageTypeTags.IS_FALL);
	}

	private static void makeBlockWave(ServerLevel level, BlockPos centerPos, double radius) {
		int blockRadius = Mth.ceil(radius);
		for (int x = -blockRadius; x <= blockRadius; x++) {
			for (int z = -blockRadius; z <= blockRadius; z++) {
				double distance = Math.sqrt(x * x + z * z);
				if (distance > radius) continue;
				BlockPos topBlock = findTopBlock(level, centerPos.offset(x, 0, z));
				if (topBlock == null) continue;
				int delay = (int) Math.round(distance / WAVE_SPEED);
				boolean moveBlockBelow = !level.getBlockState(topBlock).isCollisionShapeFullBlock(level, topBlock); // Makes full blocks below the main non-full blocks move with them - eg snow layers.
				Runnable raise = () -> {
					createBlockCopyAndRaise(level, topBlock, topBlock);
					if (moveBlockBelow) createBlockCopyAndRaise(level, topBlock.below(), topBlock);
				};
				if (delay == 0) raise.run(); // Center rises on the slam tick
				else TaskScheduler.schedulePriorityTask(delay, raise);
			}
		}
	}

	private static BlockPos findTopBlock(ServerLevel level, BlockPos pos) {
		for (int y = 2; y >= -2; y--) {
			BlockPos check = pos.above(y);
			if (!level.getBlockState(check).isAir() && level.getBlockState(check.above()).isAir()) {
				return check;
			}
		}
		return null;
	}

	private static void createBlockCopyAndRaise(ServerLevel level, BlockPos pos, BlockPos top) {
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || state.hasBlockEntity() || state.getRenderShape() != RenderShape.MODEL || !state.getFluidState().isEmpty()) return;
		float offset = pos.getY() - top.getY() - 1;
		Display.BlockDisplay display = new Display.BlockDisplay(EntityTypes.BLOCK_DISPLAY, level);
		((BlockDisplayAccessor) display).ls$setBlockState(state);
		DisplayAccessor accessor = (DisplayAccessor) display;
		accessor.ls$setTransformationInterpolationDuration(WAVE_MOVE_TICKS);
		accessor.ls$setTransformation(waveTransformation(offset));
		display.setPos(top.getX(), top.getY() + 1, top.getZ());
		display.addTag(BLOCK_DISPLAY_WAVE_TAG);
		level.addFreshEntity(display);
		boolean hideRealBlock = pos.equals(top) && !state.isCollisionShapeFullBlock(level, pos);
		if (hideRealBlock) {
			sendFakeBlockAtPos(level, pos, Blocks.AIR.defaultBlockState());
		}
		TaskScheduler.schedulePriorityTask(1, () -> moveWaveBlock(display, offset + WAVE_HEIGHT));
		TaskScheduler.schedulePriorityTask(1 + WAVE_MOVE_TICKS, () -> moveWaveBlock(display, offset));
		TaskScheduler.schedulePriorityTask(2 + 2 * WAVE_MOVE_TICKS, () -> {
			display.discard();
			if (hideRealBlock) {
				sendFakeBlockAtPos(level, pos, level.getBlockState(pos));
			}
		});
	}

	private static void moveWaveBlock(Display display, float y) {
		DisplayAccessor accessor = (DisplayAccessor) display;
		accessor.ls$setTransformation(waveTransformation(y));
		accessor.ls$setTransformationInterpolationDelay(0);
	}

	// Makes the blocks very slightly smaller in X-Z so that they dont zfight
	private static Transformation waveTransformation(float y) {
		return new Transformation(new Vector3f(0.001f, y - 0.002f, 0.001f), new Quaternionf(), new Vector3f(0.998f, 1, 0.998f), new Quaternionf());
	}

	private static void sendFakeBlockAtPos(ServerLevel level, BlockPos pos, BlockState state) {
		ClientboundBlockUpdatePacket packet = new ClientboundBlockUpdatePacket(pos, state);
		for (ServerPlayer player : level.players()) {
			player.connection.send(packet);
		}
	}
}
