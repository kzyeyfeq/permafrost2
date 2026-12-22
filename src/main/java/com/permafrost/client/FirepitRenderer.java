package com.permafrost.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.permafrost.block.FirepitBlock;
import com.permafrost.block.FirepitBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CampfireBlock;

/** Показывает еду, которая жарится на костре: 4 места по углам, у очага ещё 4 посередине сторон. */
public class FirepitRenderer implements BlockEntityRenderer<FirepitBlockEntity> {
    private static final double OFFSET = 0.3125D;
    private static final double[][] SLOTS = {
            {-OFFSET, -OFFSET}, {OFFSET, -OFFSET}, {OFFSET, OFFSET}, {-OFFSET, OFFSET},
            {0.0D, -OFFSET}, {OFFSET, 0.0D}, {0.0D, OFFSET}, {-OFFSET, 0.0D}
    };

    private final ItemRenderer itemRenderer;

    public FirepitRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(FirepitBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int light, int overlay) {
        Direction facing = be.getBlockState().getValue(CampfireBlock.FACING);
        NonNullList<ItemStack> items = be.getItems();
        boolean hearth = be.getBlockState().getBlock() instanceof FirepitBlock block
                && block.getTier() == FirepitBlock.Tier.HEARTH;
        double y = hearth ? 0.44921875D + 0.1875D : 0.44921875D;
        int seed = (int) be.getBlockPos().asLong();

        poseStack.pushPose();
        poseStack.translate(0.5D, y, 0.5D);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(-facing.toYRot()));
        for (int i = 0; i < items.size() && i < SLOTS.length; i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            poseStack.pushPose();
            poseStack.translate(SLOTS[i][0], 0.0D, SLOTS[i][1]);
            poseStack.mulPose(Vector3f.XP.rotationDegrees(90.0F));
            poseStack.scale(0.375F, 0.375F, 0.375F);
            this.itemRenderer.renderStatic(stack, ItemTransforms.TransformType.FIXED, light, overlay,
                    poseStack, buffer, seed + i);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
