package com.permafrost.block;

import com.permafrost.config.PermafrostConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Чем можно топить костёр: только палки и уголь. Целое бревно нельзя. */
public final class FuelHelper {

    /** Сколько секунд горит предмет в костре (0 = не топливо). */
    public static int burnSeconds(ItemStack stack) {
        if (stack.is(Items.STICK)) return PermafrostConfig.STICK_BURN_SECONDS.get();
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return PermafrostConfig.COAL_BURN_SECONDS.get();
        return 0;
    }

    private FuelHelper() {}
}
