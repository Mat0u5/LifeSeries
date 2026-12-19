package net.mat0u5.lifeseries.registries;

import net.mat0u5.lifeseries.config.modifiable.ModifiableSound;
import net.mat0u5.lifeseries.utils.other.IdentifierHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

//? if > 1.20.3
import net.minecraft.core.Holder;

public class EffectRegistry {
	public static final float STICKY_FEET_JUMP_SPEED_FACTOR = 0.4f;
	public static final float STICKY_FEET_SPEED_FACTOR = 0.15f;
	public static final float STICKY_FEET_JUMP_FACTOR = 0.4f;

	//? if <= 1.20.3 {
	/*public static final MobEffect STICKY_FEET = Registry.register(BuiltInRegistries.MOB_EFFECT, IdentifierHelper.lifeseries("sticky_feet"), new MobEffect(MobEffectCategory.HARMFUL, 0xA9656A) {});
	public static final MobEffect POISON_ATTACK = Registry.register(BuiltInRegistries.MOB_EFFECT, IdentifierHelper.lifeseries("poison_attack"), new MobEffect(MobEffectCategory.BENEFICIAL, 0x87A363) {});
	*///?} else {
	public static final Holder<MobEffect> STICKY_FEET = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, IdentifierHelper.lifeseries("sticky_feet"), new MobEffect(MobEffectCategory.HARMFUL, 0xA9656A) {});
	public static final Holder<MobEffect> POISON_ATTACK = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, IdentifierHelper.lifeseries("poison_attack"), new MobEffect(MobEffectCategory.BENEFICIAL, 0x87A363) {});
	//?}

	public static void registerEffects() {
	}

	public static boolean hasStickyFeet(LivingEntity entity) {
		return entity.hasEffect(STICKY_FEET);
	}

	public static void poisonAttack(Entity attacker, Entity target) {
		if (attacker instanceof LivingEntity livingAttacker && livingAttacker.hasEffect(POISON_ATTACK) && target instanceof LivingEntity livingTarget) {
			livingTarget.addEffect(new MobEffectInstance(MobEffects.POISON, 60), attacker);
			livingTarget.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60), attacker);
		}
	}

	public static boolean preventPlayerInputMovement(LivingEntity entity) {
		return hasStickyFeet(entity) && entity.hasEffect(MobEffects.LEVITATION);
	}

	public static boolean preventAllMovement(LivingEntity entity) {
		MobEffectInstance levitation = entity.getEffect(MobEffects.LEVITATION);
		return levitation != null && levitation.endsWithin(10) && hasStickyFeet(entity);
	}

	public static void tickStickyFeet(LivingEntity entity) {
		if (!(entity.level() instanceof ServerLevel level) || !hasStickyFeet(entity)) return;
		if (entity.tickCount % 5 == 0) {
			level.sendParticles(ParticleTypes.FALLING_HONEY, entity.getX(), entity.getY() + entity.getBbHeight() * 0.25, entity.getZ(), 2, entity.getBbWidth() / 4, entity.getBbHeight() / 8, entity.getBbWidth() / 4, 0);
		}
		if (entity.getRandom().nextInt(5) == 0) {
			ModifiableSound.FINALLIFE_STICKY_FEET.playFromWorld(level, entity.getX(), entity.getY(), entity.getZ(), entity.getSoundSource(), 0.25f, 1);
		}
	}
}
