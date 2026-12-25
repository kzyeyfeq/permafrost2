package com.permafrost.item;

import com.permafrost.Permafrost;
import com.permafrost.config.PermafrostConfig;
import com.permafrost.registry.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Тёплая одежда: лохмотья, овчина, волк, медведь. Порядок массивов: сапоги, штаны, куртка, шапка. */
public enum ColdArmorMaterial implements ArmorMaterial {
    RAGS("rags", 3, new int[]{1, 1, 1, 1}, 0.0F, 0.0F),
    SHEEP("sheep", 6, new int[]{1, 2, 2, 1}, 0.0F, 0.0F),
    WOLF("wolf", 10, new int[]{2, 3, 4, 2}, 0.0F, 0.0F),
    BEAR("bear", 18, new int[]{2, 5, 6, 2}, 1.0F, 0.05F);

    private static final int[] BASE_DURABILITY = {13, 15, 16, 11};

    private final String id;
    private final int durability;
    private final int[] defense;
    private final float toughness;
    private final float knockback;

    ColdArmorMaterial(String id, int durability, int[] defense, float toughness, float knockback) {
        this.id = id;
        this.durability = durability;
        this.defense = defense;
        this.toughness = toughness;
        this.knockback = knockback;
    }

    /** Насколько одна вещь уменьшает потерю тепла (0.1 = на 10%). */
    public double insulation() {
        return switch (this) {
            case RAGS -> PermafrostConfig.INSULATION_RAGS.get();
            case SHEEP -> PermafrostConfig.INSULATION_SHEEP.get();
            case WOLF -> PermafrostConfig.INSULATION_WOLF.get();
            case BEAR -> PermafrostConfig.INSULATION_BEAR.get();
        };
    }

    @Override
    public int getDurabilityForSlot(EquipmentSlot slot) {
        return BASE_DURABILITY[slot.getIndex()] * durability;
    }

    @Override
    public int getDefenseForSlot(EquipmentSlot slot) {
        return defense[slot.getIndex()];
    }

    @Override
    public int getEnchantmentValue() {
        return 8;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return switch (this) {
            case RAGS -> Ingredient.of(Items.WHITE_WOOL);
            case SHEEP -> Ingredient.of(ModItems.SHEEP_HIDE.get());
            case WOLF -> Ingredient.of(ModItems.WOLF_HIDE.get());
            case BEAR -> Ingredient.of(ModItems.BEAR_HIDE.get());
        };
    }

    @Override
    public String getName() {
        return Permafrost.MODID + ":" + id;
    }

    @Override
    public float getToughness() {
        return toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return knockback;
    }
}
