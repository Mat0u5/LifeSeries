package net.mat0u5.lifeseries.mixin;

import dev.kikugie.fletching_table.annotation.MixinEnvironment;
import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.entity.angrysnowman.AngrySnowman;
import net.mat0u5.lifeseries.entity.snail.Snail;
import net.mat0u5.lifeseries.entity.triviabot.TriviaBot;
import net.mat0u5.lifeseries.registries.EffectRegistry;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.AbilityManager;
import net.mat0u5.lifeseries.seasons.season.finallife.inbetween.ability.abilities.SnailProtectAbility;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.Superpowers;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.SuperpowersWildcard;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.superpower.SuperPunch;
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.superpower.WindCharge;
import net.mat0u5.matlib.utils.world.ItemStackUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.List;

import static net.mat0u5.lifeseries.LifeSeries.blacklist;
import static net.mat0u5.lifeseries.LifeSeries.currentSeason;

//? if >= 1.21.2 {
import net.minecraft.world.entity.monster.creaking.Creaking;
//?}
//? if = 1.21.2 {
/*import java.util.function.DoubleSupplier;
import java.util.function.Predicate;
*///?}
//? if >= 1.21.9 {
import net.mat0u5.lifeseries.seasons.season.wildlife.wildcards.wildcard.superpowers.superpower.AstralProjection;
import net.mat0u5.lifeseries.utils.player.PlayerUtils;
import net.minecraft.world.entity.decoration.Mannequin;
//?}
//? if forge || neoforge {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
*///?}

//? if >= 26.4 {
import net.mat0u5.lifeseries.seasons.season.doublelife.DoubleLife;
import net.mat0u5.lifeseries.seasons.util.WatcherManager;
import static net.mat0u5.lifeseries.LifeSeries.currentSeason;
//?}

@Mixin(value = LivingEntity.class, priority = 1)
@MixinEnvironment(type = MixinEnvironment.Env.MAIN)
public abstract class LivingEntityMixin {

    /**
     * In {@link PlayerMixin} for <= 26.3
     */
    //? if >= 26.4 {
    @Inject(method = "canHealNaturally", at = @At("HEAD"), cancellable = true)
    private void canFoodHeal(CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        if (currentSeason instanceof DoubleLife doubleLife && (Object) this instanceof ServerPlayer serverPlayer)  {
            if (WatcherManager.isWatcher(serverPlayer)) return;
            doubleLife.canFoodHeal(serverPlayer, cir);
        }
    }
    //?}

    //? if <= 1.21 {
    /*@Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    public void hurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
     *///?} else {
    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    public void hurtServer(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
    //?}
        if (LifeSeries.isClientOrDisabled()) return;

        LivingEntity entity = (LivingEntity) (Object) this;
        //? if >= 1.21.2 {
        if (entity instanceof Creaking creaking) {
            creaking.hurtTime = 20;
        }
        //?}

        //? if >= 1.21 {
        ItemStack weapon = source.getWeaponItem();
        if (amount <= WindCharge.MAX_MACE_DAMAGE.get()) return;
        if (weapon == null) return;
        if (weapon.isEmpty()) return;
        if (!weapon.is(Items.MACE)) return;
        if (!ItemStackUtils.hasCustomComponentEntry(weapon, "WindChargeSuperpower")) return;
        //? if <= 1.21 {
        /*cir.setReturnValue(entity.hurt(source, WindCharge.MAX_MACE_DAMAGE.get()));
        *///?} else
        cir.setReturnValue(entity.hurtServer(level, source, WindCharge.MAX_MACE_DAMAGE.get()));
        //?}
    }

    //? if <= 1.21 {
    /*@ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float abilityDamage(float amount, DamageSource source, float originalAmount) {
    *///?} else {
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float abilityDamage(float amount, ServerLevel level, DamageSource source, float originalAmount) {
    //?}
        if (LifeSeries.isClientOrDisabled()) return amount;
        if (!((Object) this instanceof ServerPlayer player)) return amount;
        return AbilityManager.modifyDamage(player, source, amount);
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"), cancellable = true)
    private void ignoreArmor(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (LifeSeries.isClientOrDisabled() || !((Object) this instanceof ServerPlayer)) return;
        if (SnailProtectAbility.ignoresArmor(source)) cir.setReturnValue(amount);
    }

    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
    private void capDamage(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (LifeSeries.isClientOrDisabled() || !((Object) this instanceof ServerPlayer)) return;
        cir.setReturnValue(AbilityManager.capDamageAfterArmor(source, cir.getReturnValue()));
    }

    //? if = 1.21.2 {
    /*@Inject(method = "isLookingAtMe", at = @At("HEAD"), cancellable = true)
    public void isEntityLookingAtMe(LivingEntity entity, double d, boolean bl, boolean visualShape
            , Predicate<LivingEntity> predicate, DoubleSupplier[] entityYChecks, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity me = (LivingEntity) (Object) this;
        if (me instanceof Creaking creaking) {
            if (creaking.isAlliedTo(entity)) cir.setReturnValue(false);
        }
    }
    *///?}

    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    public MobEffectInstance clampStatusEffect(MobEffectInstance value) {
        if (LifeSeries.isClientOrDisabled()) return value;

        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof ServerPlayer) {
            if (blacklist.getClampedEffects().contains(value.getEffect()) && value instanceof MobEffectInstanceAccessor accessor) {
                accessor.ls$setAmplifier(0);
            }
        }

        return value;
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    public void addStatusEffect(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.isClientOrDisabled()) return;
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof ServerPlayer) {
            if (!effect.isAmbient() && !effect.showIcon() && !effect.isVisible()) return;
            if (blacklist.getBannedEffects().contains(effect.getEffect())) {
                cir.setReturnValue(false);
                //? if <= 1.21 {
                /*entity.onEffectRemoved(effect);
                *///?} else {
                entity.onEffectsRemoved(List.of(effect));
                //?}
            }
        }
    }

    /*
        Superpowers
     */

    @Unique
    private DamageSource ls$lastDamageSource;


    //? if <= 1.21 {
    /*@Inject(method = "hurt", at = @At("HEAD"))
    private void captureDamageSource(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        this.ls$lastDamageSource = source;
    }
    *///?} else {
    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void captureDamageSource(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        this.ls$lastDamageSource = source;
    }
    //?}


    //? if <= 1.21 {
    /*@ModifyArg(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"), index = 0)
    *///?} else if <= 26.1 {
    /*@ModifyArg(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"), index = 0)
    *///?} else {
    @ModifyArg(method = "dealDefaultKnockback", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDDLnet/minecraft/world/damagesource/DamageSource;F)V"), index = 0)
    //?}
    private double modifyKnockback(double strength) {
        if (LifeSeries.isClientOrDisabled()) return strength;
        if (ls$lastDamageSource == null) return strength;

        DamageSource source = ls$lastDamageSource;

        if (source.getEntity() instanceof AngrySnowman) {
            return 3;
        }

        if (source.getEntity() instanceof ServerPlayer attacker &&
                source.type() == attacker.damageSources().playerAttack(attacker).type() &&
                SuperpowersWildcard.hasActivatedPower(attacker, Superpowers.SUPER_PUNCH)) {
            return SuperPunch.KNOCKBACK_STRENGTH.get();
        }
        return strength;
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("HEAD"))
    private void stopFakeTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (LifeSeries.modDisabled()) return;
        LivingEntity entity = (LivingEntity) (Object) this;
        if (ItemStackUtils.hasCustomComponentEntry(entity.getMainHandItem(), "FakeTotem")) {
            entity.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        if (ItemStackUtils.hasCustomComponentEntry(entity.getOffhandItem(), "FakeTotem")) {
            entity.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }
    }


    //? if >= 1.21.9 {
    @Inject(method = "tick", at = @At("HEAD"))
    public void tickMannequin(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Mannequin mannequin && mannequin instanceof MannequinAccessor mannequinAccessor && mannequin.tickCount < 0) {
            if (entity.tickCount % 20 == 0) {
                boolean triggered = false;
                ServerPlayer player = PlayerUtils.getPlayer(mannequinAccessor.ls$getMannequinProfile().partialProfile().id());
                if (player != null) {
                    if (SuperpowersWildcard.hasActivatedPower(player, Superpowers.ASTRAL_PROJECTION)) {
                        if (SuperpowersWildcard.getSuperpowerInstance(player) instanceof AstralProjection projection) {
                            projection.clone = mannequin;
                            triggered = true;
                        }
                    }
                }
                if (!triggered) {
                    entity.discard();
                }
            }
        }
    }
    @Inject(method = "hurtServer", at = @At("HEAD"))
    public void damageMannequin(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Mannequin mannequin && mannequin instanceof MannequinAccessor mannequinAccessor && mannequin.tickCount < 0) {
            ServerPlayer player = PlayerUtils.getPlayer(mannequinAccessor.ls$getMannequinProfile().partialProfile().id());
            if (player != null) {
                if (SuperpowersWildcard.hasActivatedPower(player, Superpowers.ASTRAL_PROJECTION)) {
                    if (SuperpowersWildcard.getSuperpowerInstance(player) instanceof AstralProjection projection) {
                        projection.onDamageClone(level, source, amount);
                    }
                }
            }
        }
    }
    //?}

//? if forge || neoforge {
    /*//? if <= 1.21 {
    /^@Redirect(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"))
    ^///?} else {
    @Redirect(method = "travelInAir", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"))
    //?}
    private float noSpecialFriction(BlockState instance, LevelReader levelReader, BlockPos blockPos, Entity thisEntity) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Snail || entity instanceof TriviaBot) {
            return 0.6F;
        }
        return instance.getFriction(levelReader, blockPos, thisEntity);
    }
*///?} else {
    //? if <= 1.21 {
    /*@Redirect(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
    *///?} else {
    @Redirect(method = "travelInAir", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
    //?}
    private float noSpecialFriction(Block instance) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Snail || entity instanceof TriviaBot) {
            return 0.6F;
        }
        return instance.getFriction();
    }
//?}

    @Unique
    private boolean ls$jumping;

    @Inject(method = "getBlockSpeedFactor", at = @At("RETURN"), cancellable = true)
    private void stickyFeetSpeed(CallbackInfoReturnable<Float> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if ( EffectRegistry.hasStickyFeet(entity)) {
            if (entity.onGround()) {
                cir.setReturnValue(Math.min(cir.getReturnValue(), EffectRegistry.STICKY_FEET_SPEED_FACTOR));
                return;
            }
            if (ls$jumping) {
                cir.setReturnValue(Math.min(cir.getReturnValue(), EffectRegistry.STICKY_FEET_JUMP_SPEED_FACTOR));
                return;
            }
        }
    }

    @ModifyVariable(method = "travel", at = @At("HEAD"), argsOnly = true)
    private Vec3 preventTravel(Vec3 input) {
        return EffectRegistry.preventPlayerInputMovement((LivingEntity) (Object) this) ? Vec3.ZERO : input;
    }

    @Inject(method = "travel", at = @At("HEAD"))
    private void preventAllMovement(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (EffectRegistry.preventAllMovement(entity)) {
            entity.setDeltaMovement(Vec3.ZERO);
        }
        else if (EffectRegistry.preventPlayerInputMovement(entity)) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(0, 1, 0));
        }
    }

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void stickyFeetJump(CallbackInfo ci) {
        ls$jumping = true;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void stickyFeetEffects(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.onGround()) ls$jumping = false;
        EffectRegistry.tickStickyFeet(entity);
    }

    //? if <= 26.2 {
    /*@ModifyArg(method = "handleEquipmentChanges", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ClientboundSetEquipmentPacket;<init>(ILjava/util/List;)V"), index = 1)
    *///?} else {
    @ModifyArg(method = "updatePlayersWithNewEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ClientboundSetEquipmentPacket;<init>(ILjava/util/List;)V"), index = 1)
    //?}
    private List<Pair<EquipmentSlot, ItemStack>> hideEquipmentChanges(List<Pair<EquipmentSlot, ItemStack>> equipment) {
        return currentSeason.filterVisibleEquipment((LivingEntity) (Object) this, equipment);
    }
}
