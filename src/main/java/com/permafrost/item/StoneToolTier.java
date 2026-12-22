package com.permafrost.item;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/** Каменные инструменты мода: как ванильные, но прочность 50 (значение задано в коде: оно читается при создании предметов). */
public enum StoneToolTier implements Tier {
    INSTANCE;

    @Override
    public int getUses() {
        return 50;
    }

    @Override
    public float getSpeed() {
        return 4.0F;
    }

    @Override
    public float getAttackDamageBonus() {
        return 1.0F;
    }

    @Override
    public int getLevel() {
        return 1;
    }

    @Override
    public int getEnchantmentValue() {
        return 5;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.COBBLESTONE);
    }
}
