package com.permafrost.registry;

import com.permafrost.Permafrost;
import com.permafrost.config.PermafrostConfig;
import com.permafrost.item.BoneToolTier;
import com.permafrost.item.KnifeItem;
import com.permafrost.item.ColdArmorMaterial;
import com.permafrost.item.SleepingBagItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import com.permafrost.item.TorchItem;
import com.permafrost.block.TorchRules;
import net.minecraftforge.common.ForgeSpawnEggItem;
import com.permafrost.item.MeatItem;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import com.permafrost.item.FireStarterItem;
import com.permafrost.item.FlaskItem;
import com.permafrost.item.FlintSpikeItem;
import com.permafrost.item.SharpenedShardItem;
import com.permafrost.item.StoneToolTier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Permafrost.MODID);

    // предметы
    public static final RegistryObject<Item> PEBBLE = simple("pebble");
    public static final RegistryObject<Item> FROZEN_CLOD = simple("frozen_clod");
    public static final RegistryObject<Item> FROZEN_PEBBLES = simple("frozen_pebbles");
    public static final RegistryObject<Item> FROZEN_COAL = simple("frozen_coal");
    public static final RegistryObject<Item> FROZEN_RAW_IRON = simple("frozen_raw_iron");
    public static final RegistryObject<Item> FROZEN_STICK = simple("frozen_stick");
    public static final RegistryObject<Item> DIRT_CLOD = simple("dirt_clod");
    public static final RegistryObject<Item> FROZEN_SAND_PINCH = simple("frozen_sand_pinch");
    public static final RegistryObject<Item> SAND_PINCH = simple("sand_pinch");
    public static final RegistryObject<Item> FROZEN_FLINT = simple("frozen_flint");
    public static final RegistryObject<Item> SHEEP_HIDE = simple("sheep_hide");
    public static final RegistryObject<Item> WOLF_HIDE = simple("wolf_hide");
    public static final RegistryObject<Item> BEAR_HIDE = simple("bear_hide");
    public static final RegistryObject<Item> FAT = simple("fat");
    public static final RegistryObject<Item> TORCH = ITEMS.register("torch",
            () -> new TorchItem(ModBlocks.TORCH.get(), ModBlocks.WALL_TORCH.get(),
                    new Item.Properties().tab(ModTabs.MAIN).durability(TorchRules.BURN_SECONDS)));
    public static final RegistryObject<Item> FROZEN_WOOL_TUFT = simple("frozen_wool_tuft");
    public static final RegistryObject<Item> WOOL_TUFT = simple("wool_tuft");
    // мясо: мёрзлое из туш -> на костре оттаивает -> жарится
    public static final RegistryObject<Item> FROZEN_RABBIT = frozenMeat("frozen_rabbit");
    public static final RegistryObject<Item> FROZEN_MUTTON = frozenMeat("frozen_mutton");
    public static final RegistryObject<Item> FROZEN_WOLF_MEAT = frozenMeat("frozen_wolf_meat");
    public static final RegistryObject<Item> FROZEN_BEAR_MEAT = frozenMeat("frozen_bear_meat");
    public static final RegistryObject<Item> WOLF_MEAT = rawMeat("wolf_meat", 3);
    public static final RegistryObject<Item> BEAR_MEAT = rawMeat("bear_meat", 3);
    public static final RegistryObject<Item> COOKED_WOLF_MEAT = cookedMeat("cooked_wolf_meat", 6);
    public static final RegistryObject<Item> COOKED_BEAR_MEAT = cookedMeat("cooked_bear_meat", 9);
    public static final RegistryObject<Item> FROST_ESSENCE = simple("frost_essence");
    public static final RegistryObject<Item> BONE_NEEDLE = simple("bone_needle");
    public static final RegistryObject<Item> FROST_GLASS = simple("frost_glass");
    public static final RegistryObject<Item> SLEEPING_BAG = ITEMS.register("sleeping_bag",
            () -> new SleepingBagItem(new Item.Properties().tab(ModTabs.MAIN).durability(10)));
    public static final RegistryObject<Item> FROST_SPIDER_EGG = ITEMS.register("frost_spider_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FROST_SPIDER, 0x7FA9C9, 0x1E3A66,
                    new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> FROST_ELEMENTAL_EGG = ITEMS.register("frost_elemental_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FROST_ELEMENTAL, 0x8FD3F5, 0x2A52BE,
                    new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> FROST_ZOMBIE_EGG = ITEMS.register("frost_zombie_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FROST_ZOMBIE, 0x6E93A8, 0xDDF2FF,
                    new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> STONE_KNIFE = ITEMS.register("stone_knife",
            () -> new KnifeItem(StoneToolTier.INSTANCE, new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> BONE_KNIFE = ITEMS.register("bone_knife",
            () -> new KnifeItem(BoneToolTier.INSTANCE, new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> STONE_PICKAXE = ITEMS.register("stone_pickaxe",
            () -> new PickaxeItem(StoneToolTier.INSTANCE, 1, -2.8F, new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> STONE_AXE = ITEMS.register("stone_axe",
            () -> new AxeItem(StoneToolTier.INSTANCE, 7.0F, -3.2F, new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> STONE_SHOVEL = ITEMS.register("stone_shovel",
            () -> new ShovelItem(StoneToolTier.INSTANCE, 1.5F, -3.0F, new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> STONE_HOE = ITEMS.register("stone_hoe",
            () -> new HoeItem(StoneToolTier.INSTANCE, -1, -2.0F, new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> STONE_SWORD = ITEMS.register("stone_sword",
            () -> new SwordItem(StoneToolTier.INSTANCE, 3, -2.4F, new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> ICE_SHARD = simple("ice_shard");
    public static final RegistryObject<Item> SHARPENED_SHARD = ITEMS.register("sharpened_shard",
            () -> new SharpenedShardItem(new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> CONIFER_NEEDLES = simple("conifer_needles");
    public static final RegistryObject<Item> PINE_CONE = ITEMS.register("pine_cone",
            () -> new ItemNameBlockItem(ModBlocks.CONIFER_SAPLING.get(), new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> FLINT_SPIKE = ITEMS.register("flint_spike",
            () -> new FlintSpikeItem(new Item.Properties().tab(ModTabs.MAIN)));
    public static final RegistryObject<Item> FLASK = ITEMS.register("flask",
            () -> new FlaskItem(new Item.Properties().tab(ModTabs.MAIN).stacksTo(1), false));
    public static final RegistryObject<Item> THERMOS = ITEMS.register("thermos",
            () -> new FlaskItem(new Item.Properties().tab(ModTabs.MAIN).stacksTo(1), true));
    public static final RegistryObject<Item> FIRE_STARTER = ITEMS.register("fire_starter",
            () -> new FireStarterItem(new Item.Properties().tab(ModTabs.MAIN).durability(8)));

    // блоки
    public static final RegistryObject<Item> FROZEN_DIRT = blockItem("frozen_dirt", ModBlocks.FROZEN_DIRT);
    public static final RegistryObject<Item> FROZEN_STONE = blockItem("frozen_stone", ModBlocks.FROZEN_STONE);
    public static final RegistryObject<Item> FROZEN_COAL_ORE = blockItem("frozen_coal_ore", ModBlocks.FROZEN_COAL_ORE);
    public static final RegistryObject<Item> FROZEN_IRON_ORE = blockItem("frozen_iron_ore", ModBlocks.FROZEN_IRON_ORE);
    public static final RegistryObject<Item> FROZEN_LOG = blockItem("frozen_log", ModBlocks.FROZEN_LOG);
    public static final RegistryObject<Item> STICK_PILE = blockItem("stick_pile", ModBlocks.STICK_PILE);
    public static final RegistryObject<Item> PEBBLE_PILE = blockItem("pebble_pile", ModBlocks.PEBBLE_PILE);
    public static final RegistryObject<Item> LEATHER_SIEVE = blockItem("leather_sieve", ModBlocks.LEATHER_SIEVE);
    public static final RegistryObject<Item> IRON_SIEVE = blockItem("iron_sieve", ModBlocks.IRON_SIEVE);
    public static final RegistryObject<Item> CAMPFIRE = blockItem("campfire", ModBlocks.CAMPFIRE);
    public static final RegistryObject<Item> STONE_HEARTH = blockItem("stone_hearth", ModBlocks.STONE_HEARTH);

    // ---- тёплая одежда: 4 комплекта по 4 вещи ----
    private static final Map<String, RegistryObject<Item>> ARMOR = new HashMap<>();

    static {
        for (ColdArmorMaterial material : ColdArmorMaterial.values()) {
            armorPiece(material, EquipmentSlot.HEAD, "helmet");
            armorPiece(material, EquipmentSlot.CHEST, "chestplate");
            armorPiece(material, EquipmentSlot.LEGS, "leggings");
            armorPiece(material, EquipmentSlot.FEET, "boots");
        }
    }

    private static void armorPiece(ColdArmorMaterial material, EquipmentSlot slot, String part) {
        String name = material.name().toLowerCase(Locale.ROOT) + "_" + part;
        ARMOR.put(material.name() + slot.getName(), ITEMS.register(name,
                () -> new ArmorItem(material, slot, new Item.Properties().tab(ModTabs.MAIN))));
    }

    public static Item armor(ColdArmorMaterial material, EquipmentSlot slot) {
        return ARMOR.get(material.name() + slot.getName()).get();
    }

    private static RegistryObject<Item> frozenMeat(String name) {
        return ITEMS.register(name, () -> new MeatItem(new Item.Properties().tab(ModTabs.MAIN)
                .food(new FoodProperties.Builder().nutrition(2).saturationMod(0.1F).meat().build()),
                () -> -PermafrostConfig.FROZEN_MEAT_COLD.get()));
    }

    private static RegistryObject<Item> rawMeat(String name, int nutrition) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().tab(ModTabs.MAIN)
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationMod(0.3F).meat()
                        .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.3F).build())));
    }

    private static RegistryObject<Item> cookedMeat(String name, int nutrition) {
        return ITEMS.register(name, () -> new MeatItem(new Item.Properties().tab(ModTabs.MAIN)
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationMod(0.8F).meat().build()),
                () -> PermafrostConfig.COOKED_MEAT_WARMTH.get()));
    }

    private static RegistryObject<Item> simple(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().tab(ModTabs.MAIN)));
    }

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().tab(ModTabs.MAIN)));
    }

    private ModItems() {}
}
