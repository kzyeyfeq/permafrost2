package com.permafrost.item;

import com.permafrost.Permafrost;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** Одноразовый инструмент из осколка льда: быстро копает снег, лёд и дерево, ломается после одного блока. */
public class SharpenedShardItem extends DiggerItem {
    public static final TagKey<Block> MINEABLE =
            TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(Permafrost.MODID, "mineable/sharpened_shard"));

    public SharpenedShardItem(Properties properties) {
        super(0.5F, -2.0F, ShardTier.INSTANCE, MINEABLE, properties);
    }

    public enum ShardTier implements Tier {
        INSTANCE;

        @Override
        public int getUses() {
            return 1;
        }

        @Override
        public float getSpeed() {
            return 5.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 0.0F;
        }

        @Override
        public int getLevel() {
            return 0;
        }

        @Override
        public int getEnchantmentValue() {
            return 1;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }
    }
}
