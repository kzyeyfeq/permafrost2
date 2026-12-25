package com.permafrost.warmth;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.item.ColdArmorMaterial;
import com.permafrost.item.GearTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import com.permafrost.registry.ModEffects;
import com.permafrost.world.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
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
            idle(sp, w);
            return;
        }
        if (!sp.isAlive()) return;

        Level level = sp.level;
        BlockPos pos = sp.blockPosition();

        if (PermafrostConfig.ONLY_IN_PERMAFROST_BIOMES.get() && !WorldUtil.isPermafrostBiome(level, pos)) {
            w.add(2.0F);
            w.setWetSeconds(0);
            w.setDamageTimer(0);
            idle(sp, w);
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

        // Этап 7 добавит утепление одеждой (сейчас множитель 1.0).
        float baseLoss = (float) (loss * insulation(sp));
        w.add(-baseLoss);

        // Итог за секунду: тепло от костров минус потери (в том числе копание снега).
        float rate = w.takeHeat() - baseLoss - w.takeLoss();
        w.setRate(rate);
        showRate(sp, rate);
        applyStageEffects(sp, w);
        snowSpeed(sp);
    }

    /** Множитель потери: 1.0 без одежды, меньше с тёплой одеждой. */
    public static double insulation(ServerPlayer sp) {
        double sum = 0.0D;
        for (ItemStack stack : sp.getArmorSlots()) {
            if (stack.getItem() instanceof ArmorItem armor) {
                if (armor.getMaterial() instanceof ColdArmorMaterial material) {
                    sum += material.insulation();
                } else if (armor.getMaterial() == ArmorMaterials.LEATHER) {
                    sum += 0.04D;
                }
            }
        }
        return Math.max(0.15D, 1.0D - sum);
    }

    /** Волчьи унты и снегоступы ускоряют на снегу. */
    private static void snowSpeed(ServerPlayer sp) {
        ItemStack boots = sp.getItemBySlot(EquipmentSlot.FEET);
        int speed = 0;
        if (GearTags.hasSnowshoes(boots)) speed++;
        if (boots.getItem() instanceof ArmorItem armor && armor.getMaterial() == ColdArmorMaterial.WOLF) speed++;
        if (speed == 0) return;
        boolean onSnow = sp.level.getBlockState(sp.blockPosition().below()).is(Blocks.SNOW_BLOCK)
                || sp.level.getBlockState(sp.blockPosition()).is(Blocks.SNOW);
        if (onSnow) {
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, speed - 1, true, false, true));
        }
    }

    private static void idle(ServerPlayer sp, PlayerWarmth w) {
        w.takeHeat();
        w.takeLoss();
        w.setRate(0.0F);
        sp.removeEffect(ModEffects.HEAT_LOSS.get());
        sp.removeEffect(ModEffects.HEAT_GAIN.get());
    }

    /** Эффект-индикатор в инвентаре: синий, если тепло уходит, красный, если копится. */
    private static void showRate(ServerPlayer sp, float rate) {
        MobEffect on;
        MobEffect off;
        if (rate > 0.005F) {
            on = ModEffects.HEAT_GAIN.get();
            off = ModEffects.HEAT_LOSS.get();
        } else if (rate < -0.005F) {
            on = ModEffects.HEAT_LOSS.get();
            off = ModEffects.HEAT_GAIN.get();
        } else {
            sp.removeEffect(ModEffects.HEAT_LOSS.get());
            sp.removeEffect(ModEffects.HEAT_GAIN.get());
            return;
        }
        sp.removeEffect(off);
        sp.addEffect(new MobEffectInstance(on, 60, 0, false, false, true));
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
