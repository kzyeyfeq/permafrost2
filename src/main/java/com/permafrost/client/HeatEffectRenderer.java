package com.permafrost.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.permafrost.warmth.ClientWarmthData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

import java.util.Locale;

/** В списке эффектов инвентаря вместо времени показывает, сколько тепла уходит или приходит в секунду. */
public class HeatEffectRenderer implements IClientMobEffectExtensions {
    public static final HeatEffectRenderer INSTANCE = new HeatEffectRenderer();

    @Override
    public boolean renderInventoryText(MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen,
                                       PoseStack poseStack, int x, int y, int blitOffset) {
        Font font = Minecraft.getInstance().font;
        font.drawShadow(poseStack, instance.getEffect().getDisplayName(), (float) (x + 28), (float) (y + 6), 0xFFFFFF);

        float rate = ClientWarmthData.rate;
        Component line = Component.literal(String.format(Locale.ROOT, "%+.2f ", rate))
                .append(Component.translatable("effect.permafrost.per_second"));
        font.drawShadow(poseStack, line, (float) (x + 28), (float) (y + 16), rate > 0.0F ? 0xFF9A7A : 0x8FC8FF);
        return true;
    }
}
