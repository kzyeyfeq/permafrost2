package com.permafrost.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.permafrost.entity.FrostElemental;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Кристалл из льда с гранями; внутри сердцевина: белая в покое, красная при таране, синяя при выстреле. */
public class FrostElementalRenderer extends EntityRenderer<FrostElemental> {
    private static final ResourceLocation ICE = new ResourceLocation("textures/block/ice.png");
    private static final ResourceLocation WHITE = new ResourceLocation("textures/block/white_concrete.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    public FrostElementalRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(FrostElemental entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int light) {
        float time = entity.tickCount + partialTick;
        int state = entity.getState();

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.95D + Mth.sin(time * 0.1F) * 0.08D, 0.0D);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(time * 3.0F));

        // сердцевина
        int r = 225, g = 245, b = 255;
        if (state == FrostElemental.WINDUP || state == FrostElemental.RAMMING) {
            r = 255; g = 40; b = 40;
        } else if (state == FrostElemental.SHOOTING) {
            r = 50; g = 70; b = 255;
        }
        float pulse = 1.0F + Mth.sin(time * 0.35F) * 0.12F;
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.2D, 0.0D);
        poseStack.scale(pulse, pulse, pulse);
        CrystalShapes.bipyramid(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE)),
                0.14F, 0.0F, 0.18F, -0.18F, r, g, b, 255, FULL_BRIGHT);
        poseStack.popPose();

        // ледяной кристалл
        CrystalShapes.bipyramid(poseStack, buffer.getBuffer(RenderType.entityTranslucent(ICE)),
                0.46F, 0.28F, 0.82F, -0.92F, 190, 230, 255, 215, light);
        // лёгкое свечение вокруг
        float aura = 1.14F + Mth.sin(time * 0.2F) * 0.03F;
        poseStack.scale(aura, aura, aura);
        CrystalShapes.bipyramid(poseStack, buffer.getBuffer(RenderType.entityTranslucent(WHITE)),
                0.46F, 0.28F, 0.82F, -0.92F, 170, 220, 255, 45, light);
        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(FrostElemental entity) {
        return ICE;
    }
}
