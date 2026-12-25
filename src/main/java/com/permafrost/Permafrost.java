package com.permafrost;

import com.mojang.logging.LogUtils;
import com.permafrost.config.PermafrostConfig;
import com.permafrost.network.ModNetwork;
import com.permafrost.registry.ModBlockEntities;
import com.permafrost.registry.ModBlocks;
import com.permafrost.registry.ModEffects;
import com.permafrost.registry.ModEntities;
import com.permafrost.registry.ModParticles;
import com.permafrost.registry.ModItems;
import com.permafrost.registry.ModRecipes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Permafrost.MODID)
public class Permafrost {
    public static final String MODID = "permafrost";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Permafrost() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, PermafrostConfig.SPEC);
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.BLOCK_ENTITIES.register(bus);
        ModEffects.EFFECTS.register(bus);
        ModRecipes.SERIALIZERS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModParticles.PARTICLES.register(bus);
        bus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
