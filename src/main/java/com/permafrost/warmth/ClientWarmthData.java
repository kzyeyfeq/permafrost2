package com.permafrost.warmth;

/** Копия состояния игрока на клиенте (обновляется пакетом). Без клиентских импортов, безопасно для сервера. */
public final class ClientWarmthData {
    public static volatile float value = PlayerWarmth.MAX;
    public static volatile int stage = 0;
    /** Итоговое изменение температуры в секунду (для эффекта-индикатора). */
    public static volatile float rate = 0.0F;

    private ClientWarmthData() {}
}
