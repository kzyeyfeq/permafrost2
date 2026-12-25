package com.permafrost.client.render;

import com.permafrost.Permafrost;
import com.permafrost.entity.FrostSpider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.resources.ResourceLocation;

public class FrostSpiderRenderer extends SpiderRenderer<FrostSpider> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Permafrost.MODID, "textures/entity/frost_spider.png");

    public FrostSpiderRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(FrostSpider spider) {
        return TEXTURE;
    }
}
