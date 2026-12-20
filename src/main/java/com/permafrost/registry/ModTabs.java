package com.permafrost.registry;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModTabs {
    public static final CreativeModeTab MAIN = new CreativeModeTab("permafrost") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.FROZEN_CLOD.get());
        }
    };

    private ModTabs() {}
}
