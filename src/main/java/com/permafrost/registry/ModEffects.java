package com.permafrost.registry;

import com.permafrost.Permafrost;
import com.permafrost.effect.HeatEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Permafrost.MODID);

    /** Тепло уходит (синий термометр). */
    public static final RegistryObject<MobEffect> HEAT_LOSS =
            EFFECTS.register("heat_loss", () -> new HeatEffect(MobEffectCategory.HARMFUL, 0x6FB4FF));

    /** Тепло копится (красный термометр). */
    public static final RegistryObject<MobEffect> HEAT_GAIN =
            EFFECTS.register("heat_gain", () -> new HeatEffect(MobEffectCategory.BENEFICIAL, 0xFF5A36));

    private ModEffects() {}
}
