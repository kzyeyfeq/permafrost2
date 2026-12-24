package com.permafrost.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;

/**
 * Морозный зомби (по поведению Frostbite из ванили 26.4): удары замораживают, часть зомби кидает
 * ледяные шарики на расстоянии, горит на солнце как обычный зомби, не превращается в утопленника.
 */
public class FrostZombie extends Zombie {
    private boolean throwsBalls;
    private int throwCooldown = 40;

    public FrostZombie(EntityType<? extends FrostZombie> type, Level level) {
        super(type, level);
        this.throwsBalls = level.random.nextFloat() < 0.35F;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            freeze(living, 140);
        }
        return hit;
    }

    /** Накладывает замерзание, как рыхлый снег (кожаная броня защищает). */
    public static void freeze(LivingEntity living, int ticks) {
        if (!living.canFreeze()) return;
        int max = living.getTicksRequiredToFreeze() + 60;
        living.setTicksFrozen(Math.min(max, living.getTicksFrozen() + ticks));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level.isClientSide || !throwsBalls || !isAlive()) return;
        if (throwCooldown > 0) {
            throwCooldown--;
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;
        double distance = distanceTo(target);
        if (distance < 4.0D || distance > 14.0D || !hasLineOfSight(target)) return;

        IceBallEntity ball = new IceBallEntity(level, this);
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double dy = target.getY(0.6D) - ball.getY() + Math.sqrt(dx * dx + dz * dz) * 0.12D;
        ball.shoot(dx, dy, dz, 1.1F, 6.0F);
        level.addFreshEntity(ball);
        playSound(SoundEvents.SNOWBALL_THROW, 1.0F, 0.7F);
        throwCooldown = 60;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("ThrowsBalls", throwsBalls);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ThrowsBalls")) throwsBalls = tag.getBoolean("ThrowsBalls");
    }
}
