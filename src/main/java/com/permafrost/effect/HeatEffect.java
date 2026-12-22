package com.permafrost.effect;

import com.permafrost.client.HeatEffectRenderer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;

import java.util.function.Consumer;

/** Эффект-индикатор: показывает в инвентаре, тратится тепло или копится. Сам ничего не делает. */
public class HeatEffect extends MobEffect {

    public HeatEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return false;
    }

    @Override
    public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
        consumer.accept(HeatEffectRenderer.INSTANCE);
    }
}
