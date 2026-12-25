package com.permafrost.entity;

import com.permafrost.item.KnifeItem;
import com.permafrost.item.SharpenedShardItem;
import com.permafrost.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

/**
 * Туша: лежит на боку (рисуется моделью самого животного), подобрать нельзя.
 * Разделывается ножом или заострённым осколком за три удара.
 */
public class CarcassEntity extends Entity {
    private static final EntityDataAccessor<String> ANIMAL =
            SynchedEntityData.defineId(CarcassEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(CarcassEntity.class, EntityDataSerializers.INT);
    /** Туша исчезает через сутки игрового времени, чтобы не копиться в мире. */
    private static final int LIFETIME = 24000;

    private int cuts;
    private int age;

    public CarcassEntity(EntityType<? extends CarcassEntity> type, Level level) {
        super(type, level);
    }

    public void setup(String animal, int variant) {
        entityData.set(ANIMAL, animal);
        entityData.set(VARIANT, variant);
        refreshDimensions();
    }

    public String getAnimal() {
        return entityData.get(ANIMAL);
    }

    public int getVariant() {
        return entityData.get(VARIANT);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(ANIMAL, "minecraft:sheep");
        entityData.define(VARIANT, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ANIMAL.equals(key)) refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return switch (getAnimal()) {
            case "minecraft:rabbit" -> EntityDimensions.scalable(0.6F, 0.35F);
            case "minecraft:polar_bear" -> EntityDimensions.scalable(1.6F, 0.9F);
            default -> EntityDimensions.scalable(1.1F, 0.6F);
        };
    }

    @Override
    public void tick() {
        super.tick();
        setDeltaMovement(getDeltaMovement().add(0.0D, -0.04D, 0.0D));
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.5D));
        if (!level.isClientSide && ++age > LIFETIME) {
            discard();
        }
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!(held.getItem() instanceof KnifeItem) && !(held.getItem() instanceof SharpenedShardItem)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        level.playSound(null, blockPosition(), SoundEvents.SLIME_BLOCK_BREAK, SoundSource.BLOCKS, 0.7F, 0.8F);
        cuts++;
        held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        if (cuts >= 3) {
            butcher();
            discard();
        }
        return InteractionResult.CONSUME;
    }

    /** 50% шкура, отдельно 50% кость и 50% мясо. */
    private void butcher() {
        Item hide;
        Item meat;
        switch (getAnimal()) {
            case "minecraft:rabbit" -> {
                hide = Items.RABBIT_HIDE;
                meat = ModItems.FROZEN_RABBIT.get();
            }
            case "minecraft:wolf" -> {
                hide = ModItems.WOLF_HIDE.get();
                meat = ModItems.FROZEN_WOLF_MEAT.get();
            }
            case "minecraft:polar_bear" -> {
                hide = ModItems.BEAR_HIDE.get();
                meat = ModItems.FROZEN_BEAR_MEAT.get();
            }
            default -> {
                hide = ModItems.SHEEP_HIDE.get();
                meat = ModItems.FROZEN_MUTTON.get();
            }
        }
        chanceDrop(hide);
        chanceDrop(Items.BONE);
        chanceDrop(meat);
        if (ModItems.SHEEP_HIDE.get() == hide) chanceDrop(ModItems.FROZEN_WOOL_TUFT.get());
    }

    private void chanceDrop(Item item) {
        if (level.random.nextBoolean()) {
            level.addFreshEntity(new ItemEntity(level, getX(), getY() + 0.3D, getZ(), new ItemStack(item)));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setup(tag.getString("Animal"), tag.getInt("Variant"));
        cuts = tag.getInt("Cuts");
        age = tag.getInt("Age");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("Animal", getAnimal());
        tag.putInt("Variant", getVariant());
        tag.putInt("Cuts", cuts);
        tag.putInt("Age", age);
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
