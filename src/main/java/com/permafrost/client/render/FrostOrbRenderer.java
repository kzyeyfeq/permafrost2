package com.permafrost.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.permafrost.entity.FrostOrbEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Гранёная светящаяся ледяная сфера. */
public class FrostOrbRenderer extends EntityRenderer<FrostOrbEntity> {
    private static final ResourceLocation ICE = new ResourceLocation("textures/block/ice.png");
    private static final ResourceLocation WHITE = new ResourceLocation("textures/block/white_concrete.png");

    public FrostOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FrostOrbEntity entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int light) {
        float time = entity.tickCount + partialTick;
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.25D, 0.0D);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(time * 12.0F));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(time * 7.0F));
        CrystalShapes.bipyramid(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE)),
                0.18F, 0.0F, 0.2F, -0.2F, 90, 150, 255, 255, 0xF000F0);
        CrystalShapes.bipyramid(poseStack, buffer.getBuffer(RenderType.entityTranslucent(ICE)),
                0.32F, 0.0F, 0.34F, -0.34F, 190, 230, 255, 200, 0xF000F0);
        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(FrostOrbEntity entity) {
        return ICE;
    }
}
