package com.permafrost.entity;

import com.permafrost.registry.ModEntities;
import com.permafrost.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkHooks;

/** Ледяной шарик: урон 4 и замораживание. */
public class IceBallEntity extends ThrowableItemProjectile {

    public IceBallEntity(EntityType<? extends IceBallEntity> type, Level level) {
        super(type, level);
    }

    public IceBallEntity(Level level, LivingEntity owner) {
        super(ModEntities.ICE_BALL.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ICE_BALL.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        target.hurt(DamageSource.thrown(this, getOwner()), 4.0F);
        if (target instanceof LivingEntity living) {
            FrostZombie.freeze(living, 80);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 8, 0.2D, 0.2D, 0.2D, 0.02D);
            discard();
        }
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
