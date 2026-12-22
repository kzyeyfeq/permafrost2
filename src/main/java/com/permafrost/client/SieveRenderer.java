package com.permafrost.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.permafrost.block.SieveBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.NonNullList;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Снежный ком медленно проваливается сквозь полотно и тает, просеянное лежит внизу. */
public class SieveRenderer implements BlockEntityRenderer<SieveBlockEntity> {
    private final ItemRenderer itemRenderer;
    private final ItemStack snow = new ItemStack(Items.SNOW_BLOCK);

    public SieveRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SieveBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int light, int overlay) {
        Level level = be.getLevel();
        if (level == null) return;
        int seed = (int) be.getBlockPos().asLong();

        if (be.isSifting() && be.getDuration() > 0) {
            float progress = Mth.clamp(((level.getGameTime() - be.getStartTime()) + partialTick) / be.getDuration(), 0.0F, 1.0F);
            if (progress < 0.98F) {
                // Ком стоит на полотне и "уходит" в него: высота уменьшается, ниже сетки он не рисуется.
                float height = 2.0F * (1.0F - progress);
                float width = Mth.lerp(progress, 2.0F, 1.2F);
                float y = 0.656F - height / 16.0F;
                poseStack.pushPose();
                poseStack.translate(0.5D, y, 0.5D);
                poseStack.scale(width, height, width);
                this.itemRenderer.renderStatic(snow, ItemTransforms.TransformType.GROUND, light, overlay, poseStack, buffer, seed);
            poseStack.popPose();
            }
        }

        NonNullList<ItemStack> outputs = be.getOutputs();
        for (int i = 0; i < outputs.size(); i++) {
            ItemStack stack = outputs.get(i);
            if (stack.isEmpty()) continue;
            double x = 0.28D + (i % 3) * 0.22D;
            double z = 0.38D + (i / 3) * 0.24D;
            poseStack.pushPose();
            poseStack.translate(x, 0.07D, z);
            poseStack.mulPose(Vector3f.XP.rotationDegrees(90.0F));
            poseStack.scale(0.32F, 0.32F, 0.32F);
            this.itemRenderer.renderStatic(stack, ItemTransforms.TransformType.FIXED, light, overlay, poseStack, buffer, seed + i);
            poseStack.popPose();
        }
    }
}
