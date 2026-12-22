package com.permafrost.client;

import com.permafrost.Permafrost;
import com.permafrost.item.FlaskItem;
import com.permafrost.registry.ModBlocks;
import com.permafrost.registry.ModItems;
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
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerBelow(VanillaGuiOverlay.HOTBAR.id(), "frost", WarmthOverlay.FROST);
        event.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "warmth", WarmthOverlay.BAR);
    }
}
