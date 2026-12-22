package com.permafrost.item;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/** Кость: лёгкая, ломается быстрее камня, бьёт сильнее. */
public enum BoneToolTier implements Tier {
    INSTANCE;

    @Override
    public int getUses() {
        return 40;
    }

    @Override
    public float getSpeed() {
        return 4.0F;
    }

    @Override
    public float getAttackDamageBonus() {
        return 2.0F;
    }

    @Override
    public int getLevel() {
        return 1;
    }

    @Override
    public int getEnchantmentValue() {
        return 8;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.BONE);
    }
}
