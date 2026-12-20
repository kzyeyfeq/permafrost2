package com.permafrost.warmth;

/** Стадии холода (ТЗ, раздел 4). */
public enum Stage {
    NORMAL(0), COLD(1), HYPOTHERMIA(2), FROSTBITE(3);

    public final int id;

    Stage(int id) {
        this.id = id;
    }

    public static Stage byId(int id) {
        for (Stage s : values()) {
            if (s.id == id) return s;
        }
        return NORMAL;
    }
}
