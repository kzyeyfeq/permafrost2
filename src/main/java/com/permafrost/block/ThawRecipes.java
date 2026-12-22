package com.permafrost.block;

import com.permafrost.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Supplier;

/** Что оттаивает у горящего костра (предметы, лежащие рядом на земле). */
public final class ThawRecipes {

    public record Entry(Supplier<Item> input, int inCount, Supplier<Item> output, int outCount) {}

    private static final List<Entry> ENTRIES = List.of(
            new Entry(ModItems.FROZEN_STICK::get, 1, () -> Items.STICK, 1),
            new Entry(ModItems.FROZEN_CLOD::get, 1, ModItems.DIRT_CLOD::get, 1),
            new Entry(ModItems.FROZEN_PEBBLES::get, 1, ModItems.PEBBLE::get, 1),
            new Entry(ModItems.FROZEN_SAND_PINCH::get, 1, ModItems.SAND_PINCH::get, 1),
            new Entry(ModItems.FROZEN_FLINT::get, 1, () -> Items.FLINT, 1),
            new Entry(ModItems.FROZEN_COAL::get, 1, () -> Items.COAL, 1),
            new Entry(ModItems.FROZEN_MEAT::get, 1, ModItems.THAWED_MEAT::get, 1),
            new Entry(ModItems.FROZEN_RAW_IRON::get, 1, () -> Items.RAW_IRON, 1),
            new Entry(ModItems.FROZEN_LOG::get, 1, () -> Items.SPRUCE_LOG, 1)
    );

    public static Entry find(ItemStack stack) {
        for (Entry e : ENTRIES) {
            if (stack.is(e.input().get())) return e;
        }
        return null;
    }

    private ThawRecipes() {}
}
