package com.permafrost.client;

import com.permafrost.Permafrost;
import com.permafrost.item.FlaskItem;
import com.permafrost.registry.ModBlocks;
import com.permafrost.registry.ModItems;
import com.permafrost.registry.ModEntities;
import com.permafrost.client.render.CarcassRenderer;
import com.permafrost.client.render.FrostElementalRenderer;
import com.permafrost.client.render.FrostOrbRenderer;
import com.permafrost.client.render.FrostSpiderRenderer;
import com.permafrost.client.render.FrostZombieRenderer;
import com.permafrost.registry.ModParticles;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SnowflakeParticle;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import com.permafrost.registry.ModBlockEntities;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Permafrost.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation content = new ResourceLocation(Permafrost.MODID, "content");
            ItemProperties.register(ModItems.FLASK.get(), content,
                    (stack, level, entity, seed) -> FlaskItem.contentIndex(stack) * 0.1F);
            ItemProperties.register(ModItems.THERMOS.get(), content,
                    (stack, level, entity, seed) -> FlaskItem.contentIndex(stack) * 0.1F);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.STICK_PILE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.PEBBLE_PILE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CAMPFIRE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.TORCH.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.WALL_TORCH.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.LEATHER_SIEVE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.IRON_SIEVE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CONIFER_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.STONE_HEARTH.get(), RenderType.cutout());
        });
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.FIREPIT.get(), FirepitRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SIEVE.get(), SieveRenderer::new);
        event.registerEntityRenderer(ModEntities.CARCASS.get(), CarcassRenderer::new);
        event.registerEntityRenderer(ModEntities.FROST_ELEMENTAL.get(), FrostElementalRenderer::new);
        event.registerEntityRenderer(ModEntities.FROST_ORB.get(), FrostOrbRenderer::new);
        event.registerEntityRenderer(ModEntities.FROST_ZOMBIE.get(), FrostZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.FROST_SPIDER.get(), FrostSpiderRenderer::new);
    }

    /** Коричневые "снежинки" для земли в сите: ванильная частица, только перекрашенная. */
    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        event.register(ModParticles.DIRT_FLAKE.get(), sprites -> {
            SnowflakeParticle.Provider snow = new SnowflakeParticle.Provider(sprites);
            return (type, level, x, y, z, dx, dy, dz) -> {
                Particle particle = snow.createParticle(type, level, x, y, z, dx, dy, dz);
                if (particle != null) particle.setColor(0.46F, 0.30F, 0.16F);
                return particle;
            };
        });
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerBelow(VanillaGuiOverlay.HOTBAR.id(), "frost", WarmthOverlay.FROST);
        event.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "warmth", WarmthOverlay.BAR);
    }
}
