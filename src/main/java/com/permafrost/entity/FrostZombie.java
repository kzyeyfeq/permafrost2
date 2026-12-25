package com.permafrost.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Морозный зомби (по мотивам Frostbite из ванили 26.4): удары замораживают,
 * горит на солнце как обычный зомби, не превращается в утопленника.
 */
public class FrostZombie extends Zombie {
    public FrostZombie(EntityType<? extends FrostZombie> type, Level level) {
        super(type, level);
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
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }
}
