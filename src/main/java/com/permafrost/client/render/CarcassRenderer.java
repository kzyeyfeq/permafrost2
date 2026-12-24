package com.permafrost.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.permafrost.entity.CarcassEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Рисует тушу моделью самого животного в состоянии "умер": лежит на боку и красное,
 * как обычный моб в момент гибели.
 */
public class CarcassRenderer extends EntityRenderer<CarcassEntity> {
    private final Map<CarcassEntity, LivingEntity> bodies = new WeakHashMap<>();

    public CarcassRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(CarcassEntity carcass, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int light) {
        LivingEntity body = bodies.computeIfAbsent(carcass, this::createBody);
        if (body == null) return;

        float rot = carcass.getYRot();
        body.setPos(carcass.getX(), carcass.getY(), carcass.getZ());
        body.setYRot(rot);
        body.yRotO = rot;
        body.yBodyRot = rot;
        body.yBodyRotO = rot;
        body.yHeadRot = rot;
        body.yHeadRotO = rot;
        body.deathTime = 20;

        EntityRenderDispatcher dispatcher = this.entityRenderDispatcher;
        poseStack.pushPose();
        poseStack.translate(0.0D, body.getBbWidth() * 0.25D, 0.0D);
        dispatcher.setRenderShadow(false);
        dispatcher.render(body, 0.0D, 0.0D, 0.0D, rot, 1.0F, poseStack, buffer, light);
        dispatcher.setRenderShadow(true);
        poseStack.popPose();
    }

    private LivingEntity createBody(CarcassEntity carcass) {
        Entity entity = EntityType.byString(carcass.getAnimal())
                .map(type -> type.create(carcass.level))
                .orElse(null);
        if (!(entity instanceof LivingEntity living)) return null;
        if (living instanceof Sheep sheep) sheep.setColor(DyeColor.byId(carcass.getVariant()));
        if (living instanceof Rabbit rabbit) rabbit.setRabbitType(carcass.getVariant());
        return living;
    }

    @Override
    public ResourceLocation getTextureLocation(CarcassEntity entity) {
        return new ResourceLocation("textures/block/white_concrete.png");
    }
}
