package com.permafrost.item;

import com.permafrost.warmth.WarmthProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** Мясо: мёрзлое выстуживает, жареное согревает. */
public class MeatItem extends Item {
    private final Supplier<Double> warmth;

    public MeatItem(Properties properties, Supplier<Double> warmth) {
        super(properties);
        this.warmth = warmth;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer sp) {
            float change = warmth.get().floatValue();
            sp.getCapability(WarmthProvider.WARMTH).ifPresent(w -> w.add(change));
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
