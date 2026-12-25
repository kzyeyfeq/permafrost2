package com.permafrost.entity;

import com.permafrost.Permafrost;
import com.permafrost.registry.ModEntities;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = Permafrost.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class EntitySetup {

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.FROST_ELEMENTAL.get(), FrostElemental.createAttributes().build());
        event.put(ModEntities.FROST_ZOMBIE.get(), Zombie.createAttributes().build());
        event.put(ModEntities.FROST_SPIDER.get(), Spider.createAttributes().build());
    }

    @SubscribeEvent
    public static void spawnPlacements(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // лёд не считается обычным "местом спавна", поэтому без ограничений по блоку и своя проверка
            SpawnPlacements.register(ModEntities.FROST_ELEMENTAL.get(), SpawnPlacements.Type.NO_RESTRICTIONS,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, FrostElemental::checkSpawnRules);
            SpawnPlacements.register(ModEntities.FROST_SPIDER.get(), SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
            SpawnPlacements.register(ModEntities.FROST_ZOMBIE.get(), SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        });
    }
}
