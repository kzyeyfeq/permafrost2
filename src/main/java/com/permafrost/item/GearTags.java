package com.permafrost.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Улучшения одежды, хранящиеся в NBT: снегоступы на обуви, визор на шапке. */
public final class GearTags {
    private static final String SNOWSHOES = "Snowshoes";
    private static final String VISOR = "Visor";

    public static boolean hasSnowshoes(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(SNOWSHOES);
    }

    public static void addSnowshoes(ItemStack stack) {
        stack.getOrCreateTag().putBoolean(SNOWSHOES, true);
    }

    /** 0 нет визора, 1 стекло, 2 мёрзлое стекло. */
    public static int visorLevel(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt(VISOR);
    }

    public static void setVisor(ItemStack stack, int level) {
        stack.getOrCreateTag().putInt(VISOR, level);
    }

    private GearTags() {}
}
