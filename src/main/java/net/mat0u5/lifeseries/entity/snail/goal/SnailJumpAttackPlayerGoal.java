package net.mat0u5.lifeseries.entity.snail.goal;

import net.mat0u5.lifeseries.entity.snail.Snail;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public final class SnailJumpAttackPlayerGoal extends Goal {

    @NotNull
    private final Snail mob;
    @NotNull
    private Vec3 previousTargetPosition = Vec3.ZERO;
    private static final int COMMIT_TO_JUMP_COOLDOWN = 8;
    private int attackCooldown = Snail.JUMP_COOLDOWN_SHORT;
    private int attackCooldown2 = 0;
    private static final Random rnd = new Random();

    public SnailJumpAttackPlayerGoal(@NotNull Snail mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        if (mob.level().isClientSide()) return false;
        if (!mob.serverData.shouldPathfind()) return false;
        if (mob.isPaused()) return false;
        if (mob.serverData.dontAttackFor > 0) {
            return false;
        }

        if (mob.isSnailGliding() || mob.isSnailMining()) {
            return false;
        }

        Entity boundEntity = mob.serverData.getBoundEntity();
        if (boundEntity == null) {
            return false;
        }

        if (mob.isSnailAttacking()) {
            return true;
        }

        double distanceToTarget = mob.distanceToSqr(boundEntity);
        if (distanceToTarget > mob.serverData.getJumpRangeSquared()) {
            return false;
        }

        return mob.hasLineOfSight(boundEntity);
    }

    @Override
    public boolean canContinueToUse() {
        if (!mob.serverData.shouldPathfind()) return false;

        if (attackCooldown2 > 0) {
            attackCooldown2--;
            return false;
        }

        if (attackCooldown <= COMMIT_TO_JUMP_COOLDOWN) {
            return true;
        }

        Entity boundEntity = mob.serverData.getBoundEntity();
        if (boundEntity == null) {
            return false;
        }

        if (mob.distanceToSqr(boundEntity) > mob.serverData.getJumpRangeSquared()) {
            return false;
        }

        return mob.hasLineOfSight(boundEntity);
    }

    @Override
    public void start() {
        Entity boundEntity = mob.serverData.getBoundEntity();
        if (boundEntity != null) {
            this.previousTargetPosition = boundEntity.position();
        }
        this.attackCooldown = Snail.JUMP_COOLDOWN_SHORT;
    }

    @Override
    public void stop() {
        this.attackCooldown = Snail.JUMP_COOLDOWN_SHORT;
        this.previousTargetPosition = Vec3.ZERO;
        mob.setSnailAttacking(false);
    }

    @Override
    public void tick() {
        if (attackCooldown2 > 0) {
            attackCooldown2--;
            return;
        }
        mob.setSnailAttacking(true);

        Entity boundEntity = mob.serverData.getBoundEntity();
        mob.standStill = boundEntity != null && shouldStandStill(boundEntity);
        if (attackCooldown > 0) {
            attackCooldown--;
        }
        if (attackCooldown == COMMIT_TO_JUMP_COOLDOWN) {
            mob.sounds.playAttackSound();
        }
        if (attackCooldown <= 0) {
            jumpAttackPlayer();
        }

        if (boundEntity != null) {
            this.previousTargetPosition = boundEntity.position();
            mob.lookAt(boundEntity, 15, 15);
        }
    }

    private boolean shouldStandStill(Entity target) {
        boolean isTooFar = mob.distanceToSqr(target) > mob.serverData.getJumpRangeSquared() * 0.75;
        double previousDistance = previousTargetPosition.subtract(mob.position()).horizontalDistance();
        double distance = target.position().subtract(mob.position()).horizontalDistance();
        boolean isRunningAway = distance - previousDistance > 0.3;
        return !isTooFar && !isRunningAway;
    }

    private void jumpAttackPlayer() {
        Entity boundEntity = mob.serverData.getBoundEntity();
        if (boundEntity == null) {
            return;
        }

        this.attackCooldown = Snail.JUMP_COOLDOWN_SHORT;
        this.attackCooldown2 = Snail.JUMP_COOLDOWN_LONG;
        mob.setSnailAttacking(false);

        Vec3 mobVelocity = mob.getDeltaMovement();
        Vec3 relativeTargetPos = new Vec3(
                previousTargetPosition.x() - mob.getX(),
                previousTargetPosition.y() - mob.getY(),
                previousTargetPosition.z() - mob.getZ()
        );

        if (rnd.nextInt(2) == 0) {
            //Harder attack variant
            relativeTargetPos = new Vec3(
                    boundEntity.getX() - mob.getX(),
                    boundEntity.getY() - mob.getY(),
                    boundEntity.getZ() - mob.getZ()
            );
        }

        if (rnd.nextInt(4) == 0) {
            //EVEN harder attack variant
            Vec3 targetVelocity = boundEntity.position().subtract(previousTargetPosition);
            relativeTargetPos = relativeTargetPos.add(targetVelocity.scale(3));
        }

        Vec3 attackVector = mobVelocity;
        if (relativeTargetPos.lengthSqr() > 0.0001) {
            attackVector = relativeTargetPos.normalize().scale(mob.serverData.isNerfed() ? 0.8 : 1);
        }
        if (mob.isSnailFlying()) attackVector = attackVector.scale(0.5);
        double addY = 0.5 + mob.distanceToSqr(boundEntity) / mob.serverData.getJumpRangeSquared();
        mob.setDeltaMovement(attackVector.x, attackVector.y + addY, attackVector.z);
    }
}