package com.permafrost.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.permafrost.Permafrost;
import com.permafrost.warmth.ClientWarmthData;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class WarmthOverlay {
    private static final ResourceLocation ICONS =
            new ResourceLocation(Permafrost.MODID, "textures/gui/warmth.png");

    private static final int BAR_W = 81;
    private static final int BAR_H = 9;

    /**
     * Шкала температуры (спрайт из textures/gui/warmth.png): сверху цветная полоса (красный, оранжевый, жёлтый,
     * зелёный, голубой, синий), ниже пустая. При падении температуры тёплые цвета гаснут слева, остаётся синий.
     */
    public static final IGuiOverlay BAR = (gui, poseStack, partialTick, width, height) -> {
        if (!gui.shouldDrawSurvivalElements()) return;
        gui.setupOverlayRenderState(true, false, ICONS);

        float fraction = Math.max(0.0F, Math.min(1.0F, ClientWarmthData.value / 100.0F));
        int lit = Math.round(BAR_W * fraction);
        int x = width / 2 + 91 - BAR_W;
        int y = height - gui.rightHeight;

        gui.blit(poseStack, x, y, 0, 10, BAR_W, BAR_H);                         // пустая полоса
        if (lit > 0) {
            gui.blit(poseStack, x + BAR_W - lit, y, BAR_W - lit, 0, lit, BAR_H); // цветная часть справа
        }
        gui.rightHeight += 10;
    };

    /** Иней по краям экрана, сильнее при низкой температуре. */
    public static final IGuiOverlay FROST = (gui, poseStack, partialTick, width, height) -> {
        float value = ClientWarmthData.value;
        if (value >= 60.0F || !gui.shouldDrawSurvivalElements()) return;
        float strength = Math.min(1.0F, (60.0F - value) / 60.0F);
        drawFrost(poseStack, width, height, strength);
    };

    private static void drawFrost(PoseStack ps, int w, int h, float strength) {
        int bands = 14;
        int unit = Math.max(2, h / 90);
        for (int i = 0; i < bands; i++) {
            float fade = 1.0F - (float) i / bands;
            int alpha = (int) (255.0F * strength * 0.6F * fade * fade);
            if (alpha <= 0) continue;
            int color = (alpha << 24) | 0xE8F4FF;
            int a = i * unit;
            int b = (i + 1) * unit;
            GuiComponent.fill(ps, 0, a, w, b, color);          // верх
            GuiComponent.fill(ps, 0, h - b, w, h - a, color);  // низ
            GuiComponent.fill(ps, a, b, b, h - b, color);      // лево
            GuiComponent.fill(ps, w - b, b, w - a, h - b, color); // право
        }
    }

    private WarmthOverlay() {}
}
