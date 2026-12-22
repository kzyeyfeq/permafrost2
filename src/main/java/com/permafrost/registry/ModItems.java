package com.permafrost.registry;

import com.permafrost.Permafrost;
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

    private static RegistryObject<Item> simple(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().tab(ModTabs.MAIN)));
    }

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().tab(ModTabs.MAIN)));
    }

    private ModItems() {}
}
