package com.permafrost.world;

import com.permafrost.Permafrost;
import com.permafrost.config.PermafrostConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

/** Частые метели: сервер сам включает осадки (в биомах мода это снег). */
@Mod.EventBusSubscriber(modid = Permafrost.MODID)
public class BlizzardHandler {

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!PermafrostConfig.BLIZZARDS_ENABLED.get()) return;
        if (!(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;
        if (level.getGameTime() % PermafrostConfig.BLIZZARD_CHECK_INTERVAL.get() != 0) return;
        if (level.isRaining()) return;
        if (!level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) return;
        if (!WorldUtil.isPermafrostBiome(level, level.getSharedSpawnPos())) return;
        if (level.random.nextDouble() >= PermafrostConfig.BLIZZARD_CHANCE.get()) return;

        int min = PermafrostConfig.BLIZZARD_MIN_TICKS.get();
        int max = Math.max(min, PermafrostConfig.BLIZZARD_MAX_TICKS.get());
        int duration = min + level.random.nextInt(max - min + 1);
        level.setWeatherParameters(0, duration, true, false);
    }
}
