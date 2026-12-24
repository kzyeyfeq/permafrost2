package com.permafrost.entity;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** Ледяная сфера элементаля: летит медленно, но бьёт сильно и сильно охлаждает. */
public class FrostOrbEntity extends Projectile {

    public FrostOrbEntity(EntityType<? extends FrostOrbEntity> type, Level level) {
        super(type, level);
    }

    public static void shoot(Level level, LivingEntity owner, LivingEntity target) {
        FrostOrbEntity orb = new FrostOrbEntity(ModEntities.FROST_ORB.get(), level);
        orb.setOwner(owner);
        Vec3 from = owner.position().add(0.0D, 0.9D, 0.0D);
        Vec3 direction = target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D).subtract(from).normalize();
        Vec3 start = from.add(direction.scale(0.8D));
        orb.setPos(start.x, start.y, start.z);
        orb.setDeltaMovement(direction.scale(0.32D));
        level.addFreshEntity(orb);
        level.playSound(null, owner.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 1.0F, 0.5F);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide && tickCount > 140) {
            discard();
            return;
        }
        HitResult hit = ProjectileUtil.getHitResult(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            onHit(hit);
        }
        if (isRemoved()) return;
        checkInsideBlocks();
        Vec3 motion = getDeltaMovement();
        setPos(getX() + motion.x, getY() + motion.y, getZ() + motion.z);
        if (level.isClientSide) {
            level.addParticle(ParticleTypes.SNOWFLAKE, getX(), getY() + 0.25D, getZ(),
                    (random.nextDouble() - 0.5D) * 0.05D, 0.0D, (random.nextDouble() - 0.5D) * 0.05D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level.isClientSide) return;
        Entity target = result.getEntity();
        LivingEntity owner = getOwner() instanceof LivingEntity living ? living : null;
        target.hurt(DamageSource.indirectMobAttack(this, owner),
                PermafrostConfig.ELEMENTAL_ORB_DAMAGE.get().floatValue());
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 20, 0.3D, 0.3D, 0.3D, 0.05D);
            level.playSound(null, blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.0F, 1.2F);
            discard();
        }
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
