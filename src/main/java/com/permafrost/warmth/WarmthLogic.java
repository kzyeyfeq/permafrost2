package com.permafrost.warmth;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.world.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Правила температуры. Вызывается раз в секунду для каждого игрока на сервере. */
public final class WarmthLogic {

    public static Stage stageOf(float v) {
        if (v < PermafrostConfig.FROSTBITE_BELOW.get()) return Stage.FROSTBITE;
        if (v < PermafrostConfig.HYPOTHERMIA_BELOW.get()) return Stage.HYPOTHERMIA;
        if (v < PermafrostConfig.COLD_BELOW.get()) return Stage.COLD;
        return Stage.NORMAL;
    }

    /** Стадия игрока: на сервере из capability, на клиенте из последнего пакета. */
    public static Stage stageFor(Player player) {
        if (player.level.isClientSide) {
            return Stage.byId(ClientWarmthData.stage);
        }
        return player.getCapability(WarmthProvider.WARMTH)
                .map(w -> stageOf(w.get()))
                .orElse(Stage.NORMAL);
    }

    public static void tickSecond(ServerPlayer sp, PlayerWarmth w) {
        if (sp.isCreative() || sp.isSpectator()) {
            w.set(PlayerWarmth.MAX);
            w.setDamageTimer(0);
            w.setWetSeconds(0);
            return;
        }
        if (!sp.isAlive()) return;

        Level level = sp.level;
        BlockPos pos = sp.blockPosition();

        if (PermafrostConfig.ONLY_IN_PERMAFROST_BIOMES.get() && !WorldUtil.isPermafrostBiome(level, pos)) {
            w.add(2.0F);
            w.setWetSeconds(0);
            w.setDamageTimer(0);
            return;
        }

        boolean sky = level.canSeeSky(pos);
        long dayTime = level.getDayTime() % 24000L;
        boolean night = dayTime >= 13000L && dayTime < 23000L;
        boolean blizzard = level.isRaining() && sky;

        double loss = PermafrostConfig.BASE_LOSS.get();
        if (sky) {
            if (night) loss *= PermafrostConfig.NIGHT_MULT.get();
            if (blizzard) loss *= PermafrostConfig.BLIZZARD_MULT.get();
            double over = sp.getY() - PermafrostConfig.WIND_START_Y.get();
            if (over > 0) {
                double k = Math.min(1.0, over / PermafrostConfig.WIND_RANGE.get());
                loss *= 1.0 + k * PermafrostConfig.WIND_MAX_BONUS.get();
            }
        } else {
            loss *= PermafrostConfig.SHELTER_FACTOR.get();
            double deeper = PermafrostConfig.DEPTH_START_Y.get() - sp.getY();
            if (deeper > 0) {
                loss += deeper * PermafrostConfig.DEPTH_LOSS_PER_BLOCK.get();
            }
        }

        if (sp.isInWater()) {
            w.setWetSeconds(PermafrostConfig.WET_SECONDS.get());
            loss += PermafrostConfig.WATER_LOSS.get();
        } else if (w.getWetSeconds() > 0) {
            loss += PermafrostConfig.WET_LOSS.get();
            w.setWetSeconds(w.getWetSeconds() - 1);
        }

        // Этап 3 добавит тепло от костра, этап 7 утепление одеждой.
        double gain = heatGain(sp);
        double insulation = insulation(sp);

        w.add((float) (gain - loss * insulation));
        applyStageEffects(sp, w);
    }

    /** Тепло от источников рядом, в единицах в секунду. Пока источников нет (этап 3). */
    public static double heatGain(ServerPlayer sp) {
        return 0.0D;
    }

    /** Множитель потери: 1.0 без одежды, меньше с тёплой одеждой (этап 7). */
    public static double insulation(ServerPlayer sp) {
        return 1.0D;
    }

    private static void applyStageEffects(ServerPlayer sp, PlayerWarmth w) {
        Stage stage = stageOf(w.get());
        switch (stage) {
            case COLD -> {
                slow(sp, 0);
                w.setDamageTimer(0);
            }
            case HYPOTHERMIA -> {
                slow(sp, 1);
                coldDamage(sp, w, PermafrostConfig.HYPOTHERMIA_DAMAGE.get(),
                        PermafrostConfig.HYPOTHERMIA_DAMAGE_INTERVAL.get());
            }
            case FROSTBITE -> {
                slow(sp, 1);
                coldDamage(sp, w, PermafrostConfig.FROSTBITE_DAMAGE.get(),
                        PermafrostConfig.FROSTBITE_DAMAGE_INTERVAL.get());
            }
            default -> w.setDamageTimer(0);
        }
    }

    private static void slow(ServerPlayer sp, int amplifier) {
        sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, amplifier, true, false, true));
    }

    private static void coldDamage(ServerPlayer sp, PlayerWarmth w, double amount, int intervalSeconds) {
        w.setDamageTimer(w.getDamageTimer() + 1);
        if (w.getDamageTimer() >= intervalSeconds) {
            w.setDamageTimer(0);
            sp.hurt(DamageSource.FREEZE, (float) amount);
        }
    }

    private WarmthLogic() {}
}
