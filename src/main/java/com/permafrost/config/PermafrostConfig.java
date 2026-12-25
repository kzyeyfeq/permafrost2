package com.permafrost.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Все числа мода живут здесь (файл config/permafrost-common.toml). */
public final class PermafrostConfig {
    public static final ForgeConfigSpec SPEC;

    // ---- погода ----
    public static final ForgeConfigSpec.BooleanValue BLIZZARDS_ENABLED;
    public static final ForgeConfigSpec.IntValue BLIZZARD_CHECK_INTERVAL;
    public static final ForgeConfigSpec.DoubleValue BLIZZARD_CHANCE;
    public static final ForgeConfigSpec.IntValue BLIZZARD_MIN_TICKS;
    public static final ForgeConfigSpec.IntValue BLIZZARD_MAX_TICKS;
    public static final ForgeConfigSpec.DoubleValue FOG_FAR;
    public static final ForgeConfigSpec.DoubleValue FOG_NEAR;

    // ---- температура ----
    public static final ForgeConfigSpec.BooleanValue ONLY_IN_PERMAFROST_BIOMES;
    public static final ForgeConfigSpec.DoubleValue BASE_LOSS;
    public static final ForgeConfigSpec.DoubleValue SHELTER_FACTOR;
    public static final ForgeConfigSpec.DoubleValue NIGHT_MULT;
    public static final ForgeConfigSpec.DoubleValue BLIZZARD_MULT;
    public static final ForgeConfigSpec.IntValue WIND_START_Y;
    public static final ForgeConfigSpec.IntValue WIND_RANGE;
    public static final ForgeConfigSpec.DoubleValue WIND_MAX_BONUS;
    public static final ForgeConfigSpec.IntValue DEPTH_START_Y;
    public static final ForgeConfigSpec.DoubleValue DEPTH_LOSS_PER_BLOCK;
    public static final ForgeConfigSpec.DoubleValue WATER_LOSS;
    public static final ForgeConfigSpec.IntValue WET_SECONDS;
    public static final ForgeConfigSpec.DoubleValue WET_LOSS;
    public static final ForgeConfigSpec.DoubleValue HAND_DIG_COST;
    public static final ForgeConfigSpec.DoubleValue TOOL_DIG_COST;
    public static final ForgeConfigSpec.IntValue BUCKET_MELT_SECONDS;
    public static final ForgeConfigSpec.IntValue FLASK_HOT_SECONDS;
    public static final ForgeConfigSpec.IntValue THERMOS_HOT_SECONDS;
    public static final ForgeConfigSpec.DoubleValue HOT_DRINK_WARMTH;
    public static final ForgeConfigSpec.DoubleValue COLD_DRINK_PENALTY;
    public static final ForgeConfigSpec.IntValue TEA_NEEDLES;
    public static final ForgeConfigSpec.DoubleValue TEA_WARMTH;

    // ---- сито, ёлка, ремонт ----
    public static final ForgeConfigSpec.IntValue SIEVE_LEATHER_MIN;
    public static final ForgeConfigSpec.IntValue SIEVE_LEATHER_MAX;
    public static final ForgeConfigSpec.IntValue SIEVE_IRON_MIN;
    public static final ForgeConfigSpec.IntValue SIEVE_IRON_MAX;
    public static final ForgeConfigSpec.IntValue SIEVE_LEATHER_SECONDS;
    public static final ForgeConfigSpec.IntValue SIEVE_IRON_SECONDS;
    public static final ForgeConfigSpec.IntValue SAPLING_GROW_ONE_IN;
    public static final ForgeConfigSpec.IntValue REPAIR_PERCENT;
    public static final ForgeConfigSpec.DoubleValue FROZEN_MEAT_COLD;
    public static final ForgeConfigSpec.DoubleValue COOKED_MEAT_WARMTH;
    public static final ForgeConfigSpec.DoubleValue STRAY_HIT_COLD;
    public static final ForgeConfigSpec.DoubleValue ZOMBIE_HIT_COLD;
    public static final ForgeConfigSpec.DoubleValue ELEMENTAL_RAM_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ELEMENTAL_ORB_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue ELEMENTAL_RAM_COLD;
    public static final ForgeConfigSpec.DoubleValue ELEMENTAL_ORB_COLD;
    public static final ForgeConfigSpec.DoubleValue INSULATION_RAGS;
    public static final ForgeConfigSpec.DoubleValue INSULATION_SHEEP;
    public static final ForgeConfigSpec.DoubleValue INSULATION_WOLF;
    public static final ForgeConfigSpec.DoubleValue INSULATION_BEAR;
    public static final ForgeConfigSpec.DoubleValue SIEVE_SNOW_CLOD;
    public static final ForgeConfigSpec.DoubleValue SIEVE_SNOW_SHARD;
    public static final ForgeConfigSpec.DoubleValue SIEVE_DIRT_CLOD;
    public static final ForgeConfigSpec.DoubleValue SIEVE_DIRT_FLINT;
    public static final ForgeConfigSpec.DoubleValue SIEVE_DIRT_PEBBLE;
    public static final ForgeConfigSpec.DoubleValue SIEVE_DIRT_SAND;
    public static final ForgeConfigSpec.DoubleValue SIEVE_DIRT_CONE;
    public static final ForgeConfigSpec.DoubleValue SIEVE_IRON_RARE_BONUS;

    public static final ForgeConfigSpec.IntValue COLD_BELOW;
    public static final ForgeConfigSpec.IntValue HYPOTHERMIA_BELOW;
    public static final ForgeConfigSpec.IntValue FROSTBITE_BELOW;
    public static final ForgeConfigSpec.DoubleValue HYPOTHERMIA_DAMAGE;
    public static final ForgeConfigSpec.IntValue HYPOTHERMIA_DAMAGE_INTERVAL;
    public static final ForgeConfigSpec.DoubleValue FROSTBITE_DAMAGE;
    public static final ForgeConfigSpec.IntValue FROSTBITE_DAMAGE_INTERVAL;
    public static final ForgeConfigSpec.DoubleValue FROSTBITE_INCOMING_MULT;
    public static final ForgeConfigSpec.DoubleValue MINING_MULT_COLD;
    public static final ForgeConfigSpec.DoubleValue MINING_MULT_HYPOTHERMIA;
    public static final ForgeConfigSpec.DoubleValue MINING_MULT_FROSTBITE;

    // ---- костры ----
    public static final ForgeConfigSpec.DoubleValue CAMPFIRE_HEAT;
    public static final ForgeConfigSpec.IntValue CAMPFIRE_RADIUS;
    public static final ForgeConfigSpec.IntValue CAMPFIRE_BLIZZARD_RADIUS;
    public static final ForgeConfigSpec.IntValue CAMPFIRE_MAX_BURN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue HEARTH_HEAT;
    public static final ForgeConfigSpec.IntValue HEARTH_RADIUS;
    public static final ForgeConfigSpec.IntValue HEARTH_BLIZZARD_RADIUS;
    public static final ForgeConfigSpec.IntValue HEARTH_MAX_BURN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue HEARTH_FUEL_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue STICK_BURN_SECONDS;
    public static final ForgeConfigSpec.IntValue COAL_BURN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue BLIZZARD_EXTINGUISH_CHANCE;
    public static final ForgeConfigSpec.IntValue FIRE_STARTER_TICKS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Метели и снег").push("weather");
        BLIZZARDS_ENABLED = b.comment("Включить частые метели в мире Вечной мерзлоты")
                .define("blizzardsEnabled", true);
        BLIZZARD_CHECK_INTERVAL = b.comment("Как часто (в тиках) проверять, не начать ли метель")
                .defineInRange("checkIntervalTicks", 200, 20, 100000);
        BLIZZARD_CHANCE = b.comment("Шанс начала метели при каждой проверке (0..1)")
                .defineInRange("chancePerCheck", 0.25, 0.0, 1.0);
        BLIZZARD_MIN_TICKS = b.comment("Минимальная длительность метели (тики)")
                .defineInRange("minDurationTicks", 3000, 100, 1000000);
        BLIZZARD_MAX_TICKS = b.comment("Максимальная длительность метели (тики)")
                .defineInRange("maxDurationTicks", 9000, 100, 1000000);
        FOG_FAR = b.comment("Дальность тумана в метель, блоков (клиент)")
                .defineInRange("blizzardFogFar", 28.0, 4.0, 256.0);
        FOG_NEAR = b.comment("Начало тумана в метель, блоков (клиент)")
                .defineInRange("blizzardFogNear", 0.0, 0.0, 128.0);
        b.pop();

        b.comment("Температура игрока (шкала 0-100, значения в секунду)").push("warmth");
        ONLY_IN_PERMAFROST_BIOMES = b.comment("Холод работает только в биомах мода (чтобы не ломать обычные миры)")
                .define("onlyInPermafrostBiomes", true);
        BASE_LOSS = b.comment("Базовая потеря температуры на улице в секунду. 0.15 = до отметки 'Холодно' примерно за 4.5 минуты")
                .defineInRange("baseLossPerSecond", 0.15, 0.0, 10.0);
        SHELTER_FACTOR = b.comment("Множитель потери под крышей/под землёй (метель, ночь и ветер там не действуют)")
                .defineInRange("shelterFactor", 0.7, 0.0, 5.0);
        NIGHT_MULT = b.comment("Множитель потери ночью")
                .defineInRange("nightMultiplier", 1.5, 0.0, 10.0);
        BLIZZARD_MULT = b.comment("Множитель потери в метель")
                .defineInRange("blizzardMultiplier", 1.6, 0.0, 10.0);
        WIND_START_Y = b.comment("С какой высоты начинается ветер")
                .defineInRange("windStartY", 100, -64, 320);
        WIND_RANGE = b.comment("На сколько блоков выше windStartY ветер достигает максимума")
                .defineInRange("windRangeBlocks", 100, 1, 400);
        WIND_MAX_BONUS = b.comment("Максимальная добавка к потере от ветра (0.6 = +60%)")
                .defineInRange("windMaxBonus", 0.6, 0.0, 5.0);
        DEPTH_START_Y = b.comment("Ниже этой высоты под землёй становится холоднее")
                .defineInRange("depthStartY", 50, -64, 320);
        DEPTH_LOSS_PER_BLOCK = b.comment("Добавка к потере в секунду за каждый блок глубже depthStartY")
                .defineInRange("depthLossPerBlock", 0.002, 0.0, 1.0);
        WATER_LOSS = b.comment("Дополнительная потеря в секунду, пока игрок в воде")
                .defineInRange("waterLossPerSecond", 2.0, 0.0, 50.0);
        WET_SECONDS = b.comment("Сколько секунд одежда остаётся мокрой после воды")
                .defineInRange("wetSeconds", 30, 0, 3600);
        WET_LOSS = b.comment("Дополнительная потеря в секунду в мокрой одежде")
                .defineInRange("wetLossPerSecond", 0.4, 0.0, 50.0);
        HAND_DIG_COST = b.comment("Потеря температуры в секунду при копании снега руками")
                .defineInRange("snowDigHandCostPerSecond", 3.0, 0.0, 50.0);
        TOOL_DIG_COST = b.comment("Потеря температуры в секунду при копании снега лопатой или инструментом")
                .defineInRange("snowDigToolCostPerSecond", 1.2, 0.0, 50.0);

        COLD_BELOW = b.comment("Ниже этого значения стадия 'Холодно'")
                .defineInRange("coldBelow", 60, 1, 100);
        HYPOTHERMIA_BELOW = b.comment("Ниже этого значения стадия 'Переохлаждение'")
                .defineInRange("hypothermiaBelow", 40, 1, 100);
        FROSTBITE_BELOW = b.comment("Ниже этого значения стадия 'Обморожение'")
                .defineInRange("frostbiteBelow", 20, 1, 100);
        HYPOTHERMIA_DAMAGE = b.comment("Урон от переохлаждения (1.0 = полсердца)")
                .defineInRange("hypothermiaDamage", 1.0, 0.0, 100.0);
        HYPOTHERMIA_DAMAGE_INTERVAL = b.comment("Раз в сколько секунд наносится урон переохлаждения")
                .defineInRange("hypothermiaDamageIntervalSeconds", 10, 1, 600);
        FROSTBITE_DAMAGE = b.comment("Урон от обморожения")
                .defineInRange("frostbiteDamage", 2.0, 0.0, 100.0);
        FROSTBITE_DAMAGE_INTERVAL = b.comment("Раз в сколько секунд наносится урон обморожения")
                .defineInRange("frostbiteDamageIntervalSeconds", 5, 1, 600);
        FROSTBITE_INCOMING_MULT = b.comment("Множитель входящего урона при обморожении")
                .defineInRange("frostbiteIncomingDamageMultiplier", 1.2, 1.0, 10.0);
        MINING_MULT_COLD = b.comment("Множитель скорости добычи на стадии 'Холодно'")
                .defineInRange("miningSpeedCold", 0.8, 0.05, 1.0);
        MINING_MULT_HYPOTHERMIA = b.comment("Множитель скорости добычи на стадии 'Переохлаждение'")
                .defineInRange("miningSpeedHypothermia", 0.6, 0.05, 1.0);
        MINING_MULT_FROSTBITE = b.comment("Множитель скорости добычи на стадии 'Обморожение'")
                .defineInRange("miningSpeedFrostbite", 0.5, 0.05, 1.0);
        BUCKET_MELT_SECONDS = b.comment("Сколько секунд на горящем костре тает лёд в ведре")
                .defineInRange("bucketMeltSeconds", 20, 1, 3600);
        FLASK_HOT_SECONDS = b.comment("Сколько секунд фляга остаётся горячей после нагрева")
                .defineInRange("flaskHotSeconds", 180, 1, 100000);
        THERMOS_HOT_SECONDS = b.comment("Сколько секунд термос остаётся горячим")
                .defineInRange("thermosHotSeconds", 900, 1, 100000);
        HOT_DRINK_WARMTH = b.comment("Сколько температуры даёт один глоток горячей воды")
                .defineInRange("hotDrinkWarmth", 12.0, 0.0, 100.0);
        COLD_DRINK_PENALTY = b.comment("Сколько температуры отнимает один глоток холодной воды")
                .defineInRange("coldDrinkPenalty", 2.0, 0.0, 100.0);
        TEA_NEEDLES = b.comment("Сколько хвои нужно, чтобы заварить чай в ведре с горячей водой")
                .defineInRange("teaNeedles", 3, 1, 64);
        TEA_WARMTH = b.comment("Сколько температуры даёт один глоток горячего хвойного чая")
                .defineInRange("teaWarmth", 20.0, 0.0, 100.0);
        b.pop();

        b.comment("Сито, ёлка, ремонт").push("crafting");
        SIEVE_LEATHER_MIN = b.defineInRange("sieveLeatherMinBlocks", 3, 1, 1000);
        SIEVE_LEATHER_MAX = b.defineInRange("sieveLeatherMaxBlocks", 5, 1, 1000);
        SIEVE_IRON_MIN = b.defineInRange("sieveIronMinBlocks", 10, 1, 1000);
        SIEVE_IRON_MAX = b.defineInRange("sieveIronMaxBlocks", 15, 1, 1000);
        SIEVE_LEATHER_SECONDS = b.comment("Сколько секунд просеивается один блок снега в кожаном сите")
                .defineInRange("sieveLeatherSecondsPerBlock", 20, 1, 3600);
        SIEVE_IRON_SECONDS = b.comment("Сколько секунд просеивается один блок снега в железном сите")
                .defineInRange("sieveIronSecondsPerBlock", 10, 1, 3600);
        SIEVE_SNOW_CLOD = b.comment("Снег: шанс мёрзлого кома земли (остальное: осколок или ничего)")
                .defineInRange("sieveSnowClod", 0.35, 0.0, 1.0);
        SIEVE_SNOW_SHARD = b.defineInRange("sieveSnowIceShard", 0.15, 0.0, 1.0);
        SIEVE_DIRT_CLOD = b.comment("Земля: один из исходов (сумма пяти шансов = 1)")
                .defineInRange("sieveDirtClod", 0.30, 0.0, 1.0);
        SIEVE_DIRT_FLINT = b.defineInRange("sieveDirtFlint", 0.20, 0.0, 1.0);
        SIEVE_DIRT_PEBBLE = b.defineInRange("sieveDirtPebble", 0.20, 0.0, 1.0);
        SIEVE_DIRT_SAND = b.defineInRange("sieveDirtSand", 0.20, 0.0, 1.0);
        SIEVE_DIRT_CONE = b.defineInRange("sieveDirtPineCone", 0.10, 0.0, 1.0);
        SIEVE_IRON_RARE_BONUS = b.comment("Железное сито: добавка к редкому дропу (земля из снега, шишка из земли)")
                .defineInRange("sieveIronRareBonus", 0.05, 0.0, 1.0);
        SAPLING_GROW_ONE_IN = b.comment("Росток ёлки вырастает в среднем за столько случайных тиков (больше = медленнее)")
                .defineInRange("saplingGrowOneIn", 7, 1, 1000);
        REPAIR_PERCENT = b.comment("Сколько процентов максимальной прочности восстанавливает одна единица материала при ремонте")
                .defineInRange("repairPercentPerMaterial", 34, 1, 100);
        b.pop();

        b.comment("Еда и мобы").push("mobs");
        FROZEN_MEAT_COLD = b.comment("Сколько температуры отнимает мёрзлое мясо")
                .defineInRange("frozenMeatCold", 8.0, 0.0, 100.0);
        COOKED_MEAT_WARMTH = b.comment("Сколько температуры даёт жареное мясо")
                .defineInRange("cookedMeatWarmth", 6.0, 0.0, 100.0);
        STRAY_HIT_COLD = b.comment("Сколько температуры отнимает попадание ледяной стрелы скелета")
                .defineInRange("strayHitCold", 8.0, 0.0, 100.0);
        ZOMBIE_HIT_COLD = b.comment("Сколько температуры отнимает удар зомби")
                .defineInRange("zombieHitCold", 6.0, 0.0, 100.0);
        ELEMENTAL_RAM_DAMAGE = b.defineInRange("elementalRamDamage", 5.0, 0.0, 100.0);
        ELEMENTAL_ORB_DAMAGE = b.defineInRange("elementalOrbDamage", 9.0, 0.0, 100.0);
        ELEMENTAL_RAM_COLD = b.comment("Сколько температуры отнимает таран элементаля")
                .defineInRange("elementalRamCold", 20.0, 0.0, 100.0);
        ELEMENTAL_ORB_COLD = b.comment("Сколько температуры отнимает ледяная сфера элементаля")
                .defineInRange("elementalOrbCold", 25.0, 0.0, 100.0);
        b.pop();

        b.comment("Утепление: на сколько одна вещь уменьшает потерю тепла (0.1 = 10%)").push("clothes");
        INSULATION_RAGS = b.defineInRange("insulationRags", 0.05, 0.0, 0.25);
        INSULATION_SHEEP = b.defineInRange("insulationSheep", 0.10, 0.0, 0.25);
        INSULATION_WOLF = b.defineInRange("insulationWolf", 0.14, 0.0, 0.25);
        INSULATION_BEAR = b.defineInRange("insulationBear", 0.17, 0.0, 0.25);
        b.pop();

        b.comment("Костёр и каменный очаг").push("fire");
        CAMPFIRE_HEAT = b.comment("Тепло костра игроку рядом, в секунду")
                .defineInRange("campfireHeatPerSecond", 0.5, 0.0, 50.0);
        CAMPFIRE_RADIUS = b.comment("Радиус обогрева костра, блоков")
                .defineInRange("campfireRadius", 5, 1, 32);
        CAMPFIRE_BLIZZARD_RADIUS = b.comment("Радиус обогрева костра в метель под открытым небом")
                .defineInRange("campfireBlizzardRadius", 3, 1, 32);
        CAMPFIRE_MAX_BURN_SECONDS = b.comment("Максимальный запас топлива костра, секунд горения")
                .defineInRange("campfireMaxBurnSeconds", 600, 10, 100000);
        HEARTH_HEAT = b.comment("Тепло каменного очага в секунду")
                .defineInRange("hearthHeatPerSecond", 0.9, 0.0, 50.0);
        HEARTH_RADIUS = b.comment("Радиус обогрева очага, блоков")
                .defineInRange("hearthRadius", 7, 1, 32);
        HEARTH_BLIZZARD_RADIUS = b.comment("Радиус обогрева очага в метель (очаг защищён от ветра)")
                .defineInRange("hearthBlizzardRadius", 6, 1, 32);
        HEARTH_MAX_BURN_SECONDS = b.comment("Максимальный запас топлива очага, секунд горения")
                .defineInRange("hearthMaxBurnSeconds", 1200, 10, 100000);
        HEARTH_FUEL_MULTIPLIER = b.comment("Во сколько раз дольше горит одно топливо в очаге")
                .defineInRange("hearthFuelMultiplier", 1.5, 0.1, 20.0);
        STICK_BURN_SECONDS = b.comment("Сколько секунд горит палка")
                .defineInRange("stickBurnSeconds", 60, 1, 100000);
        COAL_BURN_SECONDS = b.comment("Сколько секунд горит уголь")
                .defineInRange("coalBurnSeconds", 240, 1, 100000);
        BLIZZARD_EXTINGUISH_CHANCE = b.comment("Шанс в секунду, что метель потушит костёр под открытым небом (очаг не гаснет)")
                .defineInRange("blizzardExtinguishChancePerSecond", 0.03, 0.0, 1.0);
        FIRE_STARTER_TICKS = b.comment("Сколько тиков нужно тереть палки, чтобы разжечь костёр (20 = 1 секунда)")
                .defineInRange("fireStarterTicks", 60, 5, 1200);
        b.pop();

        SPEC = b.build();
    }

    private PermafrostConfig() {}
}
