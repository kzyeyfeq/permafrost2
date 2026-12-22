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

/** Показывает еду, которая жарится на костре (как ванильный CampfireRenderer). */
public class FirepitRenderer implements BlockEntityRenderer<FirepitBlockEntity> {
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
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            poseStack.pushPose();
            poseStack.translate(0.5D, y, 0.5D);
            Direction dir = Direction.from2DDataValue((i + facing.get2DDataValue()) % 4);
            poseStack.mulPose(Vector3f.YP.rotationDegrees(-dir.toYRot()));
            poseStack.mulPose(Vector3f.XP.rotationDegrees(90.0F));
            poseStack.translate(-0.3125D, -0.3125D, 0.0D);
            poseStack.scale(0.375F, 0.375F, 0.375F);
            this.itemRenderer.renderStatic(stack, ItemTransforms.TransformType.FIXED, light, overlay,
                    poseStack, buffer, seed + i);
            poseStack.popPose();
        }
    }
}
