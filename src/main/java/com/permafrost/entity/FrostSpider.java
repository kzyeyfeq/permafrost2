package com.permafrost.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Ледяной паук: ведёт себя как обычный, но с шансом 25% замирает на секунду, плетёт под собой паутину
 * и делает рывок вдвое быстрее и дальше обычного прыжка.
 */
public class FrostSpider extends Spider {

    public FrostSpider(EntityType<? extends FrostSpider> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new WebLungeGoal(this));
    }

    private static class WebLungeGoal extends Goal {
        private final FrostSpider spider;
        private int cooldown = 30;
        private int windup;
        private int flight;

        WebLungeGoal(FrostSpider spider) {
            this.spider = spider;
            setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = spider.getTarget();
            if (target == null || !target.isAlive() || !spider.isOnGround()) return false;
            double distance = spider.distanceTo(target);
            if (distance < 2.5D || distance > 8.0D) return false;
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            cooldown = 30;
            return spider.getRandom().nextFloat() < 0.25F;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = spider.getTarget();
            if (target == null || !target.isAlive()) return false;
            return windup > 0 || (flight < 25 && !(flight > 5 && spider.isOnGround()));
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            windup = 20;
            flight = 0;
            spider.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = spider.getTarget();
            if (target == null) return;
            spider.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (windup > 0) {
                windup--;
                spider.getNavigation().stop();
                spider.setDeltaMovement(0.0D, spider.getDeltaMovement().y, 0.0D);
                if (spider.level instanceof ServerLevel level && windup % 3 == 0) {
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBWEB.defaultBlockState()),
                            spider.getX(), spider.getY() + 0.3D, spider.getZ(), 8, 0.5D, 0.2D, 0.5D, 0.05D);
                    level.sendParticles(ParticleTypes.SNOWFLAKE,
                            spider.getX(), spider.getY() + 0.6D, spider.getZ(), 4, 0.5D, 0.3D, 0.5D, 0.02D);
                }
                if (windup == 0) {
                    spinWebAndLunge(target);
                }
                return;
            }
            flight++;
            if (spider.getBoundingBox().inflate(0.2D).intersects(target.getBoundingBox())) {
                spider.doHurtTarget(target);
                flight = 25;
            }
        }

        private void spinWebAndLunge(LivingEntity target) {
            BlockPos pos = spider.blockPosition();
            if (spider.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                    && spider.level.getBlockState(pos).getMaterial().isReplaceable()
                    && spider.level.getFluidState(pos).isEmpty()) {
                spider.level.setBlock(pos, Blocks.COBWEB.defaultBlockState(), 3);
            }
            Vec3 direction = new Vec3(target.getX() - spider.getX(), 0.0D, target.getZ() - spider.getZ()).normalize();
            spider.setDeltaMovement(direction.x * 0.85D, 0.55D, direction.z * 0.85D);
            spider.playSound(SoundEvents.SPIDER_AMBIENT, 1.0F, 1.4F);
        }
    }
}
