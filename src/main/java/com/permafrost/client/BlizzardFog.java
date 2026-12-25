package com.permafrost.client;

import com.permafrost.Permafrost;
import com.permafrost.config.PermafrostConfig;
import com.permafrost.item.GearTags;
import net.minecraft.world.entity.EquipmentSlot;
import com.permafrost.world.WorldUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Метель: густой туман, дальность видимости падает. */
@Mod.EventBusSubscriber(modid = Permafrost.MODID, value = Dist.CLIENT)
public class BlizzardFog {

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        if (event.getCamera().getFluidInCamera() != FogType.NONE) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (!WorldUtil.isPermafrostBiome(mc.level, mc.player.blockPosition())) return;

        float rain = mc.level.getRainLevel((float) event.getPartialTick());
        if (rain <= 0.01F) return;

        float far = event.getFarPlaneDistance();
        float near = event.getNearPlaneDistance();
        float targetFar = PermafrostConfig.FOG_FAR.get().floatValue();
        float targetNear = PermafrostConfig.FOG_NEAR.get().floatValue();
        // визор на шапке улучшает видимость в метель (мёрзлое стекло ещё сильнее)
        int visor = GearTags.visorLevel(mc.player.getItemBySlot(EquipmentSlot.HEAD));
        if (visor == 1) targetFar *= 1.6F;
        else if (visor >= 2) targetFar *= 2.4F;

        event.setFarPlaneDistance(Math.min(far, far + (targetFar - far) * rain));
        event.setNearPlaneDistance(near + (targetNear - near) * rain);
        event.setCanceled(true);
    }
}
