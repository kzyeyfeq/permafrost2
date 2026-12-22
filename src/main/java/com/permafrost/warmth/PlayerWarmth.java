package com.permafrost.warmth;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

/** Данные температуры игрока (capability). */
public class PlayerWarmth {
    public static final float MAX = 100.0F;

    private float value = MAX;
    private int wetSeconds;
    private int damageTimer;
    private float heatAccum;   // тепло от источников за последнюю секунду (не сохраняется)
    private float lossAccum;   // дополнительные потери за последнюю секунду (не сохраняется)
    private float rate;        // итоговое изменение в секунду для индикатора

    public float get() {
        return value;
    }

    public void set(float v) {
        this.value = Mth.clamp(v, 0.0F, MAX);
    }

    public void add(float delta) {
        set(value + delta);
    }

    /** Тепло от костра и т.п.: прибавляет температуру и попадает в индикатор. */
    public void addHeat(float h) {
        heatAccum += h;
        add(h);
    }

    /** Дополнительная потеря (например, копание снега): отнимает температуру и попадает в индикатор. */
    public void addLoss(float l) {
        lossAccum += l;
        add(-l);
    }

    public float takeHeat() {
        float v = heatAccum;
        heatAccum = 0.0F;
        return v;
    }

    public float takeLoss() {
        float v = lossAccum;
        lossAccum = 0.0F;
        return v;
    }

    public float getRate() {
        return rate;
    }

    public void setRate(float r) {
        this.rate = r;
    }

    public int getWetSeconds() {
        return wetSeconds;
    }

    public void setWetSeconds(int s) {
        this.wetSeconds = Math.max(0, s);
    }

    public int getDamageTimer() {
        return damageTimer;
    }

    public void setDamageTimer(int t) {
        this.damageTimer = Math.max(0, t);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("Value", value);
        tag.putInt("Wet", wetSeconds);
        tag.putInt("DamageTimer", damageTimer);
        return tag;
    }

    public void load(CompoundTag tag) {
        if (tag.contains("Value")) set(tag.getFloat("Value"));
        wetSeconds = tag.getInt("Wet");
        damageTimer = tag.getInt("DamageTimer");
    }

    public void copyFrom(PlayerWarmth other) {
        this.value = other.value;
        this.wetSeconds = other.wetSeconds;
        this.damageTimer = other.damageTimer;
    }
}
