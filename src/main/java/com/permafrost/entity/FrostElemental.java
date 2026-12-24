package com.permafrost.entity;

import com.permafrost.config.PermafrostConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Элементаль мерзлоты: левитирующий кристалл. Таранит игрока (бьёт касанием только во время тарана,
 * сердцевина красная) или отлетает и стреляет медленной ледяной сферой (сердцевина синяя).
 * Нежить: на солнце с него капает вода, и он гибнет. Появляется только на льду.
 */
public class FrostElemental extends Monster {
    public static final int IDLE = 0;
    public static final int WINDUP = 1;
    public static final int RAMMING = 2;
    public static final int SHOOTING = 3;
    public static final int RETREAT = 4;

    private static final EntityDataAccessor<Integer> STATE =
            SynchedEntityData.defineId(FrostElemental.class, EntityDataSerializers.INT);

    private int timer;
    private Vec3 ramDirection = Vec3.ZERO;

    public FrostElemental(EntityType<? extends FrostElemental> type, Level level) {
        super(type, level);
        setNoGravity(true);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 26.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 4.0D);
    }

    /** Появляется только на блоках льда, в темноте (как монстр). */
    public static boolean checkSpawnRules(EntityType<FrostElemental> type, ServerLevelAccessor level,
                                          MobSpawnType reason, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean onIce = below.is(Blocks.ICE) || below.is(Blocks.PACKED_ICE) || below.is(Blocks.BLUE_ICE);
        return onIce && level.getDifficulty() != Difficulty.PEACEFUL
                && Monster.isDarkEnoughToSpawn(level, pos, random);
    }

    public int getState() {
        return entityData.get(STATE);
    }

    private void setState(int state) {
        entityData.set(STATE, state);
        timer = 0;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STATE, IDLE);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            if (getState() != IDLE) setState(IDLE);
            double bob = Math.sin(tickCount * 0.08D) * 0.01D;
            setDeltaMovement(getDeltaMovement().scale(0.85D).add(0.0D, bob, 0.0D));
            return;
        }
        getLookControl().setLookAt(target, 30.0F, 30.0F);
        timer++;
        double distance = distanceTo(target);
        Vec3 toTarget = target.getEyePosition().subtract(position().add(0.0D, 0.9D, 0.0D)).normalize();

        switch (getState()) {
            case IDLE -> {
                // держится на расстоянии ~6 блоков чуть выше игрока
                double push = distance > 7.0D ? 0.12D : (distance < 5.0D ? -0.10D : 0.0D);
                double height = (target.getY() + 1.2D - getY()) * 0.04D;
                setDeltaMovement(getDeltaMovement().scale(0.7D)
                        .add(toTarget.x * push, height, toTarget.z * push));
                if (timer > 40) {
                    setState(distance < 4.0D || random.nextBoolean() ? WINDUP : SHOOTING);
                }
            }
            case WINDUP -> {
                setDeltaMovement(getDeltaMovement().scale(0.5D));
                if (timer > 20) {
                    ramDirection = toTarget;
                    setState(RAMMING);
                    playSound(SoundEvents.AMETHYST_BLOCK_BREAK, 1.2F, 0.6F);
                }
            }
            case RAMMING -> {
                setDeltaMovement(ramDirection.scale(0.65D));
                if (getBoundingBox().inflate(0.25D).intersects(target.getBoundingBox())) {
                    if (target.hurt(DamageSource.mobAttack(this),
                            PermafrostConfig.ELEMENTAL_RAM_DAMAGE.get().floatValue())) {
                        target.knockback(0.8D, -ramDirection.x, -ramDirection.z);
                    }
                    setState(RETREAT);
                } else if (timer > 25 || horizontalCollision) {
                    setState(RETREAT);
                }
            }
            case SHOOTING -> {
                double back = distance < 7.0D ? -0.12D : 0.0D;
                double height = (target.getY() + 1.5D - getY()) * 0.04D;
                setDeltaMovement(getDeltaMovement().scale(0.7D)
                        .add(toTarget.x * back, height, toTarget.z * back));
                if (timer > 30) {
                    if (hasLineOfSight(target)) {
                        FrostOrbEntity.shoot(level, this, target);
                    }
                    setState(IDLE);
                }
            }
            case RETREAT -> {
                setDeltaMovement(getDeltaMovement().scale(0.8D)
                        .add(-toTarget.x * 0.06D, 0.04D, -toTarget.z * 0.06D));
                if (timer > 20) setState(IDLE);
            }
            default -> setState(IDLE);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;
        // на солнце не горит, а тает: капает вода, здоровье уходит
        if (level.isDay() && level.canSeeSky(blockPosition().above())) {
            if (tickCount % 3 == 0) {
                serverLevel.sendParticles(ParticleTypes.FALLING_WATER,
                        getX(), getY() + 0.6D, getZ(), 3, 0.3D, 0.4D, 0.3D, 0.0D);
            }
            if (tickCount % 20 == 0) {
                hurt(DamageSource.DRY_OUT, 2.0F);
            }
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GLASS_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GLASS_BREAK;
    }
}
