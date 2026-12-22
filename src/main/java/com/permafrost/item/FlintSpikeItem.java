package com.permafrost.item;

import com.permafrost.Permafrost;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** Кремниевый штык (тир 2): копает камень и землю, прочность 3. */
public class FlintSpikeItem extends DiggerItem {
    public static final TagKey<Block> MINEABLE =
            TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(Permafrost.MODID, "mineable/flint_spike"));

    public FlintSpikeItem(Properties properties) {
        super(1.5F, -2.4F, FlintTier.INSTANCE, MINEABLE, properties);
    }

    public enum FlintTier implements Tier {
        INSTANCE;

        @Override
        public int getUses() {
            return 3;
        }

        @Override
        public float getSpeed() {
            return 3.5F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 0.0F;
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
            return Ingredient.of(Items.FLINT);
        }
    }
}
