package com.permafrost.registry;

import com.permafrost.Permafrost;
import com.permafrost.entity.CarcassEntity;
import com.permafrost.entity.FrostElemental;
import com.permafrost.entity.FrostOrbEntity;
import com.permafrost.entity.FrostSpider;
import com.permafrost.entity.FrostZombie;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Permafrost.MODID);

    public static final RegistryObject<EntityType<CarcassEntity>> CARCASS = ENTITIES.register("carcass",
            () -> EntityType.Builder.<CarcassEntity>of(CarcassEntity::new, MobCategory.MISC)
                    .sized(1.0F, 0.5F).clientTrackingRange(8).build("carcass"));

    public static final RegistryObject<EntityType<FrostElemental>> FROST_ELEMENTAL = ENTITIES.register("frost_elemental",
            () -> EntityType.Builder.<FrostElemental>of(FrostElemental::new, MobCategory.MONSTER)
                    .sized(0.9F, 1.8F).clientTrackingRange(8).build("frost_elemental"));

    public static final RegistryObject<EntityType<FrostOrbEntity>> FROST_ORB = ENTITIES.register("frost_orb",
            () -> EntityType.Builder.<FrostOrbEntity>of(FrostOrbEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(2).build("frost_orb"));

    public static final RegistryObject<EntityType<FrostZombie>> FROST_ZOMBIE = ENTITIES.register("frost_zombie",
            () -> EntityType.Builder.<FrostZombie>of(FrostZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("frost_zombie"));

    public static final RegistryObject<EntityType<FrostSpider>> FROST_SPIDER = ENTITIES.register("frost_spider",
            () -> EntityType.Builder.<FrostSpider>of(FrostSpider::new, MobCategory.MONSTER)
                    .sized(1.4F, 0.9F).clientTrackingRange(8).build("frost_spider"));

    private ModEntities() {}
}
